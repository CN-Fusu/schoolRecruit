package com.dao;

import com.entity.InterviewScheduleEntity;
import com.baomidou.mybatisplus.mapper.BaseMapper;
import java.util.List;
import java.util.Map;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.plugins.pagination.Pagination;

import org.apache.ibatis.annotations.Param;
import com.entity.vo.InterviewScheduleVO;
import com.entity.view.InterviewScheduleView;


/**
 * 面试安排
 */
@SuppressWarnings("rawtypes")
public interface InterviewScheduleDao extends BaseMapper<InterviewScheduleEntity> {
	
	List<InterviewScheduleVO> selectListVO(@Param("ew") Wrapper<InterviewScheduleEntity> wrapper);
	
	InterviewScheduleVO selectVO(@Param("ew") Wrapper<InterviewScheduleEntity> wrapper);
	
	List<InterviewScheduleView> selectListView(@Param("ew") Wrapper<InterviewScheduleEntity> wrapper);

	InterviewScheduleView selectView(@Param("ew") Wrapper<InterviewScheduleEntity> wrapper);

	List<InterviewScheduleView> selectListView(Pagination page,@Param("ew") Wrapper<InterviewScheduleEntity> wrapper);
	
}



