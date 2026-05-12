package com.planetlive.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.planetlive.entity.UserWorkLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserWorkLikeMapper extends BaseMapper<UserWorkLike> {

    @Select("SELECT COUNT(1) FROM pl_user_work_like WHERE work_id = #{workId} AND user_id = #{userId}")
    int countByWorkIdAndUserId(Long workId, Long userId);
}
