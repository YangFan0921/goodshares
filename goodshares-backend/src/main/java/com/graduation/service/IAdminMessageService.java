package com.graduation.service;

import com.github.pagehelper.PageInfo;
import com.graduation.vo.AdminBatchReadVo;
import com.graduation.vo.AdminBatchVisibilityVo;
import com.graduation.vo.AdminConversationClearVo;
import com.graduation.vo.AdminNoticeItemVo;
import com.graduation.vo.AdminPrivateMessageItemVo;
import com.graduation.vo.AdminVisibilityUpdateVo;

public interface IAdminMessageService {

    PageInfo<AdminPrivateMessageItemVo> listPrivateMessages(String keyword, String senderKeyword, String receiverKeyword,
            String readStatus, String visibility, Integer pageNum, Integer pageSize);

    PageInfo<AdminNoticeItemVo> listNotices(String keyword, String actorKeyword, String receiverKeyword, Integer type,
            String readStatus, String visibility, Integer pageNum, Integer pageSize);

    void updatePrivateMessageVisibility(Integer id, AdminVisibilityUpdateVo vo, String operatorUsername);

    void batchUpdatePrivateMessageVisibility(AdminBatchVisibilityVo vo, String operatorUsername);

    void clearConversation(AdminConversationClearVo vo, String operatorUsername);

    void updateNoticeVisibility(Integer id, AdminVisibilityUpdateVo vo, String operatorUsername);

    void batchUpdateNoticeVisibility(AdminBatchVisibilityVo vo, String operatorUsername);

    void batchMarkNoticesRead(AdminBatchReadVo vo, String operatorUsername);

    void clearUserNotices(Integer userId, String note, String operatorUsername);
}
