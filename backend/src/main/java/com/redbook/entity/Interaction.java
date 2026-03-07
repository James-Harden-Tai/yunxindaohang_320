package com.redbook.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "interaction")
public class Interaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "inter_id")
    private Long interId;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "content_id")
    private Long contentId;
    
    @Column(name = "inter_type")
    private Integer interType;
    
    @Column(name = "comment_content", length = 200)
    private String commentContent;
    
    @Column(name = "like_count")
    private Integer likeCount = 0;
    
    @Column(name = "parent_id")
    private Long parentId;
    
    @Column(name = "create_time")
    private LocalDateTime createTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}
