package com.graduation.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

@Data
@Accessors(chain = true)
public class ContactVo {
    private Integer contactId;
    private String nickname;
    private String avatarUrl;
    private Integer userType; // 0-student, 1-teacher
    private String lastMessage;
    private Integer unreadCount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date lastTime;
}
