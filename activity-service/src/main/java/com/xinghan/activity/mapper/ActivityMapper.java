package com.xinghan.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.xinghan.activity.entity.Activity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ActivityMapper extends BaseMapper<Activity> {

    @Update("UPDATE activity SET remaining_stock = remaining_stock - #{count} WHERE id = #{id} AND remaining_stock >= #{count}")
    int deductStock(@Param("id") Long id, @Param("count") Integer count);

    @Update("UPDATE activity SET remaining_stock = remaining_stock + #{count} WHERE id = #{id}")
    int restoreStock(@Param("id") Long id, @Param("count") Integer count);
}