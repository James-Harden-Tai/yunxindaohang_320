package com.redbook.dto;

import lombok.Data;

@Data
public class ContentDTO {
    private Long contentId;
    private Long userId;
    private String title;
    private String content;
    private String tags;
    private Integer contentType;
    private String fileUrl;
    private String coverUrl;
    private Integer likeCount;
    private Integer collectCount;
    private Integer commentCount;
    private String createTime;
    private String nickname;
    private String avatar;
    private Boolean isLiked;
    private Boolean isCollected;
    private String category;
}
