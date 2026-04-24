package com.areainsider.dto.request;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateProfileRequest {

    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String fullName;

    private String phone;

    private String profileImage;

    // Location update
    private Double latitude;
    private Double longitude;
    private String areaName;
    private String city;
    private String state;
    private String pincode;
}