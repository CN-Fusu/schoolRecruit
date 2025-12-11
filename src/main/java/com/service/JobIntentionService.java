package com.service;

import com.baomidou.mybatisplus.service.IService;
import com.utils.PageUtils;
import com.entity.JobIntentionEntity;

import java.util.Map;

/**
 * 求职意向
 */
public interface JobIntentionService extends IService<JobIntentionEntity> {

    PageUtils queryPage(Map<String, Object> params);
}
