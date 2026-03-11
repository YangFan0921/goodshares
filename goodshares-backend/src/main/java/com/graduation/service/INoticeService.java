package com.graduation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;
import com.graduation.model.Notice;
import com.graduation.vo.NoticeItemVo;
import com.graduation.vo.NoticeSummaryVo;
import com.graduation.vo.TaskVo;

public interface INoticeService extends IService<Notice> {

    Integer noticeCounts(String username);

    NoticeSummaryVo getNoticeSummary(String username, Integer limit);

    PageInfo<NoticeItemVo> getAllNotices(String username, Integer pageNum, Integer pageSize);

    PageInfo<TaskVo> getNoAnswerTasks(String username, Integer pageNum, Integer pageSize);

    PageInfo<TaskVo> getUnSolveTasks(String username, Integer pageNum, Integer pageSize);

    PageInfo<TaskVo> getSolvedTasks(String username, Integer pageNum, Integer pageSize);

    void markAsRead(String username, Integer noticeId);
}
