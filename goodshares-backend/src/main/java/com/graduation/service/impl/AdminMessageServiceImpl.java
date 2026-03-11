package com.graduation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduation.exception.ServiceException;
import com.graduation.mapper.AdminMessageMapper;
import com.graduation.mapper.NoticeMapper;
import com.graduation.mapper.PrivateMessageMapper;
import com.graduation.mapper.UserMapper;
import com.graduation.model.Notice;
import com.graduation.model.PrivateMessage;
import com.graduation.model.User;
import com.graduation.service.IAdminMessageService;
import com.graduation.utils.NoticeAssembler;
import com.graduation.vo.AdminBatchReadVo;
import com.graduation.vo.AdminBatchVisibilityVo;
import com.graduation.vo.AdminConversationClearVo;
import com.graduation.vo.AdminNoticeItemVo;
import com.graduation.vo.AdminPrivateMessageItemVo;
import com.graduation.vo.AdminVisibilityUpdateVo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Service
public class AdminMessageServiceImpl implements IAdminMessageService {

    @Resource
    private AdminMessageMapper adminMessageMapper;
    @Resource
    private PrivateMessageMapper privateMessageMapper;
    @Resource
    private NoticeMapper noticeMapper;
    @Resource
    private UserMapper userMapper;
    @Resource
    private NoticeAssembler noticeAssembler;

    @Override
    public PageInfo<AdminPrivateMessageItemVo> listPrivateMessages(String keyword, String senderKeyword,
            String receiverKeyword, String readStatus, String visibility, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<AdminPrivateMessageItemVo> items = adminMessageMapper.selectAdminPrivateMessages(
                trim(keyword), trim(senderKeyword), trim(receiverKeyword), normalizeReadStatus(readStatus),
                normalizeVisibility(visibility));
        return new PageInfo<AdminPrivateMessageItemVo>(items);
    }

    @Override
    public PageInfo<AdminNoticeItemVo> listNotices(String keyword, String actorKeyword, String receiverKeyword,
            Integer type, String readStatus, String visibility, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<AdminNoticeItemVo> items = adminMessageMapper.selectAdminNotices(
                trim(keyword), trim(actorKeyword), trim(receiverKeyword), type,
                normalizeReadStatus(readStatus), normalizeVisibility(visibility));
        for (AdminNoticeItemVo item : items) {
            item.setTypeLabel(noticeAssembler.typeKey(item.getType()));
            item.setAnswerContent(noticeAssembler.snippet(item.getAnswerContent()));
            item.setCommentContent(noticeAssembler.snippet(item.getCommentContent()));
        }
        return new PageInfo<AdminNoticeItemVo>(items);
    }

    @Transactional
    @Override
    public void updatePrivateMessageVisibility(Integer id, AdminVisibilityUpdateVo vo, String operatorUsername) {
        User operator = requireUser(operatorUsername);
        PrivateMessage message = privateMessageMapper.selectById(id);
        if (message == null) {
            throw new ServiceException("Private message not found");
        }
        applyPrivateMessageVisibility(message, vo.getVisible(), vo.getNote(), operator.getId());
        if (privateMessageMapper.updateById(message) != 1) {
            throw new ServiceException("Failed to update private message visibility");
        }
    }

    @Transactional
    @Override
    public void batchUpdatePrivateMessageVisibility(AdminBatchVisibilityVo vo, String operatorUsername) {
        User operator = requireUser(operatorUsername);
        QueryWrapper<PrivateMessage> wrapper = new QueryWrapper<PrivateMessage>().in("id", vo.getIds());
        PrivateMessage update = new PrivateMessage()
                .setVisibleStatus(Boolean.TRUE.equals(vo.getVisible()) ? 1 : 0)
                .setAdminNote(trim(vo.getNote()))
                .setAdminUpdatedBy(operator.getId())
                .setAdminUpdatedAt(new Date());
        privateMessageMapper.update(update, wrapper);
    }

    @Transactional
    @Override
    public void clearConversation(AdminConversationClearVo vo, String operatorUsername) {
        User operator = requireUser(operatorUsername);
        if (vo.getUserAId().equals(vo.getUserBId())) {
            throw new ServiceException("Conversation participants must be different");
        }
        requireUser(vo.getUserAId());
        requireUser(vo.getUserBId());
        QueryWrapper<PrivateMessage> wrapper = new QueryWrapper<PrivateMessage>()
                .eq("visible_status", 1)
                .and(inner -> inner.eq("sender_id", vo.getUserAId()).eq("receiver_id", vo.getUserBId())
                        .or()
                        .eq("sender_id", vo.getUserBId()).eq("receiver_id", vo.getUserAId()));
        PrivateMessage update = new PrivateMessage()
                .setVisibleStatus(0)
                .setAdminNote(trim(vo.getNote()))
                .setAdminUpdatedBy(operator.getId())
                .setAdminUpdatedAt(new Date());
        privateMessageMapper.update(update, wrapper);
    }

    @Transactional
    @Override
    public void updateNoticeVisibility(Integer id, AdminVisibilityUpdateVo vo, String operatorUsername) {
        User operator = requireUser(operatorUsername);
        Notice notice = noticeMapper.selectById(id);
        if (notice == null) {
            throw new ServiceException("Notice not found");
        }
        applyNoticeVisibility(notice, vo.getVisible(), vo.getNote(), operator.getId());
        if (noticeMapper.updateById(notice) != 1) {
            throw new ServiceException("Failed to update notice visibility");
        }
    }

    @Transactional
    @Override
    public void batchUpdateNoticeVisibility(AdminBatchVisibilityVo vo, String operatorUsername) {
        User operator = requireUser(operatorUsername);
        QueryWrapper<Notice> wrapper = new QueryWrapper<Notice>().in("id", vo.getIds());
        Notice update = new Notice()
                .setVisibleStatus(Boolean.TRUE.equals(vo.getVisible()) ? 1 : 0)
                .setAdminNote(trim(vo.getNote()))
                .setAdminUpdatedBy(operator.getId())
                .setAdminUpdatedAt(LocalDateTime.now());
        noticeMapper.update(update, wrapper);
    }

    @Transactional
    @Override
    public void batchMarkNoticesRead(AdminBatchReadVo vo, String operatorUsername) {
        User operator = requireUser(operatorUsername);
        QueryWrapper<Notice> wrapper = new QueryWrapper<Notice>()
                .eq("visible_status", 1)
                .in("id", vo.getIds());
        Notice update = new Notice()
                .setReadStatus(1)
                .setAdminUpdatedBy(operator.getId())
                .setAdminUpdatedAt(LocalDateTime.now());
        noticeMapper.update(update, wrapper);
    }

    @Transactional
    @Override
    public void clearUserNotices(Integer userId, String note, String operatorUsername) {
        User operator = requireUser(operatorUsername);
        requireUser(userId);
        QueryWrapper<Notice> wrapper = new QueryWrapper<Notice>()
                .eq("reply_user_id", userId)
                .eq("visible_status", 1);
        Notice update = new Notice()
                .setVisibleStatus(0)
                .setAdminNote(trim(note))
                .setAdminUpdatedBy(operator.getId())
                .setAdminUpdatedAt(LocalDateTime.now());
        noticeMapper.update(update, wrapper);
    }

    private void applyPrivateMessageVisibility(PrivateMessage message, Boolean visible, String note, Integer operatorId) {
        message.setVisibleStatus(Boolean.TRUE.equals(visible) ? 1 : 0);
        message.setAdminNote(trim(note));
        message.setAdminUpdatedBy(operatorId);
        message.setAdminUpdatedAt(new Date());
    }

    private void applyNoticeVisibility(Notice notice, Boolean visible, String note, Integer operatorId) {
        notice.setVisibleStatus(Boolean.TRUE.equals(visible) ? 1 : 0);
        notice.setAdminNote(trim(note));
        notice.setAdminUpdatedBy(operatorId);
        notice.setAdminUpdatedAt(LocalDateTime.now());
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

    private String normalizeVisibility(String visibility) {
        String normalized = trim(visibility);
        if ("VISIBLE".equals(normalized) || "ARCHIVED".equals(normalized) || "ALL".equals(normalized)) {
            return normalized;
        }
        return "ALL";
    }

    private String normalizeReadStatus(String readStatus) {
        String normalized = trim(readStatus);
        if ("READ".equals(normalized) || "UNREAD".equals(normalized) || "ALL".equals(normalized)) {
            return normalized;
        }
        return "ALL";
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
