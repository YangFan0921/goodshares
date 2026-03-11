package com.graduation.controller;

import com.github.pagehelper.PageInfo;
import com.graduation.exception.ServiceException;
import com.graduation.model.Question;
import com.graduation.service.IQuestionService;
import com.graduation.vo.HotQuestionVo;
import com.graduation.vo.QuestionVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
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
import java.util.Optional;

@RestController
@Slf4j
@RequestMapping("/api/questions")
public class QuestionController {

    @Resource
    private IQuestionService questionService;

    @GetMapping("")
    public PageInfo<Question> getClassroomQuestions(@AuthenticationPrincipal UserDetails user,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum) {
        return questionService.getClassroomQuestions(user.getUsername(), pageNum, 8);
    }

    @GetMapping("/dashboard")
    public com.graduation.vo.DashboardDataVo getDashboardData() {
        return questionService.getDashboardData();
    }

    @GetMapping("/recommended")
    public PageInfo<Question> getRecommendedQuestions(
            @RequestParam(required = false, defaultValue = "1") Integer pageNum) {
        return questionService.getRecommendedQuestions(pageNum, 8);
    }

    @GetMapping("/filter")
    public PageInfo<Question> getFilteredQuestions(
            @RequestParam(required = false) String statuses,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String tags,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum) {
        return questionService.getFilteredQuestions(statuses, keyword, tags, pageNum, 8);
    }

    @GetMapping("/following")
    public PageInfo<Question> getFollowingQuestions(
            @AuthenticationPrincipal UserDetails user,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum) {
        return questionService.getFollowingQuestions(user.getUsername(), pageNum, 8);
    }

    @GetMapping("/my")
    public PageInfo<Question> myQuestions(@AuthenticationPrincipal UserDetails user,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum) {
        return questionService.getMyQuestions(user.getUsername(), pageNum, 8);
    }

    @PostMapping("")
    public String createQuestion(@Validated QuestionVo questionVo,
            BindingResult result,
            @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            return result.getFieldError().getDefaultMessage();
        }
        try {
            questionService.saveQuestion(questionVo, user.getUsername());
            return "问题发布成功";
        } catch (ServiceException e) {
            log.error("问题发布失败", e);
            return e.getMessage();
        }
    }

    @PostMapping("/{id}/update")
    public String updateQuestion(@PathVariable Integer id,
            @Validated QuestionVo questionVo,
            BindingResult result,
            @AuthenticationPrincipal UserDetails user) {
        if (result.hasErrors()) {
            String msg = getQuestionValidationMessage(result);
            if (msg != null) {
                return msg;
            }
        }
        try {
            questionService.updateQuestion(user.getUsername(), id, questionVo);
            return "修改成功";
        } catch (ServiceException e) {
            log.error("问题修改失败", e);
            return e.getMessage();
        }
    }

    @GetMapping("/teacher")
    public PageInfo<Question> teacher(@AuthenticationPrincipal UserDetails user,
            @RequestParam(required = false, defaultValue = "1") Integer pageNum) {
        return questionService.getTeacherQuestions(user.getUsername(), pageNum, 8);
    }

    @GetMapping("/{id}")
    public Question question(@AuthenticationPrincipal UserDetails user, @PathVariable Integer id) {
        if (id == null) {
            throw new ServiceException("问题 ID 不能为空");
        }
        return questionService.getQuestionById(user.getUsername(), id);
    }

    @PostMapping("/{id}/like")
    public Integer likeQuestion(@AuthenticationPrincipal UserDetails user, @PathVariable Integer id) {
        return questionService.likeQuestion(user.getUsername(), id);
    }

    @DeleteMapping("/{id}/like")
    public Integer unlikeQuestion(@AuthenticationPrincipal UserDetails user, @PathVariable Integer id) {
        return questionService.unlikeQuestion(user.getUsername(), id);
    }

    @GetMapping("/hotQuestions")
    public List<HotQuestionVo> getTop10(@AuthenticationPrincipal UserDetails user) {
        return questionService.getHotQuestion(user.getUsername());
    }

    @GetMapping("/delete/{id}")
    public Integer delete(@AuthenticationPrincipal UserDetails user, @PathVariable Integer id) {
        return questionService.deleteQuestionById(user.getUsername(), id);
    }

    private String getQuestionValidationMessage(BindingResult result) {
        Optional<FieldError> blockingError = result.getFieldErrors().stream()
                .findFirst();
        return blockingError.map(FieldError::getDefaultMessage).orElse(null);
    }
}
