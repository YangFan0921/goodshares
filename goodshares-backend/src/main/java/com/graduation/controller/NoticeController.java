package com.graduation.controller;

import com.github.pagehelper.PageInfo;
import com.graduation.service.INoticeService;
import com.graduation.vo.NoticeItemVo;
import com.graduation.vo.NoticeSummaryVo;
import com.graduation.vo.TaskVo;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

@RestController
@RequestMapping("/api/notice")
public class NoticeController {

    @Resource
    private INoticeService noticeService;

    @GetMapping("/counts")
    public Integer counts(@AuthenticationPrincipal UserDetails user) {
        return noticeService.noticeCounts(user.getUsername());
    }

    @GetMapping("/summary")
    public NoticeSummaryVo summary(@AuthenticationPrincipal UserDetails user,
                                   @RequestParam(required = false, defaultValue = "5") Integer limit) {
        return noticeService.getNoticeSummary(user.getUsername(), limit);
    }

    @GetMapping("")
    public PageInfo<NoticeItemVo> allNotice(@AuthenticationPrincipal UserDetails user,
                                            @RequestParam(required = false, defaultValue = "1") Integer pageNum,
                                            @RequestParam(required = false, defaultValue = "10") Integer pageSize) {
        return noticeService.getAllNotices(user.getUsername(), pageNum, pageSize);
    }

    @PostMapping("/{noticeId}/read")
    public String markAsRead(@AuthenticationPrincipal UserDetails user, @PathVariable Integer noticeId) {
        noticeService.markAsRead(user.getUsername(), noticeId);
        return "ok";
    }

    @GetMapping("/task/noAnswer")
    public PageInfo<TaskVo> task(@AuthenticationPrincipal UserDetails user,
                                 @RequestParam(required = false, defaultValue = "1") Integer pageNum) {
        return noticeService.getNoAnswerTasks(user.getUsername(), pageNum, 8);
    }

    @GetMapping("/task/unSolve")
    public PageInfo<TaskVo> getUnSolveTasks(@AuthenticationPrincipal UserDetails user,
                                            @RequestParam(required = false, defaultValue = "1") Integer pageNum) {
        return noticeService.getUnSolveTasks(user.getUsername(), pageNum, 8);
    }

    @GetMapping("/task/solved")
    public PageInfo<TaskVo> getSolvedTasks(@AuthenticationPrincipal UserDetails user,
                                           @RequestParam(required = false, defaultValue = "1") Integer pageNum) {
        return noticeService.getSolvedTasks(user.getUsername(), pageNum, 8);
    }
}
