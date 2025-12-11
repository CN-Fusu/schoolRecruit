package com.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.lang.reflect.InvocationTargetException;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.beanutils.BeanUtils;


/**
 * 求职意向
 * 数据库通用操作实体类（普通增删改查）
 */
@TableName("job_intentions")
public class JobIntentionEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;


	public JobIntentionEntity() {
		
	}
	
	public JobIntentionEntity(T t) {
		try {
			BeanUtils.copyProperties(this, t);
		} catch (IllegalAccessException | InvocationTargetException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	/**
	 * 主键id
	 */
	@TableId
	private Long id;
	/**
	 * 用户名
	 */
					
	private String yonghuming;
	
	/**
	 * 期望职位
	 */
					
	private String desiredPositions;
	
	/**
	 * 期望行业
	 */
					
	private String desiredIndustry;
	
	/**
	 * 期望工作地点
	 */
					
	private String desiredLocation;
	
	/**
	 * 期望薪资最低
	 */
					
	private BigDecimal salaryMin;
	
	/**
	 * 期望薪资最高
	 */
					
	private BigDecimal salaryMax;
	
	/**
	 * 工作类型
	 */
					
	private String workType;
	
	/**
	 * 求职状态
	 */
					
	private String jobStatus;
	
	
	/**
	 * 是否启用
	 */
					
	private Integer isActive;
	
	/**
	 * 添加时间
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
	 * 设置：主键id
	 */
	 
	public void setId(Long id) {
		this.id = id;
	}
	
	/**
	 * 获取：主键id
	 */
	public Long getId() {
		return id;
	}
				
	
	/**
	 * 设置：用户名
	 */
	 
	public void setYonghuming(String yonghuming) {
		this.yonghuming = yonghuming;
	}
	
	/**
	 * 获取：用户名
	 */
	public String getYonghuming() {
		return yonghuming;
	}
				
	
	/**
	 * 设置：期望职位
	 */
	 
	public void setDesiredPositions(String desiredPositions) {
		this.desiredPositions = desiredPositions;
	}
	
	/**
	 * 获取：期望职位
	 */
	public String getDesiredPositions() {
		return desiredPositions;
	}
				
	
	/**
	 * 设置：期望行业
	 */
	 
	public void setDesiredIndustry(String desiredIndustry) {
		this.desiredIndustry = desiredIndustry;
	}
	
	/**
	 * 获取：期望行业
	 */
	public String getDesiredIndustry() {
		return desiredIndustry;
	}
				
	
	/**
	 * 设置：期望工作地点
	 */
	 
	public void setDesiredLocation(String desiredLocation) {
		this.desiredLocation = desiredLocation;
	}
	
	/**
	 * 获取：期望工作地点
	 */
	public String getDesiredLocation() {
		return desiredLocation;
	}
				
	
	/**
	 * 设置：期望薪资最低
	 */
	 
	public void setSalaryMin(BigDecimal salaryMin) {
		this.salaryMin = salaryMin;
	}
	
	/**
	 * 获取：期望薪资最低
	 */
	public BigDecimal getSalaryMin() {
		return salaryMin;
	}
				
	
	/**
	 * 设置：期望薪资最高
	 */
	 
	public void setSalaryMax(BigDecimal salaryMax) {
		this.salaryMax = salaryMax;
	}
	
	/**
	 * 获取：期望薪资最高
	 */
	public BigDecimal getSalaryMax() {
		return salaryMax;
	}
				
	
	/**
	 * 设置：工作类型
	 */
	 
	public void setWorkType(String workType) {
		this.workType = workType;
	}
	
	/**
	 * 获取：工作类型
	 */
	public String getWorkType() {
		return workType;
	}
				
	
	/**
	 * 设置：求职状态
	 */
	 
	public void setJobStatus(String jobStatus) {
		this.jobStatus = jobStatus;
	}
	
	/**
	 * 获取：求职状态
	 */
	public String getJobStatus() {
		return jobStatus;
	}
				
	
	/**
	 * 设置：是否启用
	 */
	 
	public void setIsActive(Integer isActive) {
		this.isActive = isActive;
	}
	
	/**
	 * 获取：是否启用
	 */
	public Integer getIsActive() {
		return isActive;
	}
				
	
	/**
	 * 设置：添加时间
	 */
	 
	public void setAddtime(Date addtime) {
		this.addtime = addtime;
	}
	
	/**
	 * 获取：添加时间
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

