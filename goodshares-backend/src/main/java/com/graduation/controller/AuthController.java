package com.graduation.controller;

import com.graduation.exception.ServiceException;
import com.graduation.mapper.UserMapper;
import com.graduation.model.Permission;
import com.graduation.model.Role;
import com.graduation.model.User;
import com.graduation.service.IUserService;
import com.graduation.utils.JwtUtils;
import com.graduation.utils.Result;
import com.graduation.vo.RegisterVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
@Slf4j
public class AuthController {

    @Resource
    private UserMapper userMapper;

    @Resource
    private IUserService userService;

    @Resource
    private JwtUtils jwtUtils;

    private PasswordEncoder encoder = new BCryptPasswordEncoder();

    @PostMapping("/login")
    public Result login(@RequestParam String username, @RequestParam String password) {
        User user = userMapper.findUserByUsername(username);
        if (user == null) {
            return Result.error("401", "用户名不存在");
        }
        if (user.getEnabled() == 0) {
            return Result.error("401", "账号已被禁用");
        }
        if (user.getLocked() == 1) {
            return Result.error("401", "账号已被锁定");
        }

        String dbPassword = user.getPassword().replace("{bcrypt}", "");
        if (!encoder.matches(password, dbPassword)) {
            return Result.error("401", "用户名或密码错误");
        }

        List<String> authorities = new ArrayList<>();
        List<Permission> permissions = userMapper.findUserPermissionsById(user.getId());
        for (Permission p : permissions) {
            authorities.add(p.getName());
        }
        List<Role> roles = userMapper.findUserRolesById(user.getId());
        for (Role r : roles) {
            authorities.add(r.getName());
        }

        String token = jwtUtils.generateToken(user.getUsername(), user.getId(), user.getType(), authorities);

        LoginResult loginResult = new LoginResult();
        loginResult.setToken(token);
        loginResult.setUserId(user.getId());
        loginResult.setUsername(user.getUsername());
        loginResult.setNickname(user.getNickname());
        loginResult.setType(user.getType());
        loginResult.setAvatarUrl(user.getAvatarUrl());
        loginResult.setRoles(roles.stream().map(Role::getName).collect(Collectors.toList()));

        return Result.success(loginResult);
    }

    @PostMapping("/register")
    public Result register(@Validated RegisterVo registerVo, BindingResult result) {
        if (result.hasErrors()) {
            String msg = result.getFieldError().getDefaultMessage();
            return Result.error("400", msg);
        }
        try {
            userService.registerStudent(registerVo);
            return Result.success("注册成功");
        } catch (ServiceException e) {
            return Result.error("400", e.getMessage());
        }
    }

    @lombok.Data
    public static class LoginResult {
        private String token;
        private Integer userId;
        private String username;
        private String nickname;
        private Integer type;
        private String avatarUrl;
        private List<String> roles;
    }
}
