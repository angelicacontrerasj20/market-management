package org.codecraft.model;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class StoreRequest {
    private Long adminId;
    private String name;
    private String phone;
    private String email;
    private String description;
}

