package com.example.smarteurosupply.dto.company;

import lombok.Data;

@Data
public class CompanyReviewRequest {
    private Integer companyId;
    private Boolean approved;
    private String reason;
}
