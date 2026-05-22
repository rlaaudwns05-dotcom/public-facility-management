package com.facility.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FacilityRequest {
    private String name;
    private String type;
    private String address;
    private Integer capacity;
    private String operatingHours;
    private String contact;
    private String status;
}
