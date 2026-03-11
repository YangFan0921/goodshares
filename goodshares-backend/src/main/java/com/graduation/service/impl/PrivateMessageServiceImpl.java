package com.graduation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduation.exception.ServiceException;
import com.graduation.mapper.PrivateMessageMapper;
import com.graduation.mapper.UserMapper;
import com.graduation.model.PrivateMessage;
import com.graduation.model.User;
import com.graduation.service.IPrivateMessageService;
import com.graduation.vo.ContactVo;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Service
public class PrivateMessageServiceImpl extends ServiceImpl<PrivateMessageMapper, PrivateMessage>
        implements IPrivateMessageService {

    @Resource
    private PrivateMessageMapper privateMessageMapper;
    @Resource
    private UserMapper userMapper;

    @Override
    public List<ContactVo> getRecentContacts(Integer userId) {
        return privateMessageMapper.selectRecentContacts(userId);
    }

    @Override
    public PageInfo<PrivateMessage> getHistory(Integer userId, Integer contactId, int pageNum, int pageSize) {
        // 将收到的未读消息置为已读
        privateMessageMapper.updateMessagesAsRead(userId, contactId);

        PageHelper.startPage(pageNum, pageSize);
        QueryWrapper<PrivateMessage> query = new QueryWrapper<>();
        query.eq("visible_status", 1);
        query.and(wrapper -> wrapper.eq("sender_id", userId).eq("receiver_id", contactId))
                .or(wrapper -> wrapper.eq("sender_id", contactId).eq("receiver_id", userId));
        query.orderByDesc("createtime");

        List<PrivateMessage> messages = privateMessageMapper.selectList(query);
        return new PageInfo<>(messages);
    }

    @Override
    public boolean sendMessage(Integer senderId, Integer receiverId, String content) {
        if (senderId.equals(receiverId)) {
            throw new ServiceException("不能给自己发送私信");
        }
        User receiver = userMapper.selectById(receiverId);
        if (receiver == null) {
            throw new ServiceException("目标用户不存在");
        }
        PrivateMessage message = new PrivateMessage();
        message.setSenderId(senderId);
        message.setReceiverId(receiverId);
        message.setContent(content);
        message.setIsRead(0);
        message.setVisibleStatus(1);
        message.setCreatetime(new Date());
        return save(message);
    }

    @Override
    public int getUnreadCount(Integer userId) {
        return privateMessageMapper.countUnreadMessages(userId);
    }
}
