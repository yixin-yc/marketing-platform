package com.xinghan.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinghan.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Update("UPDATE `user` SET total_points = total_points + #{points} WHERE id = #{id}")
    int addPoints(@Param("id") Long id, @Param("points") Integer points);

    @Update("UPDATE `user` SET total_points = total_points - #{points} WHERE id = #{id} AND total_points >= #{points}")
    int deductPoints(@Param("id") Long id, @Param("points") Integer points);
}