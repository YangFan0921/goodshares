package com.graduation.mapper;

import com.graduation.vo.AdminNoticeItemVo;
import com.graduation.vo.AdminPrivateMessageItemVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface AdminMessageMapper {

    @Select({
            "<script>",
            "SELECT pm.id, pm.sender_id AS senderId, su.nickname AS senderNickname,",
            "pm.receiver_id AS receiverId, ru.nickname AS receiverNickname,",
            "pm.content, pm.is_read AS isRead, pm.visible_status AS visibleStatus, pm.createtime",
            "FROM private_message pm",
            "LEFT JOIN user su ON su.id = pm.sender_id",
            "LEFT JOIN user ru ON ru.id = pm.receiver_id",
            "WHERE 1=1",
            "<if test='keyword != null and keyword != \"\"'>",
            "AND pm.content LIKE CONCAT('%', #{keyword}, '%')",
            "</if>",
            "<if test='senderKeyword != null and senderKeyword != \"\"'>",
            "AND su.nickname LIKE CONCAT('%', #{senderKeyword}, '%')",
            "</if>",
            "<if test='receiverKeyword != null and receiverKeyword != \"\"'>",
            "AND ru.nickname LIKE CONCAT('%', #{receiverKeyword}, '%')",
            "</if>",
            "<if test='readStatus == \"READ\"'>",
            "AND pm.is_read = 1",
            "</if>",
            "<if test='readStatus == \"UNREAD\"'>",
            "AND pm.is_read = 0",
            "</if>",
            "<if test='visibility == \"VISIBLE\"'>",
            "AND pm.visible_status = 1",
            "</if>",
            "<if test='visibility == \"ARCHIVED\"'>",
            "AND pm.visible_status = 0",
            "</if>",
            "ORDER BY pm.createtime DESC",
            "</script>"
    })
    List<AdminPrivateMessageItemVo> selectAdminPrivateMessages(@Param("keyword") String keyword,
            @Param("senderKeyword") String senderKeyword,
            @Param("receiverKeyword") String receiverKeyword,
            @Param("readStatus") String readStatus,
            @Param("visibility") String visibility);

    @Select({
            "<script>",
            "SELECT n.id, n.type, u.id AS actorUserId, u.nickname AS actorNickname,",
            "ru.id AS replyUserId, ru.nickname AS replyNickname,",
            "q.id AS questionId, q.title AS questionTitle,",
            "n.answer_id AS answerId, a.content AS answerContent,",
            "n.comment_id AS commentId, c.content AS commentContent,",
            "n.read_status AS readStatus, n.visible_status AS visibleStatus, n.createtime",
            "FROM notice n",
            "LEFT JOIN user u ON u.id = n.user_id",
            "LEFT JOIN user ru ON ru.id = n.reply_user_id",
            "LEFT JOIN question q ON q.id = n.question_id",
            "LEFT JOIN answer a ON a.id = n.answer_id",
            "LEFT JOIN comment c ON c.id = n.comment_id",
            "WHERE 1=1",
            "<if test='keyword != null and keyword != \"\"'>",
            "AND (q.title LIKE CONCAT('%', #{keyword}, '%')",
            "OR a.content LIKE CONCAT('%', #{keyword}, '%')",
            "OR c.content LIKE CONCAT('%', #{keyword}, '%'))",
            "</if>",
            "<if test='actorKeyword != null and actorKeyword != \"\"'>",
            "AND u.nickname LIKE CONCAT('%', #{actorKeyword}, '%')",
            "</if>",
            "<if test='receiverKeyword != null and receiverKeyword != \"\"'>",
            "AND ru.nickname LIKE CONCAT('%', #{receiverKeyword}, '%')",
            "</if>",
            "<if test='type != null'>",
            "AND n.type = #{type}",
            "</if>",
            "<if test='readStatus == \"READ\"'>",
            "AND n.read_status = 1",
            "</if>",
            "<if test='readStatus == \"UNREAD\"'>",
            "AND n.read_status = 0",
            "</if>",
            "<if test='visibility == \"VISIBLE\"'>",
            "AND n.visible_status = 1",
            "</if>",
            "<if test='visibility == \"ARCHIVED\"'>",
            "AND n.visible_status = 0",
            "</if>",
            "ORDER BY n.createtime DESC",
            "</script>"
    })
    List<AdminNoticeItemVo> selectAdminNotices(@Param("keyword") String keyword,
            @Param("actorKeyword") String actorKeyword,
            @Param("receiverKeyword") String receiverKeyword,
            @Param("type") Integer type,
            @Param("readStatus") String readStatus,
            @Param("visibility") String visibility);
}
