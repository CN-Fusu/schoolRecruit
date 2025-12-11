package com.dao;

import com.entity.JobIntentionEntity;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import java.util.List;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;

import org.apache.ibatis.annotations.Param;
import com.entity.vo.JobIntentionVO;
import com.entity.view.JobIntentionView;


/**
 * 求职意向
 */
@SuppressWarnings("rawtypes")
public interface JobIntentionDao extends BaseMapper<JobIntentionEntity> {
	
	List<JobIntentionVO> selectListVO(@Param("ew") Wrapper<JobIntentionEntity> wrapper);
	
	JobIntentionVO selectVO(@Param("ew") Wrapper<JobIntentionEntity> wrapper);
	
	List<JobIntentionView> selectListView(@Param("ew") Wrapper<JobIntentionEntity> wrapper);

	List<JobIntentionView> selectListView(Pagination page,@Param("ew") Wrapper<JobIntentionEntity> wrapper);
	
	JobIntentionView selectView(@Param("ew") Wrapper<JobIntentionEntity> wrapper);
	
}
