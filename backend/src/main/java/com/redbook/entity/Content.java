package com.redbook.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "content")
public class Content {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "content_id")
    private Long contentId;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "title", length = 30, nullable = false)
    private String title;
    
    @Column(name = "content", length = 500)
    private String content;
    
    @Column(name = "tags", length = 100)
    private String tags;
    
    @Column(name = "content_type")
    private Integer contentType;
    
    @Column(name = "file_url", length = 1000)
    private String fileUrl;
    
    @Column(name = "cover_url", length = 255)
    private String coverUrl;
    
    @Column(name = "like_count")
    private Integer likeCount = 0;
    
    @Column(name = "collect_count")
    private Integer collectCount = 0;
    
    @Column(name = "comment_count")
    private Integer commentCount = 0;
    
    @Column(name = "create_time")
    private LocalDateTime createTime;
    
    @Column(name = "status")
    private Integer status = 0;
    
    @Column(name = "category")
    private String category;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        if (category == null || category.isEmpty()) {
            String[] categories = {"recommend", "fashion", "food", "beauty", "movie", "work", "emotion", "home", "game", "travel", "fitness"};
            category = categories[new java.util.Random().nextInt(categories.length)];
        }
    }
}
