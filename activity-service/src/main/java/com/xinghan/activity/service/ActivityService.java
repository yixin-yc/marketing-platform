package com.xinghan.activity.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinghan.activity.entity.Activity;
import com.xinghan.common.result.Result;

public interface ActivityService {

    Result<Void> createActivity(Activity activity);

    Result<Void> updateActivity(Activity activity);

    Result<Activity> getActivity(Long id);

    Result<Page<Activity>> listActivities(Page<Activity> page, Activity activity);

    Result<Void> updateStatus(Long id, Integer status);

    boolean deductStock(Long activityId, Integer count);

    boolean restoreStock(Long activityId, Integer count);
}