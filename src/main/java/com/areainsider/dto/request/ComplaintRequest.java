package com.areainsider.dto.request;

import com.areainsider.enums.ComplaintCategory;
import com.areainsider.enums.Severity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ComplaintRequest {

    private String areaId;
    private ComplaintCategory category;
    private String title;
    private String description;
    private Double latitude;
    private Double longitude;
    private String address;
    private String landmark;
    private List<String> photos;
    private Severity severity;
}