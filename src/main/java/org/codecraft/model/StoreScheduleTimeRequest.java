package org.codecraft.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class StoreScheduleTimeRequest {
    private String openTime;
    private String closeTime;
    private Integer intervalId;
}

