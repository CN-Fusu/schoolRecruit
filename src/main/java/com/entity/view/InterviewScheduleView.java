package com.entity.view;

import com.entity.InterviewScheduleEntity;

import com.baomidou.mybatisplus.annotations.TableName;
import org.apache.commons.beanutils.BeanUtils;
import java.lang.reflect.InvocationTargetException;

import java.io.Serializable;
 

/**
 * 面试安排
 * 后端返回视图实体辅助类   
 * （通常后端关联的表或者自定义的字段需要返回使用）
 */
@TableName("interview_schedules")
public class InterviewScheduleView extends InterviewScheduleEntity<InterviewScheduleView> implements Serializable {
	private static final long serialVersionUID = 1L;

	public InterviewScheduleView(){
	}
 
 	public InterviewScheduleView(InterviewScheduleEntity interviewScheduleEntity){
 	try {
			BeanUtils.copyProperties(this, interviewScheduleEntity);
		} catch (IllegalAccessException | InvocationTargetException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
 		
	}
}



