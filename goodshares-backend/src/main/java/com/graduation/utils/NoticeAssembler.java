package com.graduation.utils;

import com.graduation.vo.NoticeActorVo;
import com.graduation.vo.NoticeFlatVo;
import com.graduation.vo.NoticeItemVo;
import com.graduation.vo.NoticeTargetVo;
import org.springframework.stereotype.Component;

@Component
public class NoticeAssembler {

    public NoticeItemVo toItem(NoticeFlatVo flatVo) {
        if (flatVo == null) {
            return null;
        }
        return new NoticeItemVo()
                .setId(flatVo.getId())
                .setType(typeKey(flatVo.getType()))
                .setActionText(actionText(flatVo.getType()))
                .setIsRead(flatVo.getReadStatus() != null && flatVo.getReadStatus() == 1)
                .setCreatetime(flatVo.getCreatetime())
                .setActorUser(new NoticeActorVo()
                        .setId(flatVo.getActorUserId())
                        .setNickname(flatVo.getActorNickname()))
                .setQuestion(flatVo.getQuestionId() == null ? null :
                        new NoticeTargetVo().setId(Long.valueOf(flatVo.getQuestionId())).setText(flatVo.getQuestionTitle()))
                .setAnswer(flatVo.getAnswerId() == null ? null :
                        new NoticeTargetVo().setId(flatVo.getAnswerId()).setText(snippet(flatVo.getAnswerContent())))
                .setComment(flatVo.getCommentId() == null ? null :
                        new NoticeTargetVo().setId(flatVo.getCommentId()).setText(snippet(flatVo.getCommentContent())));
    }

    public String typeKey(Integer type) {
        if (type == null) {
            return "UNKNOWN";
        }
        switch (type) {
            case 0:
                return "ASK_QUESTION";
            case 1:
                return "ANSWER_QUESTION";
            case 2:
                return "COMMENT_ANSWER";
            case 3:
                return "COMMENT_QUESTION";
            case 4:
                return "QUESTION_LIKE";
            case 5:
                return "ANSWER_LIKE";
            default:
                return "UNKNOWN";
        }
    }

    public String actionText(Integer type) {
        if (type == null) {
            return "triggered a notification";
        }
        switch (type) {
            case 0:
                return "向您提问";
            case 1:
                return "回答了你的问题";
            case 2:
                return "评论了您的回答";
            case 3:
                return "评论了您的提问";
            case 4:
                return "赞了您的问题";
            case 5:
                return "赞了您的回答";
            default:
                return "triggered a notification";
        }
    }

    public String snippet(String content) {
        if (content == null) {
            return "";
        }
        String plain = content.replaceAll("<[^>]+>", " ").replace("&nbsp;", " ").replaceAll("\\s+", " ").trim();
        if (plain.length() <= 40) {
            return plain;
        }
        return plain.substring(0, 40) + "...";
    }
}
