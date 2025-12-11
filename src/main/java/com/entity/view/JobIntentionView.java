package com.entity.view;

import com.entity.JobIntentionEntity;

import com.baomidou.mybatisplus.annotations.TableName;
import org.apache.commons.beanutils.BeanUtils;
import java.lang.reflect.InvocationTargetException;

import java.io.Serializable;
 

/**
 * 求职意向
 * 后端返回视图实体辅助类   
 * （通常后端关联的表或者自定义的字段需要返回使用）
 */
@TableName("job_intentions")
public class JobIntentionView extends JobIntentionEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	public JobIntentionView(){
	}
 
 	public JobIntentionView(JobIntentionEntity jobIntentionEntity){
 	try {
			BeanUtils.copyProperties(this, jobIntentionEntity);
		} catch (IllegalAccessException | InvocationTargetException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
 		
	}
}
