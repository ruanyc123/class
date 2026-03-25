package com.example.mapper;

import com.example.entity.ActivityType;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ActivityTypeMapper {
    /**
     * 新增活动类型
     * @param activityType 活动类型对象（包含 name）
     * @return 影响行数
     */
    int add(ActivityType activityType);

    /**
     * 修改活动类型
     * @param activityType 活动类型对象（包含 id 和 name）
     * @return 影响行数
     */
    int update(ActivityType activityType);

    /**
     * 根据ID删除活动类型（单个）
     * @param id 活动类型ID
     * @return 影响行数
     */
    int delete(Integer id);

    /**
     * 批量删除活动类型
     * @param ids ID列表
     * @return 影响行数
     */
    int deleteBatch( List<Integer> ids);

    /**
     * 根据名称查询活动类型（精确匹配）
     * @param name 活动类型名称
     * @return 活动类型对象
     */
    ActivityType selectByName(String name);

    /**
     * 根据ID查询活动类型
     * @param id 活动类型ID
     * @return 活动类型对象
     */
    ActivityType selectById(Integer id);

    /**
     * 条件查询活动类型（名称模糊匹配，可选）
     * @param activityType 查询条件（可包含 name）
     * @return 活动类型列表
     */
    List<ActivityType> selectAll(ActivityType activityType);
}
