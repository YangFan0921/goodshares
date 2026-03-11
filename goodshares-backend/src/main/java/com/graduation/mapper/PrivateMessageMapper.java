package com.graduation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.graduation.model.PrivateMessage;
import com.graduation.vo.ContactVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface PrivateMessageMapper extends BaseMapper<PrivateMessage> {

    @Select("SELECT u.id as contactId, u.nickname, u.avatar_url as avatarUrl, u.type as userType, " +
            "m.content as lastMessage, m.createtime as lastTime, " +
            "(SELECT count(1) FROM private_message pm WHERE pm.sender_id = u.id AND pm.receiver_id = #{userId} AND pm.is_read = 0 AND pm.visible_status = 1) as unreadCount "
            +
            "FROM user u " +
            "JOIN private_message m ON (u.id = m.sender_id OR u.id = m.receiver_id) " +
            "WHERE m.id IN (" +
            "    SELECT MAX(id) " +
            "    FROM private_message " +
            "    WHERE visible_status = 1 AND (sender_id = #{userId} OR receiver_id = #{userId}) " +
            "    GROUP BY IF(sender_id = #{userId}, receiver_id, sender_id)" +
            ") AND m.visible_status = 1 AND u.id != #{userId} " +
            "ORDER BY m.createtime DESC")
    List<ContactVo> selectRecentContacts(@Param("userId") Integer userId);

    @Update("UPDATE private_message SET is_read = 1 WHERE sender_id = #{contactId} AND receiver_id = #{userId} AND is_read = 0 AND visible_status = 1")
    int updateMessagesAsRead(@Param("userId") Integer userId, @Param("contactId") Integer contactId);

    @Select("SELECT COUNT(*) FROM private_message WHERE receiver_id = #{userId} AND is_read = 0 AND visible_status = 1")
    int countUnreadMessages(@Param("userId") Integer userId);
}
