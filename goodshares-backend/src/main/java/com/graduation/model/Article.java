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
@TableName("article")
public class Article implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    @TableField("title")
    private String title;

    @TableField("cover_image")
    private String coverImage;

    @TableField("content")
    private String content;

    @TableField("user_id")
    private Integer userId;

    @TableField(exist = false)
    private String userNickName;

    @TableField(exist = false)
    private String userAvatarUrl;

    @TableField("view_count")
    private Integer viewCount;

    @TableField("like_count")
    private Integer likeCount;

    @TableField("collect_count")
    private Integer collectCount;

    @TableField("status")
    private Integer status;

    @TableField("createtime")
    private LocalDateTime createtime;

    @TableField("updatetime")
    private LocalDateTime updatetime;

    @TableField("visibility_note")
    private String visibilityNote;

    @TableField("visibility_updated_by")
    private Integer visibilityUpdatedBy;

    @TableField("visibility_updated_at")
    private LocalDateTime visibilityUpdatedAt;

    @TableField(exist = false)
    private Boolean likedByCurrentUser;

    @TableField(exist = false)
    private Boolean collectedByCurrentUser;
}
