package com.graduation.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.graduation.config.WebSocketSessionRegistry;
import com.graduation.mapper.NoticeMapper;
import com.graduation.utils.NoticeAssembler;
import com.graduation.vo.NoticeFlatVo;
import com.graduation.vo.NoticeItemVo;
import com.graduation.vo.NoticeRealtimePayloadVo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NoticeRealtimeService {

    public static final String EVENT_NOTICE_SNAPSHOT = "NOTICE_SNAPSHOT";
    public static final String EVENT_NOTICE_CREATED = "NOTICE_CREATED";
    public static final String EVENT_NOTICE_READ = "NOTICE_READ";

    @Resource
    private NoticeMapper noticeMapper;
    @Resource
    private NoticeAssembler noticeAssembler;
    @Resource
    private ObjectMapper objectMapper;
    @Resource
    private WebSocketSessionRegistry webSocketSessionRegistry;

    public void pushSnapshot(Integer userId) {
        if (userId == null) {
            return;
        }
        Integer unreadCount = safeUnreadCount(userId);
        List<NoticeItemVo> items = safeLatestUnread(userId, 5);
        send(userId, new NoticeRealtimePayloadVo()
                .setEventType(EVENT_NOTICE_SNAPSHOT)
                .setUnreadCount(unreadCount)
                .setHasMore(unreadCount > items.size())
                .setList(items));
    }

    public void pushNoticeCreated(Integer noticeId, Integer replyUserId) {
        if (noticeId == null || replyUserId == null) {
            return;
        }
        NoticeFlatVo flatVo;
        try {
            flatVo = noticeMapper.selectNoticeItemById(replyUserId, noticeId);
        } catch (Exception e) {
            return;
        }
        if (flatVo == null) {
            return;
        }
        send(replyUserId, new NoticeRealtimePayloadVo()
                .setEventType(EVENT_NOTICE_CREATED)
                .setUnreadCount(safeUnreadCount(replyUserId))
                .setNoticeId(noticeId)
                .setNotice(noticeAssembler.toItem(flatVo)));
    }

    public void pushNoticeRead(Integer noticeId, Integer replyUserId) {
        if (replyUserId == null) {
            return;
        }
        send(replyUserId, new NoticeRealtimePayloadVo()
                .setEventType(EVENT_NOTICE_READ)
                .setUnreadCount(safeUnreadCount(replyUserId))
                .setNoticeId(noticeId));
    }

    private Integer safeUnreadCount(Integer userId) {
        try {
            Integer unreadCount = noticeMapper.getUnreadCount(userId);
            return unreadCount == null ? 0 : unreadCount;
        } catch (Exception e) {
            return 0;
        }
    }

    private List<NoticeItemVo> safeLatestUnread(Integer userId, Integer limit) {
        try {
            List<NoticeFlatVo> latest = noticeMapper.selectLatestUnreadNoticeItems(userId, limit);
            if (latest == null || latest.isEmpty()) {
                return Collections.emptyList();
            }
            return latest.stream().map(noticeAssembler::toItem).collect(Collectors.toList());
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private void send(Integer userId, NoticeRealtimePayloadVo payload) {
        try {
            webSocketSessionRegistry.sendToUser(userId, objectMapper.writeValueAsString(payload));
        } catch (Exception ignored) {
        }
    }
}
