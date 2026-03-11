package com.graduation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduation.exception.ServiceException;
import com.graduation.mapper.NoticeMapper;
import com.graduation.mapper.UserMapper;
import com.graduation.model.Notice;
import com.graduation.model.User;
import com.graduation.service.INoticeService;
import com.graduation.utils.NoticeAssembler;
import com.graduation.utils.SchemaSupportService;
import com.graduation.vo.NoticeFlatVo;
import com.graduation.vo.NoticeItemVo;
import com.graduation.vo.NoticeSummaryVo;
import com.graduation.vo.TaskVo;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements INoticeService {

    @Resource
    private UserMapper userMapper;
    @Resource
    private NoticeMapper noticeMapper;
    @Resource
    private SchemaSupportService schemaSupportService;
    @Resource
    private NoticeAssembler noticeAssembler;
    @Resource
    private NoticeRealtimeService noticeRealtimeService;

    @Override
    public Integer noticeCounts(String username) {
        User user = userMapper.findUserByUsername(username);
        return noticeMapper.getUnreadCount(user.getId());
    }

    @Override
    public NoticeSummaryVo getNoticeSummary(String username, Integer limit) {
        User user = userMapper.findUserByUsername(username);
        int safeLimit = limit == null || limit < 1 ? 5 : limit;
        if (!schemaSupportService.hasStructuredNoticeTargetColumns()) {
            schemaSupportService.warnFeatureUnavailable("notice.answer_id/comment_id", "notice summary");
            return emptySummary();
        }
        try {
            Integer unreadCount = noticeMapper.getUnreadCount(user.getId());
            List<NoticeFlatVo> latest = noticeMapper.selectLatestUnreadNoticeItems(user.getId(), safeLimit + 1);
            List<NoticeItemVo> items = latest.stream()
                    .limit(safeLimit)
                    .map(noticeAssembler::toItem)
                    .collect(Collectors.toList());
            return new NoticeSummaryVo()
                    .setUnreadCount(unreadCount == null ? 0 : unreadCount)
                    .setHasMore(unreadCount != null && unreadCount > safeLimit)
                    .setList(items);
        } catch (BadSqlGrammarException e) {
            if (schemaSupportService.isMissingSchemaException(e)) {
                schemaSupportService.warnFeatureUnavailable("notice.answer_id/comment_id", "notice summary");
                return emptySummary();
            }
            throw e;
        }
    }

    @Override
    public PageInfo<NoticeItemVo> getAllNotices(String username, Integer pageNum, Integer pageSize) {
        User user = userMapper.findUserByUsername(username);
        if (!schemaSupportService.hasStructuredNoticeTargetColumns()) {
            schemaSupportService.warnFeatureUnavailable("notice.answer_id/comment_id", "notice list");
            return new PageInfo<>(Collections.<NoticeItemVo>emptyList());
        }
        try {
            PageHelper.startPage(pageNum, pageSize);
            List<NoticeItemVo> items = noticeMapper.getAllNotice(user.getId())
                    .stream()
                    .map(noticeAssembler::toItem)
                    .collect(Collectors.toList());
            return new PageInfo<>(items);
        } catch (BadSqlGrammarException e) {
            if (schemaSupportService.isMissingSchemaException(e)) {
                schemaSupportService.warnFeatureUnavailable("notice.answer_id/comment_id", "notice list");
                return new PageInfo<>(Collections.<NoticeItemVo>emptyList());
            }
            throw e;
        }
    }

    @Override
    public PageInfo<TaskVo> getNoAnswerTasks(String username, Integer pageNum, Integer pageSize) {
        User user = userMapper.findUserByUsername(username);
        PageHelper.startPage(pageNum, pageSize);
        List<TaskVo> taskVos = noticeMapper.getNoAnswerTasks(user.getId());
        fillTaskDate(taskVos);
        return new PageInfo<>(taskVos);
    }

    @Override
    public PageInfo<TaskVo> getUnSolveTasks(String username, Integer pageNum, Integer pageSize) {
        User user = userMapper.findUserByUsername(username);
        PageHelper.startPage(pageNum, pageSize);
        List<TaskVo> taskVos = noticeMapper.getUnSolveTasks(user.getId());
        fillTaskDate(taskVos);
        return new PageInfo<>(taskVos);
    }

    @Override
    public PageInfo<TaskVo> getSolvedTasks(String username, Integer pageNum, Integer pageSize) {
        User user = userMapper.findUserByUsername(username);
        PageHelper.startPage(pageNum, pageSize);
        List<TaskVo> taskVos = noticeMapper.getSolvedTasks(user.getId());
        fillTaskDate(taskVos);
        return new PageInfo<>(taskVos);
    }

    @Override
    public void markAsRead(String username, Integer noticeId) {
        User user = userMapper.findUserByUsername(username);
        try {
            int rows = noticeMapper.updateNoticeReadStatus(user.getId(), noticeId);
            if (rows < 0) {
                throw new ServiceException("Failed to mark notice as read");
            }
            if (rows > 0) {
                noticeRealtimeService.pushNoticeRead(noticeId, user.getId());
            }
        } catch (BadSqlGrammarException e) {
            if (schemaSupportService.isMissingSchemaException(e)) {
                schemaSupportService.warnFeatureUnavailable("notice.answer_id/comment_id", "notice mark read");
                return;
            }
            throw e;
        }
    }

    private void fillTaskDate(List<TaskVo> tasks) {
        for (TaskVo task : tasks) {
            LocalDateTime createtime = task.getCreatetime();
            if (createtime != null) {
                task.setCreatedate(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").format(createtime));
            }
        }
    }

    private NoticeSummaryVo emptySummary() {
        return new NoticeSummaryVo()
                .setUnreadCount(0)
                .setHasMore(false)
                .setList(Collections.<NoticeItemVo>emptyList());
    }
}
