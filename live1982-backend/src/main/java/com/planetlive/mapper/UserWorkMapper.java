package com.planetlive.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.planetlive.entity.UserWork;
import com.planetlive.vo.UserWorkVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserWorkMapper extends BaseMapper<UserWork> {

    @Select("SELECT w.*, u.nickname, u.avatar " +
            "FROM pl_user_work w " +
            "LEFT JOIN pl_user u ON w.user_id = u.id " +
            "ORDER BY w.created_at DESC")
    IPage<UserWorkVO> selectAllWithUser(IPage<UserWorkVO> page);

    @Select("SELECT w.*, u.nickname, u.avatar, " +
            "CASE WHEN l.id IS NOT NULL THEN 1 ELSE 0 END AS liked " +
            "FROM pl_user_work w " +
            "LEFT JOIN pl_user u ON w.user_id = u.id " +
            "LEFT JOIN pl_user_work_like l ON l.work_id = w.id AND l.user_id = #{userId} " +
            "ORDER BY w.created_at DESC")
    IPage<UserWorkVO> selectAllWithUserAndLikeStatus(IPage<UserWorkVO> page, @Param("userId") Long userId);
}
