package com.graduation.vo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

@Data
@Accessors(chain = true)
public class AdminPrivateMessageItemVo implements Serializable {

    private Integer id;
    private Integer senderId;
    private String senderNickname;
    private Integer receiverId;
    private String receiverNickname;
    private String content;
    private Integer isRead;
    private Integer visibleStatus;
    private Date createtime;
}
