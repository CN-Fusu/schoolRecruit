package com.service;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.utils.PageUtils;
import com.entity.InterviewScheduleEntity;
import java.util.List;
import java.util.Map;
import com.entity.vo.InterviewScheduleVO;
import org.apache.ibatis.annotations.Param;
import com.entity.view.InterviewScheduleView;


/**
 * 面试安排
 */
public interface InterviewScheduleService extends IService<InterviewScheduleEntity> {

    PageUtils queryPage(Map<String, Object> params);
    
   	List<InterviewScheduleVO> selectListVO(Wrapper<InterviewScheduleEntity> wrapper);
   	
   	InterviewScheduleVO selectVO(@Param("ew") Wrapper<InterviewScheduleEntity> wrapper);
   	
   	List<InterviewScheduleView> selectListView(Wrapper<InterviewScheduleEntity> wrapper);
   	
   	InterviewScheduleView selectView(@Param("ew") Wrapper<InterviewScheduleEntity> wrapper);
   	
   	PageUtils queryPage(Map<String, Object> params,Wrapper<InterviewScheduleEntity> wrapper);
   	
}



