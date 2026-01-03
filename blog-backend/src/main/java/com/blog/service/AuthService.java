package com.blog.service;

import com.blog.dto.LoginRequest;
import com.blog.vo.LoginResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    void initAdminUser();
}
