package org.codecraft.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.codecraft.model.ResponseCode;
import org.codecraft.model.StoreScheduleRequest;
import org.codecraft.model.GeneralResponse;
import org.codecraft.entity.StoreSchedule;
import org.codecraft.entity.Store;
import org.codecraft.model.StoreScheduleTimeRequest;
import org.codecraft.repository.StoreScheduleRepository;
import org.codecraft.repository.StoreRepository;

import java.time.LocalTime;
import java.util.*;

@ApplicationScoped
public class StoreScheduleService {

    @Inject
    StoreScheduleRepository repository;

    @Inject
    StoreRepository storeRepository;

    @Transactional
    public GeneralResponse createForStore(Long storeId, StoreScheduleRequest req) {
        // validate day range 0..6
        if (req.getDay() < 0 || req.getDay() > 6){
            return GeneralResponse.validation("day must be between 0 and 6");
        }
        if (req.getTime() == null || req.getTime().isEmpty()){
            return GeneralResponse.validation("time array is required and must contain at least one interval");
        }
        try {
            // local copies
            final int day = req.getDay();
            final List<StoreScheduleTimeRequest> times = req.getTime();

            // validate store exists
            Store s = storeRepository.findById(storeId);
            if (s == null) return GeneralResponse.of(ResponseCode.NOT_FOUND, null);

            // First pass: parse and validate payload locally, build parsedByInterval and global sets
            Map<Long, List<ParsedEntry>> parsedByInterval = new HashMap<>();
            Set<LocalTime> seenOpenTimes = new HashSet<>();
            Set<LocalTime> seenCloseTimes = new HashSet<>();
            Set<Integer> seenIntervals = new HashSet<>();
            Set<String> seenPairs = new HashSet<>();

            for (org.codecraft.model.StoreScheduleTimeRequest tr : times) {
                if (tr == null) return GeneralResponse.validation("time entries must be objects with openTime, closeTime and intervalId");
                Integer intervalIdInt = tr.getIntervalId();
                if (intervalIdInt == null) return GeneralResponse.validation("intervalId is required for each time entry");
                if (!(intervalIdInt == 1 || intervalIdInt == 2)) return GeneralResponse.validation("intervalId must be 1 or 2");
                if (seenIntervals.contains(intervalIdInt)) return GeneralResponse.validation("Duplicate intervalId " + intervalIdInt + " in request");
                seenIntervals.add(intervalIdInt);

                if (tr.getOpenTime() == null || tr.getCloseTime() == null) return GeneralResponse.validation("openTime and closeTime are required for each time entry");
                java.time.LocalTime ot;
                java.time.LocalTime ct;
                try {
                    ot = java.time.LocalTime.parse(tr.getOpenTime());
                    ct = java.time.LocalTime.parse(tr.getCloseTime());
                } catch (Exception ex) {
                    return GeneralResponse.validation("Invalid time format for interval " + intervalIdInt + ". Expected HH:mm or HH:mm:ss");
                }
                if (!ot.isBefore(ct)) return GeneralResponse.validation("openTime must be before closeTime for interval " + intervalIdInt);

                // global duplicates across payload: openTime or closeTime duplicates are not allowed
                if (seenOpenTimes.contains(ot)) return GeneralResponse.validation("Duplicate time entry (open/close/interval) in request for interval " + intervalIdInt);
                if (seenCloseTimes.contains(ct)) return GeneralResponse.validation("Duplicate time entry (open/close/interval) in request for interval " + intervalIdInt);

                String pairKey = ot.toString() + "|" + ct + "|" + intervalIdInt;
                if (seenPairs.contains(pairKey)) return GeneralResponse.validation("Duplicate time entry (open/close/interval) in request for interval " + intervalIdInt);

                seenOpenTimes.add(ot);
                seenCloseTimes.add(ct);
                seenPairs.add(pairKey);

                Long intervalId = intervalIdInt.longValue();
                ParsedEntry entry = new ParsedEntry(intervalId, ot, ct);
                parsedByInterval.computeIfAbsent(intervalId, k -> new java.util.ArrayList<>()).add(entry);
            }

            // Validate overlaps among the new entries themselves (per interval)
            for (java.util.Map.Entry<Long, java.util.List<ParsedEntry>> en : parsedByInterval.entrySet()) {
                java.util.List<ParsedEntry> list = en.getValue();
                if (list.size() <= 1) continue;
                list.sort((a, b) -> a.open.compareTo(b.open));
                for (int i = 1; i < list.size(); i++) {
                    ParsedEntry prev = list.get(i - 1);
                    ParsedEntry cur = list.get(i);
                    // overlap if cur.open < prev.close
                    if (cur.open.isBefore(prev.close)) {
                        return GeneralResponse.validation("Schedule overlaps within request for interval " + en.getKey());
                    }
                }
            }

            // Batch check: find intervalIds that already exist for store/day
            java.util.List<Long> intervalIds = new java.util.ArrayList<>(parsedByInterval.keySet());
            // Fetch existing schedules for these intervalIds in one query (also tells us which intervals already exist)
            java.util.List<StoreSchedule> existingSchedules = repository.findSchedulesByStoreDayAndIntervalIds(storeId, day, intervalIds);
            if (existingSchedules != null && !existingSchedules.isEmpty()) {
                // if any schedule exists for any of the requested intervalIds, return conflict
                java.util.Set<Long> existingIntervalIds = new java.util.HashSet<>();
                for (StoreSchedule ex : existingSchedules) existingIntervalIds.add(ex.getIntervalId());
                Long conflict = existingIntervalIds.iterator().next();
                return GeneralResponse.validation("A schedule for this store and interval " + conflict + " already exists");
            }
            // group existing schedules by intervalId for faster lookup
            java.util.Map<Long, java.util.List<StoreSchedule>> existingByInterval = new java.util.HashMap<>();
            for (StoreSchedule ex : existingSchedules) {
                existingByInterval.computeIfAbsent(ex.getIntervalId(), k -> new java.util.ArrayList<>()).add(ex);
            }

            // Check overlaps in-memory against existing schedules and persist without flushing
            for (java.util.Map.Entry<Long, java.util.List<ParsedEntry>> en : parsedByInterval.entrySet()) {
                Long iid = en.getKey();
                java.util.List<ParsedEntry> newList = en.getValue();
                java.util.List<StoreSchedule> existingList = existingByInterval.get(iid);
                if (existingList != null && !existingList.isEmpty()) {
                    for (ParsedEntry ne : newList) {
                        for (StoreSchedule ex : existingList) {
                            if (ex.getCloseTime().isAfter(ne.open) && ex.getOpenTime().isBefore(ne.close)) {
                                return GeneralResponse.validation("Schedule overlaps with existing entry for this store/day/interval " + iid);
                            }
                        }
                    }
                }
                for (ParsedEntry ne : newList) {
                    StoreSchedule ss = new StoreSchedule();
                    ss.setStore(s);
                    ss.setDay(day);
                    ss.setIntervalId(ne.intervalId);
                    ss.setOpenTime(ne.open);
                    ss.setCloseTime(ne.close);
                    repository.persistNoFlush(ss);
                }
            }

            // flush once to persist all, map constraint errors to validation
            try {
                repository.flush();
            } catch (Exception ex) {
                String msg = ex.getMessage() != null ? ex.getMessage() : ex.toString();
                if (msg.toLowerCase().contains("unique") || msg.toLowerCase().contains("constraint")) {
                    return GeneralResponse.validation("A schedule conflict occurred while saving (unique constraint)");
                }
                return GeneralResponse.error(msg);
            }

            // Return only the store id as requested
            return GeneralResponse.success(s.getStoreId());
        } catch (Exception e) {
            return GeneralResponse.error(e.getMessage());
        }
    }

    // internal small struct to hold parsed entries
    static class ParsedEntry {
        final Long intervalId;
        final java.time.LocalTime open;
        final java.time.LocalTime close;

        ParsedEntry(Long intervalId, java.time.LocalTime open, java.time.LocalTime close) {
            this.intervalId = intervalId;
            this.open = open;
            this.close = close;
        }
    }
}
