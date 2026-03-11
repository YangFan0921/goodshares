package com.graduation.controller;

import com.graduation.exception.ServiceException;
import com.graduation.model.Answer;
import com.graduation.service.IAnswerService;
import com.graduation.vo.AnswerVo;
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
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@RestController
@Slf4j
@RequestMapping("/api/answers")
public class AnswerController {

    @Resource
    private IAnswerService answerService;

    @PostMapping("")
    public Answer addAnswer(@Validated AnswerVo answerVo,
                            @AuthenticationPrincipal UserDetails user,
                            BindingResult result) {
        if (result.hasErrors()) {
            throw new ServiceException(result.getFieldError().getDefaultMessage());
        }
        return answerService.saveAnswer(answerVo, user.getUsername());
    }

    @GetMapping("/question/{id}")
    public List<Answer> getQuestionAnswer(@PathVariable Long id, @AuthenticationPrincipal UserDetails user) {
        if (id == null) {
            throw new ServiceException("问题 id 不能为空");
        }
        return answerService.getAnswersByQuestionId(id, user.getUsername());
    }

    @GetMapping("/{answerId}/solved")
    public String solved(@PathVariable Long answerId, @AuthenticationPrincipal UserDetails user) {
        Integer isAccept = answerService.accept(answerId, user.getUsername());
        if (isAccept == 2) {
            return "你不是此问题的用户";
        } else if (isAccept == 1) {
            return "采纳成功";
        }
        return "采纳失败，请检查回答存在并且没有被采纳过";
    }

    @PostMapping("/{answerId}/like")
    public Integer likeAnswer(@PathVariable Long answerId, @AuthenticationPrincipal UserDetails user) {
        return answerService.likeAnswer(user.getUsername(), answerId);
    }

    @DeleteMapping("/{answerId}/like")
    public Integer unlikeAnswer(@PathVariable Long answerId, @AuthenticationPrincipal UserDetails user) {
        return answerService.unlikeAnswer(user.getUsername(), answerId);
    }
}
