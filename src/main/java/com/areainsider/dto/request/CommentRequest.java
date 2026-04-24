package com.areainsider.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentRequest {

    @NotBlank(message = "Parent type is required")
    private String parentType;  // REVIEW, COMPLAINT, LISTING

    @NotBlank(message = "Parent ID is required")
    private String parentId;

    @NotBlank(message = "Comment text is required")
    private String text;
}