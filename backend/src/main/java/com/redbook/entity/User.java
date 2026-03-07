package com.redbook.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long userId;
    
    @Column(name = "phone", unique = true, length = 20)
    private String phone;
    
    @Column(name = "password", length = 100)
    private String password;
    
    @Column(name = "nickname", unique = true, length = 20)
    private String nickname;
    
    @Column(name = "avatar", length = 255)
    private String avatar = "/default-avatar.png";
    
    @Column(name = "intro", length = 100)
    private String intro;
    
    @Column(name = "background_image", length = 500)
    private String backgroundImage;
    
    @Column(name = "create_time")
    private LocalDateTime createTime;
    
    @Column(name = "status")
    private Integer status = 0;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
    }
}
