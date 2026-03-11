package com.graduation.controller;

import com.graduation.utils.Result;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HomeController {

    public static final GrantedAuthority STUDENT = new SimpleGrantedAuthority("ROLE_STUDENT");
    public static final GrantedAuthority TEACHER = new SimpleGrantedAuthority("ROLE_TEACHER");

    @GetMapping("/role")
    public Result getRole(@AuthenticationPrincipal UserDetails user) {
        Map<String, Object> data = new HashMap<>();
        if (user.getAuthorities().contains(TEACHER)) {
            data.put("role", "teacher");
        } else if (user.getAuthorities().contains(STUDENT)) {
            data.put("role", "student");
        }
        data.put("username", user.getUsername());
        return Result.success(data);
    }
}
