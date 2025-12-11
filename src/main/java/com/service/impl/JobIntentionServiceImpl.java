package com.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.utils.PageUtils;
import com.utils.Query;

import com.dao.JobIntentionDao;
import com.entity.JobIntentionEntity;
import com.service.JobIntentionService;

/**
 * 求职意向
 */
@Service("jobIntentionService")
@SuppressWarnings({"unchecked", "rawtypes"})
public class JobIntentionServiceImpl extends ServiceImpl<JobIntentionDao, JobIntentionEntity> implements JobIntentionService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<JobIntentionEntity> page = this.selectPage(
                new Query<JobIntentionEntity>(params).getPage(),
                new EntityWrapper<JobIntentionEntity>()
        );

        return new PageUtils(page);
    }

}
