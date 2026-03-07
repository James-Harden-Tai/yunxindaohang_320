package com.redbook.dto;

import lombok.Data;

@Data
public class ContentPublishRequest {
    private String title;
    private String content;
    private String tags;
    private Integer contentType;
    private String fileUrl;
    private String coverUrl;
}
