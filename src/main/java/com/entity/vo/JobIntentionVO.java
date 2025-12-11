package com.entity.vo;

import java.io.Serializable;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 求职意向
 * 手机端接口返回实体辅助类 
 * （主要作用去除一些不必要的字段）
 */
public class JobIntentionVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	
	private Long id;
		
	/**
	 * 用户ID
	 */
	
	private Long userId;
		
	/**
	 * 期望职位
	 */
	
	private String expectedPosition;
		
	/**
	 * 期望薪资
	 */
	
	private String expectedSalary;
		
	/**
	 * 期望地点
	 */
	
	private String expectedLocation;
		
	/**
	 * 工作类型
	 */
	
	private String jobType;
		
	/**
	 * 行业偏好
	 */
	
	private String industryPreference;
		
	/**
	 * 技能标签
	 */
	
	private String skillTags;
		
	/**
	 * 创建时间
	 */
		
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat 
	private Date addtime;
		
	/**
	 * 更新时间
	 */
		
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat 
	private Date updatetime;

	/**
	 * 设置：主键
	 */
	 
	public void setId(Long id) {
		this.id = id;
	}
	
	/**
	 * 获取：主键
	 */
	public Long getId() {
		return id;
	}
				
	
	/**
	 * 设置：用户ID
	 */
	 
	public void setUserId(Long userId) {
		this.userId = userId;
	}
	
	/**
	 * 获取：用户ID
	 */
	public Long getUserId() {
		return userId;
	}
				
	
	/**
	 * 设置：期望职位
	 */
	 
	public void setExpectedPosition(String expectedPosition) {
		this.expectedPosition = expectedPosition;
	}
	
	/**
	 * 获取：期望职位
	 */
	public String getExpectedPosition() {
		return expectedPosition;
	}
				
	
	/**
	 * 设置：期望薪资
	 */
	 
	public void setExpectedSalary(String expectedSalary) {
		this.expectedSalary = expectedSalary;
	}
	
	/**
	 * 获取：期望薪资
	 */
	public String getExpectedSalary() {
		return expectedSalary;
	}
				
	
	/**
	 * 设置：期望地点
	 */
	 
	public void setExpectedLocation(String expectedLocation) {
		this.expectedLocation = expectedLocation;
	}
	
	/**
	 * 获取：期望地点
	 */
	public String getExpectedLocation() {
		return expectedLocation;
	}
				
	
	/**
	 * 设置：工作类型
	 */
	 
	public void setJobType(String jobType) {
		this.jobType = jobType;
	}
	
	/**
	 * 获取：工作类型
	 */
	public String getJobType() {
		return jobType;
	}
				
	
	/**
	 * 设置：行业偏好
	 */
	 
	public void setIndustryPreference(String industryPreference) {
		this.industryPreference = industryPreference;
	}
	
	/**
	 * 获取：行业偏好
	 */
	public String getIndustryPreference() {
		return industryPreference;
	}
				
	
	/**
	 * 设置：技能标签
	 */
	 
	public void setSkillTags(String skillTags) {
		this.skillTags = skillTags;
	}
	
	/**
	 * 获取：技能标签
	 */
	public String getSkillTags() {
		return skillTags;
	}
				
	
	/**
	 * 设置：创建时间
	 */
	 
	public void setAddtime(Date addtime) {
		this.addtime = addtime;
	}
	
	/**
	 * 获取：创建时间
	 */
	public Date getAddtime() {
		return addtime;
	}
				
	
	/**
	 * 设置：更新时间
	 */
	 
	public void setUpdatetime(Date updatetime) {
		this.updatetime = updatetime;
	}
	
	/**
	 * 获取：更新时间
	 */
	public Date getUpdatetime() {
		return updatetime;
	}
			
}
