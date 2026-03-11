package com.graduation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduation.exception.ServiceException;
import com.graduation.mapper.AdminMapper;
import com.graduation.mapper.AnswerMapper;
import com.graduation.mapper.ArticleCommentMapper;
import com.graduation.mapper.ArticleMapper;
import com.graduation.mapper.CommentMapper;
import com.graduation.mapper.ContentReportMapper;
import com.graduation.mapper.QuestionMapper;
import com.graduation.mapper.RoleMapper;
import com.graduation.mapper.UserMapper;
import com.graduation.mapper.UserRoleMapper;
import com.graduation.model.Answer;
import com.graduation.model.Article;
import com.graduation.model.ArticleComment;
import com.graduation.model.Comment;
import com.graduation.model.ContentReport;
import com.graduation.model.Question;
import com.graduation.model.Role;
import com.graduation.model.User;
import com.graduation.model.UserRole;
import com.graduation.service.IAdminService;
import com.graduation.service.IUserService;
import com.graduation.vo.AdminAnswerItemVo;
import com.graduation.vo.AdminArticleCommentItemVo;
import com.graduation.vo.AdminArticleItemVo;
import com.graduation.vo.AdminCommentItemVo;
import com.graduation.vo.AdminOverviewVo;
import com.graduation.vo.AdminQuestionItemVo;
import com.graduation.vo.AdminUserItemVo;
import com.graduation.vo.AdminUserRoleUpdateVo;
import com.graduation.vo.AdminUserStateUpdateVo;
import com.graduation.vo.AdminVisibilityUpdateVo;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class AdminServiceImpl implements IAdminService {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";
    private static final String ROLE_TEACHER = "ROLE_TEACHER";
    private static final String ROLE_STUDENT = "ROLE_STUDENT";

    @Resource
    private AdminMapper adminMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private RoleMapper roleMapper;
    @Resource
    private UserRoleMapper userRoleMapper;
    @Resource
    private QuestionMapper questionMapper;
    @Resource
    private AnswerMapper answerMapper;
    @Resource
    private CommentMapper commentMapper;
    @Resource
    private ArticleMapper articleMapper;
    @Resource
    private ArticleCommentMapper articleCommentMapper;
    @Resource
    private ContentReportMapper contentReportMapper;
    @Resource
    private IUserService userService;

    @Override
    public AdminOverviewVo getOverview() {
        AdminOverviewVo vo = new AdminOverviewVo();
        QueryWrapper<Question> visibleQuestionQuery = new QueryWrapper<Question>().eq("delete_status", 0);
        QueryWrapper<Answer> visibleAnswerQuery = new QueryWrapper<Answer>().eq("visible_status", 1);
        vo.setTotalQuestions(questionMapper.selectCount(visibleQuestionQuery));
        vo.setTotalAnswers(answerMapper.selectCount(visibleAnswerQuery));
        vo.setTotalUsers(userMapper.selectCount(new QueryWrapper<User>()));
        vo.setTodayNewQuestions(questionMapper.countTodayNewQuestions());
        vo.setPendingReports(contentReportMapper.selectCount(new QueryWrapper<ContentReport>().eq("status", ContentReport.STATUS_PENDING)));
        vo.setLockedUsers(userMapper.selectCount(new QueryWrapper<User>().eq("locked", 1)));
        vo.setDisabledUsers(userMapper.selectCount(new QueryWrapper<User>().eq("enabled", 0)));
        vo.setHiddenQuestions(questionMapper.selectCount(new QueryWrapper<Question>().eq("delete_status", 1)));
        vo.setHiddenArticles(articleMapper.selectCount(new QueryWrapper<Article>().eq("status", 1)));
        vo.setHiddenAnswers(answerMapper.selectCount(new QueryWrapper<Answer>().eq("visible_status", 0)));
        vo.setHiddenComments(commentMapper.selectCount(new QueryWrapper<Comment>().eq("visible_status", 0)));
        vo.setHiddenArticleComments(articleCommentMapper.selectCount(new QueryWrapper<ArticleComment>().eq("visible_status", 0)));

        List<String> last7Days = new ArrayList<String>();
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM-dd");
        for (int i = 6; i >= 0; i--) {
            last7Days.add(now.minusDays(i).format(formatter));
        }
        vo.setDateLabels(last7Days);
        vo.setQuestionTrend(fillTrend(questionMapper.selectQuestionTrend(), last7Days));
        vo.setAnswerTrend(fillTrend(answerMapper.selectAnswerTrend(), last7Days));
        vo.setTagDistribution(questionMapper.selectTopTagsDistribution());
        vo.setStatusDistribution(questionMapper.selectStatusDistribution());
        return vo;
    }

    @Override
    public PageInfo<AdminUserItemVo> listUsers(String keyword, String role, Integer enabled, Integer locked, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<AdminUserItemVo> users = adminMapper.selectAdminUsers(trim(keyword), trim(role), enabled, locked);
        for (AdminUserItemVo item : users) {
            item.setRoles(splitRoles(item.getRoleNames()));
        }
        return new PageInfo<AdminUserItemVo>(users);
    }

    @Transactional
    @Override
    public void updateUserState(Integer userId, AdminUserStateUpdateVo vo, String operatorUsername) {
        User operator = requireUser(operatorUsername);
        User target = requireUser(userId);
        rejectProtectedUserChange(operator, target);
        target.setEnabled(Boolean.TRUE.equals(vo.getEnabled()) ? 1 : 0);
        target.setLocked(Boolean.TRUE.equals(vo.getLocked()) ? 1 : 0);
        if (userMapper.updateById(target) != 1) {
            throw new ServiceException("Failed to update user state");
        }
    }

    @Transactional
    @Override
    public void updateUserRole(Integer userId, AdminUserRoleUpdateVo vo, String operatorUsername) {
        User operator = requireUser(operatorUsername);
        User target = requireUser(userId);
        rejectProtectedUserChange(operator, target);
        String roleName = trim(vo.getRole());
        if (!ROLE_STUDENT.equals(roleName) && !ROLE_TEACHER.equals(roleName)) {
            throw new ServiceException("Unsupported role");
        }
        Role role = roleMapper.selectOne(new QueryWrapper<Role>().eq("name", roleName));
        if (role == null) {
            throw new ServiceException("Role not found");
        }

        userRoleMapper.delete(new QueryWrapper<UserRole>().eq("user_id", userId));
        UserRole userRole = new UserRole();
        userRole.setUserId(userId);
        userRole.setRoleId(role.getId());
        if (userRoleMapper.insert(userRole) != 1) {
            throw new ServiceException("Failed to update user role");
        }

        target.setType(ROLE_TEACHER.equals(roleName) ? 1 : 0);
        if (userMapper.updateById(target) != 1) {
            throw new ServiceException("Failed to sync user type");
        }
        userService.invalidateTeacherCache();
    }

    @Override
    public PageInfo<AdminQuestionItemVo> listQuestions(String keyword, String ownerKeyword, String visibility, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        return new PageInfo<AdminQuestionItemVo>(adminMapper.selectAdminQuestions(trim(keyword), trim(ownerKeyword), normalizeVisibility(visibility)));
    }

    @Override
    public PageInfo<AdminAnswerItemVo> listAnswers(String keyword, String ownerKeyword, String visibility, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        return new PageInfo<AdminAnswerItemVo>(adminMapper.selectAdminAnswers(trim(keyword), trim(ownerKeyword), normalizeVisibility(visibility)));
    }

    @Override
    public PageInfo<AdminCommentItemVo> listComments(String keyword, String ownerKeyword, String visibility, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        return new PageInfo<AdminCommentItemVo>(adminMapper.selectAdminComments(trim(keyword), trim(ownerKeyword), normalizeVisibility(visibility)));
    }

    @Override
    public PageInfo<AdminArticleItemVo> listArticles(String keyword, String ownerKeyword, String visibility, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        return new PageInfo<AdminArticleItemVo>(adminMapper.selectAdminArticles(trim(keyword), trim(ownerKeyword), normalizeVisibility(visibility)));
    }

    @Override
    public PageInfo<AdminArticleCommentItemVo> listArticleComments(String keyword, String ownerKeyword, String visibility, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        return new PageInfo<AdminArticleCommentItemVo>(adminMapper.selectAdminArticleComments(trim(keyword), trim(ownerKeyword), normalizeVisibility(visibility)));
    }

    @Transactional
    @Override
    public void updateQuestionVisibility(Integer questionId, AdminVisibilityUpdateVo vo, String operatorUsername) {
        User operator = requireUser(operatorUsername);
        Question question = questionMapper.selectById(questionId);
        if (question == null) {
            throw new ServiceException("Question not found");
        }
        question.setDeleteStatus(Boolean.TRUE.equals(vo.getVisible()) ? 0 : 1);
        question.setVisibilityNote(trim(vo.getNote()));
        question.setVisibilityUpdatedBy(operator.getId());
        question.setVisibilityUpdatedAt(LocalDateTime.now());
        if (questionMapper.updateById(question) != 1) {
            throw new ServiceException("Failed to update question visibility");
        }
    }

    @Transactional
    @Override
    public void updateAnswerVisibility(Long answerId, AdminVisibilityUpdateVo vo, String operatorUsername) {
        User operator = requireUser(operatorUsername);
        Answer answer = answerMapper.selectById(answerId);
        if (answer == null) {
            throw new ServiceException("Answer not found");
        }
        answer.setVisibleStatus(Boolean.TRUE.equals(vo.getVisible()) ? 1 : 0);
        answer.setVisibilityNote(trim(vo.getNote()));
        answer.setVisibilityUpdatedBy(operator.getId());
        answer.setVisibilityUpdatedAt(LocalDateTime.now());
        if (answerMapper.updateById(answer) != 1) {
            throw new ServiceException("Failed to update answer visibility");
        }
    }

    @Transactional
    @Override
    public void updateCommentVisibility(Long commentId, AdminVisibilityUpdateVo vo, String operatorUsername) {
        User operator = requireUser(operatorUsername);
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new ServiceException("Comment not found");
        }
        comment.setVisibleStatus(Boolean.TRUE.equals(vo.getVisible()) ? 1 : 0);
        comment.setVisibilityNote(trim(vo.getNote()));
        comment.setVisibilityUpdatedBy(operator.getId());
        comment.setVisibilityUpdatedAt(LocalDateTime.now());
        if (commentMapper.updateById(comment) != 1) {
            throw new ServiceException("Failed to update comment visibility");
        }
    }

    @Transactional
    @Override
    public void updateArticleVisibility(Integer articleId, AdminVisibilityUpdateVo vo, String operatorUsername) {
        User operator = requireUser(operatorUsername);
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new ServiceException("Article not found");
        }
        article.setStatus(Boolean.TRUE.equals(vo.getVisible()) ? 0 : 1);
        article.setVisibilityNote(trim(vo.getNote()));
        article.setVisibilityUpdatedBy(operator.getId());
        article.setVisibilityUpdatedAt(LocalDateTime.now());
        if (articleMapper.updateById(article) != 1) {
            throw new ServiceException("Failed to update article visibility");
        }
    }

    @Transactional
    @Override
    public void updateArticleCommentVisibility(Integer commentId, AdminVisibilityUpdateVo vo, String operatorUsername) {
        User operator = requireUser(operatorUsername);
        ArticleComment comment = articleCommentMapper.selectById(commentId);
        if (comment == null) {
            throw new ServiceException("Article comment not found");
        }
        comment.setVisibleStatus(Boolean.TRUE.equals(vo.getVisible()) ? 1 : 0);
        comment.setVisibilityNote(trim(vo.getNote()));
        comment.setVisibilityUpdatedBy(operator.getId());
        comment.setVisibilityUpdatedAt(LocalDateTime.now());
        if (articleCommentMapper.updateById(comment) != 1) {
            throw new ServiceException("Failed to update article comment visibility");
        }
    }

    private User requireUser(String username) {
        User user = userMapper.findUserByUsername(username);
        if (user == null) {
            throw new ServiceException("User not found");
        }
        return user;
    }

    private User requireUser(Integer userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException("User not found");
        }
        return user;
    }

    private void rejectProtectedUserChange(User operator, User target) {
        if (Objects.equals(operator.getId(), target.getId())) {
            throw new ServiceException("Cannot modify your own admin account");
        }
        if (hasRole(target.getId(), ROLE_ADMIN)) {
            throw new ServiceException("Cannot modify admin user");
        }
    }

    private boolean hasRole(Integer userId, String roleName) {
        List<Role> roles = userMapper.findUserRolesById(userId);
        for (Role role : roles) {
            if (roleName.equals(role.getName())) {
                return true;
            }
        }
        return false;
    }

    private List<String> splitRoles(String roleNames) {
        if (roleNames == null || roleNames.trim().isEmpty()) {
            return new ArrayList<String>();
        }
        return Arrays.asList(roleNames.split(","));
    }

    private String normalizeVisibility(String visibility) {
        String normalized = trim(visibility);
        if ("VISIBLE".equals(normalized) || "HIDDEN".equals(normalized) || "ALL".equals(normalized)) {
            return normalized;
        }
        return "ALL";
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private List<Long> fillTrend(List<Map<String, Object>> trend, List<String> labels) {
        List<Long> values = new ArrayList<Long>();
        for (String label : labels) {
            values.add(findTrendCount(trend, label));
        }
        return values;
    }

    private Long findTrendCount(List<Map<String, Object>> trend, String label) {
        for (Map<String, Object> item : trend) {
            if (label.equals(item.get("date_str"))) {
                return ((Number) item.get("cnt")).longValue();
            }
        }
        return 0L;
    }
}
