package com.redbook.dto;

import lombok.Data;

@Data
public class ReportRequest {
    private Integer targetType;
    private Long targetId;
    private String reason;
}
