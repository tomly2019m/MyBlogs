package com.blog.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {

    private String token;
    private String username;
    private String nickname;
    private String avatar;
    private String role;
}
