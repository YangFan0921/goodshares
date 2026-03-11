package com.graduation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.graduation.model.User;
import com.graduation.vo.FollowStatsVo;
import com.graduation.vo.MyProfileDetailVo;
import com.graduation.vo.PublicUserProfileVo;
import com.graduation.vo.RegisterVo;
import com.graduation.vo.ResetPasswordByPhoneVo;
import com.graduation.vo.ResetPasswordVo;
import com.graduation.vo.UserInfoVo;
import com.graduation.vo.UserVo;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public interface IUserService extends IService<User> {

    void registerStudent(RegisterVo registerVo);

    List<User> getTeachers();

    Map<String, User> getTeacherMap();

    UserVo getCurrentUserVo(String username);

    MyProfileDetailVo getMyProfileDetail(String username);

    PublicUserProfileVo getPublicProfile(String username, Integer id);

    User getMyInfo(String username);

    String updateMyInfo(String username, UserInfoVo userInfoVo);

    String uploadAvatar(MultipartFile file) throws IOException;

    String ResetPassword(String username, ResetPasswordVo resetPasswordVo);

    String resetPasswordByPhone(ResetPasswordByPhoneVo resetPasswordByPhoneVo);

    FollowStatsVo getFollowStats(String username, Integer targetUserId);

    void invalidateTeacherCache();
}
