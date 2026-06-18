package io.donghun.quizy.user.controller;

import io.donghun.quizy.common.constants.SuccessCode;
import io.donghun.quizy.common.dto.ApiResponse;
import io.donghun.quizy.user.dto.*;
import io.donghun.quizy.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping("/api/v1/users/register")
    public ApiResponse<Void> signUp(
            @Valid @RequestBody SignupRequest request
    ) {
        userService.signUp(request);
        return ApiResponse.ok(null, SuccessCode.USER_CREATED.getSuccessMessage());
    }


    @PostMapping("/api/v1/auth/login")
    public ApiResponse<LoginResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        return ApiResponse.ok(userService.login(request), SuccessCode.USER_LOGIN.getSuccessMessage());
    }

    @GetMapping("/api/v1/users/me")
    public ApiResponse<UserResponse> getMyInfo(
            @AuthenticationPrincipal AccessTokenBody loginUser
    ) {
        UserResponse response = userService.getMyInfo(loginUser.id());
        return ApiResponse.ok(response, SuccessCode.USER_READ.getSuccessMessage());
    }
}
