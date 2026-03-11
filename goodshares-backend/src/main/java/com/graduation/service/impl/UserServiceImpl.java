package com.graduation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.graduation.config.UploadPathResolver;
import com.graduation.exception.ServiceException;
import com.graduation.mapper.AnswerMapper;
import com.graduation.mapper.ClassroomMapper;
import com.graduation.mapper.CommentMapper;
import com.graduation.mapper.QuestionMapper;
import com.graduation.mapper.UserFollowMapper;
import com.graduation.mapper.UserMapper;
import com.graduation.mapper.UserRoleMapper;
import com.graduation.model.Answer;
import com.graduation.model.Classroom;
import com.graduation.model.Comment;
import com.graduation.model.Question;
import com.graduation.model.User;
import com.graduation.model.UserFollow;
import com.graduation.model.UserRole;
import com.graduation.service.IQuestionService;
import com.graduation.service.IUserService;
import com.graduation.utils.SchemaSupportService;
import com.graduation.vo.FollowStatsVo;
import com.graduation.vo.MyProfileDetailVo;
import com.graduation.vo.PublicUserProfileVo;
import com.graduation.vo.RecentAnswerItemVo;
import com.graduation.vo.RecentQuestionItemVo;
import com.graduation.vo.RegisterVo;
import com.graduation.vo.ResetPasswordByPhoneVo;
import com.graduation.vo.ResetPasswordVo;
import com.graduation.vo.UserInfoVo;
import com.graduation.vo.UserVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    private List<User> teachers = new CopyOnWriteArrayList<>();
    private Map<String, User> teacherMap = new ConcurrentHashMap<>();

    @Resource
    private UserMapper userMapper;
    @Resource
    private ClassroomMapper classroomMapper;
    @Resource
    private UserRoleMapper userRoleMapper;
    @Resource
    private QuestionMapper questionMapper;
    @Resource
    private AnswerMapper answerMapper;
    @Resource
    private CommentMapper commentMapper;
    @Resource
    private UserFollowMapper userFollowMapper;
    @Resource
    private IQuestionService questionService;
    @Resource
    private SchemaSupportService schemaSupportService;
    @Resource
    private UploadPathResolver uploadPathResolver;

    private PasswordEncoder encoder = new BCryptPasswordEncoder();

    @Value("${app.base-url}")
    private String baseUrl;

    @Override
    public void registerStudent(RegisterVo registerVo) {
        if (!Objects.equals(registerVo.getPassword(), registerVo.getConfirm())) {
            throw new ServiceException("两次输入的密码不一致");
        }
        QueryWrapper<Classroom> query = new QueryWrapper<>();
        query.eq("invite_code", registerVo.getInviteCode());
        Classroom classroom = classroomMapper.selectOne(query);
        if (classroom == null) {
            throw new ServiceException("邀请码不正确");
        }
        User user = userMapper.findUserByUsername(registerVo.getPhone());
        if (user != null) {
            throw new ServiceException("手机号已经被注册");
        }
        User created = new User()
                .setUsername(registerVo.getPhone())
                .setNickname(registerVo.getNickname())
                .setPassword("{bcrypt}" + encoder.encode(registerVo.getPassword()))
                .setClassroomId(classroom.getId())
                .setCreatetime(LocalDateTime.now())
                .setEnabled(1)
                .setLocked(0)
                .setType(0);
        int num = userMapper.insert(created);
        if (num != 1) {
            throw new ServiceException("服务器繁忙,请稍后再试");
        }
        UserRole userRole = new UserRole()
                .setUserId(created.getId())
                .setRoleId(2);
        num = userRoleMapper.insert(userRole);
        if (num != 1) {
            throw new ServiceException("服务器繁忙,请稍后再试");
        }
    }

    @Override
    public List<User> getTeachers() {
        if (teachers.isEmpty()) {
            synchronized (teachers) {
                if (teachers.isEmpty()) {
                    QueryWrapper<User> queryWrapper = new QueryWrapper<>();
                    queryWrapper.eq("type", 1);
                    teachers = userMapper.selectList(queryWrapper);
                    for (User user : teachers) {
                        teacherMap.put(user.getNickname(), user);
                    }
                }
            }
        }
        return teachers;
    }

    @Override
    public Map<String, User> getTeacherMap() {
        if (teachers.isEmpty()) {
            getTeachers();
        }
        return teacherMap;
    }

    @Override
    public UserVo getCurrentUserVo(String username) {
        UserVo userVo = userMapper.findUserVoByUsername(username);
        userVo.setQuestions(questionService.countQuestionsByUserId(userVo.getId()));
        userVo.setCollections(questionService.collectQuestionsByUserId(userVo.getId()));
        userVo.setFollowingCount(safeFollowingCount(userVo.getId()));
        userVo.setFollowerCount(safeFollowerCount(userVo.getId()));
        return userVo;
    }

    @Override
    public MyProfileDetailVo getMyProfileDetail(String username) {
        User user = userMapper.findUserByUsername(username);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        List<RecentQuestionItemVo> recentQuestions = questionMapper.selectRecentQuestionsByUserId(user.getId(), 5);
        List<RecentAnswerItemVo> recentAnswers = answerMapper.selectRecentAnswersByUserId(user.getId(), 5);
        for (RecentAnswerItemVo answer : recentAnswers) {
            answer.setSnippet(buildSnippet(answer.getSnippet()));
        }
        return new MyProfileDetailVo()
                .setId(user.getId())
                .setUsername(user.getUsername())
                .setNickname(user.getNickname())
                .setAvatarUrl(user.getAvatarUrl())
                .setSex(user.getSex())
                .setBirthday(user.getBirthday())
                .setSelfIntroduction(user.getSelfIntroduction())
                .setType(user.getType())
                .setQuestionCount(safeCount(questionService.countQuestionsByUserId(user.getId())))
                .setAnswerCount(safeCount(answerMapper.countByUserId(user.getId())))
                .setCommentCount(safeCount(commentMapper.countByUserId(user.getId())))
                .setCollectionCount(safeCount(questionService.collectQuestionsByUserId(user.getId())))
                .setFollowingCount(safeFollowingCount(user.getId()))
                .setFollowerCount(safeFollowerCount(user.getId()))
                .setRecentQuestions(recentQuestions)
                .setRecentAnswers(recentAnswers);
    }

    @Override
    public PublicUserProfileVo getPublicProfile(String username, Integer id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        User currentUser = userMapper.findUserByUsername(username);
        boolean followed = currentUser != null && !Objects.equals(currentUser.getId(), id) && isFollowedByCurrentUser(currentUser.getId(), id);
        return new PublicUserProfileVo()
                .setId(user.getId())
                .setNickname(user.getNickname())
                .setAvatarUrl(user.getAvatarUrl())
                .setSex(user.getSex())
                .setSelfIntroduction(user.getSelfIntroduction())
                .setType(user.getType())
                .setQuestions(safeCount(questionService.countQuestionsByUserId(user.getId())))
                .setCollections(safeCount(questionService.collectQuestionsByUserId(user.getId())))
                .setFollowingCount(safeFollowingCount(user.getId()))
                .setFollowerCount(safeFollowerCount(user.getId()))
                .setFollowedByCurrentUser(followed);
    }

    @Override
    public User getMyInfo(String username) {
        return userMapper.findUserByUsername(username);
    }

    @Override
    public String updateMyInfo(String username, UserInfoVo userInfoVo) {
        User user = userMapper.findUserByUsername(username);
        LocalDate birthday = StringUtils.hasText(userInfoVo.getBirthday()) ? LocalDate.parse(userInfoVo.getBirthday()) : null;
        user.setAvatarUrl(userInfoVo.getAvatarUrl())
                .setNickname(userInfoVo.getNickname())
                .setBirthday(birthday)
                .setSelfIntroduction(userInfoVo.getSelfIntroduction())
                .setSex(userInfoVo.getSex());
        int num = userMapper.updateById(user);
        syncNickname(user.getId(), userInfoVo.getNickname());
        if (num != 1) {
            throw new ServiceException("服务器繁忙,请稍后再试");
        }
        return "修改成功";
    }

    @Override
    public String uploadAvatar(MultipartFile file) throws IOException {
        String fileName = requireUploadFileName(file);
        String suffix = fileName.substring(fileName.lastIndexOf("."));
        File uploadParentFile = uploadPathResolver.getUploadDir();
        uploadParentFile.mkdirs();
        fileName = UUID.randomUUID() + suffix;
        File uploadFile = new File(uploadParentFile, fileName);
        file.transferTo(uploadFile);
        return baseUrl + "/upload/" + fileName;
    }

    @Override
    public String ResetPassword(String username, ResetPasswordVo resetPasswordVo) {
        if (!Objects.equals(resetPasswordVo.getNewPassword(), resetPasswordVo.getConfirmPassword())) {
            return "两次输入的密码不一致";
        }
        User user = userMapper.findUserByUsername(username);
        String inputPassword = resetPasswordVo.getOldPassword();
        String userPassword = user.getPassword().replace("{bcrypt}", "");
        if (encoder.matches(inputPassword, userPassword)) {
            user.setPassword("{bcrypt}" + encoder.encode(resetPasswordVo.getNewPassword()));
            int num = userMapper.updateById(user);
            if (num != 1) {
                throw new ServiceException("服务器繁忙,请稍后再试");
            }
            return "修改成功";
        }
        return "原密码错误";
    }

    @Override
    public String resetPasswordByPhone(ResetPasswordByPhoneVo resetPasswordByPhoneVo) {
        if (!Objects.equals(resetPasswordByPhoneVo.getPassword(), resetPasswordByPhoneVo.getConfirmPassword())) {
            return "两次输入的密码不一致";
        }
        QueryWrapper<User> query = new QueryWrapper<>();
        query.eq("username", resetPasswordByPhoneVo.getUsername());
        User user = userMapper.selectOne(query);
        if (user == null) {
            return "此用户不存在";
        }
        user.setPassword("{bcrypt}" + encoder.encode(resetPasswordByPhoneVo.getPassword()));
        int num = userMapper.updateById(user);
        if (num != 1) {
            throw new ServiceException("服务器繁忙,请稍后再试");
        }
        return "修改成功";
    }

    @Override
    public FollowStatsVo getFollowStats(String username, Integer targetUserId) {
        User currentUser = userMapper.findUserByUsername(username);
        User targetUser = userMapper.selectById(targetUserId);
        if (targetUser == null) {
            throw new ServiceException("用户不存在");
        }
        boolean followed = currentUser != null && isFollowedByCurrentUser(currentUser.getId(), targetUserId);
        return new FollowStatsVo()
                .setFollowingCount(safeFollowingCount(targetUserId))
                .setFollowerCount(safeFollowerCount(targetUserId))
                .setFollowedByCurrentUser(followed);
    }

    @Override
    public void invalidateTeacherCache() {
        synchronized (teachers) {
            synchronized (teacherMap) {
                teachers.clear();
                teacherMap.clear();
            }
        }
    }

    private void syncNickname(Integer userId, String nickname) {
        QueryWrapper<Question> questionQueryWrapper = new QueryWrapper<>();
        questionQueryWrapper.eq("user_id", userId);
        List<Question> questions = questionMapper.selectList(questionQueryWrapper);
        for (Question question : questions) {
            question.setUserNickName(nickname);
            questionMapper.updateById(question);
        }

        QueryWrapper<Answer> answerQueryWrapper = new QueryWrapper<>();
        answerQueryWrapper.eq("user_id", userId);
        List<Answer> answers = answerMapper.selectList(answerQueryWrapper);
        for (Answer answer : answers) {
            answer.setUserNickName(nickname);
            answerMapper.updateById(answer);
        }

        QueryWrapper<Comment> commentQueryWrapper = new QueryWrapper<>();
        commentQueryWrapper.eq("user_id", userId);
        List<Comment> comments = commentMapper.selectList(commentQueryWrapper);
        for (Comment comment : comments) {
            comment.setUserNickName(nickname);
            commentMapper.updateById(comment);
        }
    }

    private String requireUploadFileName(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ServiceException("上传文件不能为空");
        }
        String fileName = file.getOriginalFilename();
        if (!StringUtils.hasText(fileName) || !fileName.contains(".")) {
            throw new ServiceException("上传文件格式不正确");
        }
        return fileName;
    }

    private Integer safeCount(Integer count) {
        return count == null ? 0 : count;
    }

    private Integer safeFollowingCount(Integer userId) {
        if (!schemaSupportService.hasUserFollowTable()) {
            schemaSupportService.warnFeatureUnavailable("user_follow", "user follow read");
            return 0;
        }
        try {
            return safeCount(userFollowMapper.countFollowing(userId));
        } catch (BadSqlGrammarException e) {
            if (schemaSupportService.isMissingSchemaException(e)) {
                schemaSupportService.warnFeatureUnavailable("user_follow", "user follow read");
                return 0;
            }
            throw e;
        }
    }

    private Integer safeFollowerCount(Integer userId) {
        if (!schemaSupportService.hasUserFollowTable()) {
            schemaSupportService.warnFeatureUnavailable("user_follow", "user follow read");
            return 0;
        }
        try {
            return safeCount(userFollowMapper.countFollowers(userId));
        } catch (BadSqlGrammarException e) {
            if (schemaSupportService.isMissingSchemaException(e)) {
                schemaSupportService.warnFeatureUnavailable("user_follow", "user follow read");
                return 0;
            }
            throw e;
        }
    }

    private boolean isFollowedByCurrentUser(Integer currentUserId, Integer targetUserId) {
        if (!schemaSupportService.hasUserFollowTable()) {
            schemaSupportService.warnFeatureUnavailable("user_follow", "user follow read");
            return false;
        }
        QueryWrapper<UserFollow> query = new QueryWrapper<>();
        query.eq("user_id", currentUserId).eq("follow_user_id", targetUserId);
        try {
            return userFollowMapper.selectCount(query) > 0;
        } catch (BadSqlGrammarException e) {
            if (schemaSupportService.isMissingSchemaException(e)) {
                schemaSupportService.warnFeatureUnavailable("user_follow", "user follow read");
                return false;
            }
            throw e;
        }
    }

    private String buildSnippet(String content) {
        if (!StringUtils.hasText(content)) {
            return "";
        }
        String plain = content
                .replaceAll("<[^>]+>", " ")
                .replace("&nbsp;", " ")
                .replaceAll("\\s+", " ")
                .trim();
        if (plain.length() <= 72) {
            return plain;
        }
        return plain.substring(0, 72) + "...";
    }

    private Timer timer = new Timer();
    {
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                invalidateTeacherCache();
            }
        }, 30 * 60 * 1000, 30 * 60 * 1000);
    }
}
