package com.graduation.model;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 
 * </p>
 *
 * @author graduation.com
 * @since 2023-03-02
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("notice")
public class Notice implements Serializable {

    public static final Integer ASK_QUESTION = 0;
    public static final Integer ANSWER_QUESTION = 1;
    public static final Integer COMMENT_ANSWER = 2;
    public static final Integer COMMENT_QUESTION = 3;
    public static final Integer QUESTION_LIKE = 4;
    public static final Integer ANSWER_LIKE = 5;

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    /**
     * 消息类型，0-》评论问题的回答，1-》回答某人的提问，2-》评论某人的提问
     */
    @TableField("type")
    private Integer type;

    /**
     * 问题id
     */
    @TableField("question_id")
    private Integer questionId;

    @TableField("answer_id")
    private Long answerId;

    @TableField("comment_id")
    private Long commentId;

    /**
     * 创建时间
     */
    @TableField("createtime")
    private LocalDateTime createtime;

    /**
     * 收到消息的用户id
     */
    @TableField("user_id")
    private Integer userId;

    /**
     * 回复者id
     */
    @TableField("reply_user_id")
    private Integer replyUserId;

    /**
     * 消息是否已查看，0-》否，1-》是
     */
    @TableField("read_status")
    private Integer readStatus;

    @TableField("visible_status")
    private Integer visibleStatus;

    @TableField("admin_note")
    private String adminNote;

    @TableField("admin_updated_by")
    private Integer adminUpdatedBy;

    @TableField("admin_updated_at")
    private LocalDateTime adminUpdatedAt;


}
