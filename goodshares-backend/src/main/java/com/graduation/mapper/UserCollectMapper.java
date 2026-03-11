package com.graduation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.graduation.model.UserCollect;
import com.graduation.vo.CollectionItemVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author graduation.com
 * @since 2023-03-02
 */
@Repository
public interface UserCollectMapper extends BaseMapper<UserCollect> {

    @Select("select q.id questionId, q.title, q.status, q.user_id userId, q.user_nick_name userNickName, " +
            "q.createtime questionCreatetime, uc.createtime collectCreatetime " +
            "from user_collect uc " +
            "inner join question q on q.id=uc.question_id " +
            "where uc.user_id=#{userId} and q.delete_status=0 " +
            "order by uc.createtime desc")
    List<CollectionItemVo> selectCollectionItems(@Param("userId") Integer userId);
}
