package com.redbook.dto;

import lombok.Data;

@Data
public class UserUpdateRequest {
    private String nickname;
    private String avatar;
    private String intro;
    private String backgroundImage;
}
