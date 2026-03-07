package com.redbook.dto;

import lombok.Data;

@Data
public class InteractionRequest {
    private Long contentId;
    private Integer type;
    private String commentContent;
    private Long followedId;
    private Long commentId;
    private Long parentId;
}
