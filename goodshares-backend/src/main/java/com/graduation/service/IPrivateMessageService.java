package com.graduation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.pagehelper.PageInfo;
import com.graduation.model.PrivateMessage;
import com.graduation.vo.ContactVo;

import java.util.List;

public interface IPrivateMessageService extends IService<PrivateMessage> {

    List<ContactVo> getRecentContacts(Integer userId);

    PageInfo<PrivateMessage> getHistory(Integer userId, Integer contactId, int pageNum, int pageSize);

    boolean sendMessage(Integer senderId, Integer receiverId, String content);

    int getUnreadCount(Integer userId);
}
