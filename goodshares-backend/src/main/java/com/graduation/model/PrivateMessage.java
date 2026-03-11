package com.graduation.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("private_message")
public class PrivateMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    // 发送者ID
    private Integer senderId;

    // 接收者ID
    private Integer receiverId;

    // 私信内容
    private String content;

    // 是否已读 (0:未读 1:已读)
    private Integer isRead;

    // 发送时间
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createtime;

    @TableField("visible_status")
    private Integer visibleStatus;

    @TableField("admin_note")
    private String adminNote;

    @TableField("admin_updated_by")
    private Integer adminUpdatedBy;

    @TableField("admin_updated_at")
    private Date adminUpdatedAt;
}
