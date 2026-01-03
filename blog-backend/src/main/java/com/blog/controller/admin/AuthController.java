package com.blog.controller.admin;

import com.blog.dto.LoginRequest;
import com.blog.service.AuthService;
import com.blog.vo.ApiResponse;
import com.blog.vo.LoginResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ApiResponse<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ApiResponse.success(response);
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout() {
        // JWT is stateless, just return success
        return ApiResponse.success("登出成功", null);
    }
}
