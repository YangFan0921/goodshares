package com.graduation.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("content_report")
public class ContentReport implements Serializable {

    public static final String TARGET_QUESTION = "QUESTION";
    public static final String TARGET_ANSWER = "ANSWER";
    public static final String TARGET_COMMENT = "COMMENT";
    public static final String TARGET_ARTICLE = "ARTICLE";
    public static final String TARGET_ARTICLE_COMMENT = "ARTICLE_COMMENT";

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("reporter_id")
    private Integer reporterId;

    @TableField("target_type")
    private String targetType;

    @TableField("target_id")
    private Long targetId;

    @TableField("target_owner_id")
    private Integer targetOwnerId;

    @TableField("reason")
    private String reason;

    @TableField("status")
    private String status;

    @TableField("audit_note")
    private String auditNote;

    @TableField("audited_by")
    private Integer auditedBy;

    @TableField("audited_at")
    private LocalDateTime auditedAt;

    @TableField("createtime")
    private LocalDateTime createtime;
}
