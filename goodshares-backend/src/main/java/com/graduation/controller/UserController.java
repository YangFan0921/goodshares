package com.graduation.controller;

import com.github.pagehelper.PageInfo;
import com.graduation.service.IFollowService;
import com.graduation.service.IUserService;
import com.graduation.vo.FollowStatsVo;
import com.graduation.vo.FollowUserItemVo;
import com.graduation.vo.MyProfileDetailVo;
import com.graduation.vo.PublicUserProfileVo;
import com.graduation.vo.ResetPasswordByPhoneVo;
import com.graduation.vo.ResetPasswordVo;
import com.graduation.vo.UserInfoVo;
import com.graduation.vo.UserVo;
import com.graduation.model.User;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Slf4j
@RequestMapping("/api/users")
public class UserController {

    @Resource
    private IUserService userService;
    @Resource
    private IFollowService followService;

    @GetMapping("/master")
    public List<User> teachers() {
        return userService.getTeachers();
    }

    @GetMapping("/me")
    public UserVo getUserVo(@AuthenticationPrincipal UserDetails user) {
        return userService.getCurrentUserVo(user.getUsername());
    }

    @GetMapping("/myProfile")
    public MyProfileDetailVo getMyProfile(@AuthenticationPrincipal UserDetails user) {
        return userService.getMyProfileDetail(user.getUsername());
    }

    @GetMapping("/{id}/profile")
    public PublicUserProfileVo getPublicProfile(@AuthenticationPrincipal UserDetails user, @PathVariable Integer id) {
        return userService.getPublicProfile(user.getUsername(), id);
    }

    @GetMapping("/{id}/followStats")
    public FollowStatsVo getFollowStats(@AuthenticationPrincipal UserDetails user, @PathVariable Integer id) {
        return userService.getFollowStats(user.getUsername(), id);
    }

    @PostMapping("/{id}/follow")
    public Integer follow(@AuthenticationPrincipal UserDetails user, @PathVariable Integer id) {
        return followService.followUser(user.getUsername(), id);
    }

    @DeleteMapping("/{id}/follow")
    public Integer unfollow(@AuthenticationPrincipal UserDetails user, @PathVariable Integer id) {
        return followService.unfollowUser(user.getUsername(), id);
    }

    @GetMapping("/follows")
    public PageInfo<FollowUserItemVo> getFollows(@AuthenticationPrincipal UserDetails user,
            @RequestParam(defaultValue = "following") String tab,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return followService.getFollowUsers(user.getUsername(), tab, pageNum, pageSize);
    }

    @GetMapping("/myInfo")
    public User getMyInfo(@AuthenticationPrincipal UserDetails user) {
        return userService.getMyInfo(user.getUsername());
    }

    @PostMapping("/updateMyInfo")
    public String updateMyInfo(@AuthenticationPrincipal UserDetails user,
            @Validated UserInfoVo userInfoVo,
            BindingResult result) {
        if (result.hasErrors()) {
            return result.getFieldError().getDefaultMessage();
        }
        return userService.updateMyInfo(user.getUsername(), userInfoVo);
    }

    @PostMapping("/resetPassword")
    public String resetPassword(@AuthenticationPrincipal UserDetails user,
            @Validated ResetPasswordVo resetPassword,
            BindingResult result) {
        if (result.hasErrors()) {
            return result.getFieldError().getDefaultMessage();
        }
        return userService.ResetPassword(user.getUsername(), resetPassword);
    }

    @PostMapping("/resetPasswordByPhone")
    public String resetPasswordByPhone(@Validated ResetPasswordByPhoneVo resetPasswordByPhoneVo,
            BindingResult result) {
        if (result.hasErrors()) {
            return result.getFieldError().getDefaultMessage();
        }
        return userService.resetPasswordByPhone(resetPasswordByPhoneVo);
    }

    @GetMapping("/search")
    public List<UserVo> searchUsers(@RequestParam String keyword) {
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<User> query = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        query.like("nickname", keyword).select("id", "username", "nickname", "avatar_url", "type", "self_introduction")
                .last("LIMIT 20");
        List<User> list = userService.list(query);
        return list.stream().map(u -> {
            UserVo vo = new UserVo();
            vo.setId(u.getId());
            vo.setUsername(u.getUsername());
            vo.setNickname(u.getNickname());
            vo.setAvatarUrl(u.getAvatarUrl());
            vo.setType(u.getType());
            return vo;
        }).collect(java.util.stream.Collectors.toList());
    }
}
