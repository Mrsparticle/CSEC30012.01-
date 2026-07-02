package com.fdu.werewolf.controller;

import com.fdu.werewolf.config.AuthInterceptor;
import com.fdu.werewolf.config.RequireLogin;
import com.fdu.werewolf.dto.ApiResponse;
import com.fdu.werewolf.dto.LoginRequest;
import com.fdu.werewolf.dto.LoginResult;
import com.fdu.werewolf.dto.RegisterRequest;
import com.fdu.werewolf.dto.UserDTO;
import com.fdu.werewolf.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ApiResponse<UserDTO> register(@RequestBody RegisterRequest request) {
        return ApiResponse.ok(userService.register(request));
    }

    @PostMapping("/login")
    public ApiResponse<LoginResult> login(@RequestBody LoginRequest request, HttpSession session) {
        LoginResult result = userService.login(request);
        session.setAttribute(AuthInterceptor.SESSION_USER_ID, result.getUserId());
        session.setAttribute(AuthInterceptor.SESSION_ROLE_TYPE, result.getRoleType());
        result.setToken(session.getId());
        return ApiResponse.ok(result);
    }

    @PostMapping("/logout")
    @RequireLogin
    public ApiResponse<Void> logout(HttpSession session) {
        session.invalidate();
        return ApiResponse.ok();
    }

    @GetMapping("/me")
    @RequireLogin
    public ApiResponse<UserDTO> me(HttpSession session) {
        Long userId = (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
        return ApiResponse.ok(UserDTO.from(userService.getUser(userId)));
    }

    @GetMapping("/list")
    @RequireLogin(roles = {"ADMIN"})
    public ApiResponse<List<UserDTO>> list(@RequestParam(required = false) String keyword,
                                           @RequestParam(required = false) String roleType,
                                           @RequestParam(required = false) String accountStatus,
                                           @RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "20") int size) {
        return ApiResponse.ok(userService.listUsers(keyword, roleType, accountStatus, page, size));
    }

    @PutMapping("/{userId}/status")
    @RequireLogin(roles = {"ADMIN"})
    public ApiResponse<Void> updateStatus(@PathVariable Long userId, @RequestBody Map<String, String> body, HttpSession session) {
        Long operatorId = (Long) session.getAttribute(AuthInterceptor.SESSION_USER_ID);
        userService.changeStatus(operatorId, userId, body.get("accountStatus"));
        return ApiResponse.ok();
    }

    @PutMapping("/{userId}/role")
    @RequireLogin(roles = {"ADMIN"})
    public ApiResponse<Void> updateRole(@PathVariable Long userId, @RequestBody Map<String, String> body) {
        userService.changeRole(userId, body.get("roleType"));
        return ApiResponse.ok();
    }

    @PutMapping("/{userId}/password")
    @RequireLogin(roles = {"ADMIN"})
    public ApiResponse<Void> resetPassword(@PathVariable Long userId, @RequestBody Map<String, String> body) {
        userService.resetPassword(userId, body.get("password"));
        return ApiResponse.ok();
    }
}
