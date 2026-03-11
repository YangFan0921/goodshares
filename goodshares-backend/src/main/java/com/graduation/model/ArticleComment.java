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
@TableName("article_comment")
public class ArticleComment implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("article_id")
    private Integer articleId;

    @TableField("user_id")
    private Integer userId;

    @TableField("user_nick_name")
    private String userNickName;

    @TableField(exist = false)
    private String userAvatarUrl;

    @TableField("content")
    private String content;

    @TableField("like_count")
    private Integer likeCount;

    @TableField("createtime")
    private LocalDateTime createtime;

    @TableField("visible_status")
    private Integer visibleStatus;

    @TableField("visibility_note")
    private String visibilityNote;

    @TableField("visibility_updated_by")
    private Integer visibilityUpdatedBy;

    @TableField("visibility_updated_at")
    private LocalDateTime visibilityUpdatedAt;

}
