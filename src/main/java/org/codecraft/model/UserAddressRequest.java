package org.codecraft.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.codecraft.entity.AddressType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
public class UserAddressRequest {
    private Long addressId;
    private Long userId;
    private AddressTypeModel addressType;
    private String street;
    private String numberExterior;
    private String numberInterior;
    private String suburb;
    private String city;
    private String state;
    private String zipCode;
    private String country;
    private BigDecimal latitude;
    private BigDecimal longitude;
    private LocalDateTime dateCreated;
    private LocalDateTime dateUpdated;
}
