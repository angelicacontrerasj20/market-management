package org.codecraft.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
public class StoreScheduleRequest {
    // 0=domingo, 1=lunes, etc.
    private Integer day;
    // times as array of intervals
    private List<StoreScheduleTimeRequest> time;
}
