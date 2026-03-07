package com.redbook.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "follow")
public class Follow {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "follow_id")
    private Long followId;
    
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "followed_id")
    private Long followedId;
    
    @Column(name = "create_time")
    private LocalDateTime createTime;
    
    @Column(name = "status")
    private Integer status = 0;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}
