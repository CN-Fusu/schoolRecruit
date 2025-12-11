package com.entity;

import com.baomidou.mybatisplus.annotations.TableId;
import com.baomidou.mybatisplus.annotations.TableName;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.lang.reflect.InvocationTargetException;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.apache.commons.beanutils.BeanUtils;


/**
 * 面试安排
 * 数据库通用操作实体类（普通增删改查）
 */
@TableName("interview_schedules")
public class InterviewScheduleEntity<T> implements Serializable {
	private static final long serialVersionUID = 1L;


	public InterviewScheduleEntity() {
		
	}
	
	public InterviewScheduleEntity(T t) {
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
	 * 求职者用户名
	 */
					
	private String yonghuming;
	
		
	/**
	 * 求职者姓名
	 */
				
	private String xingming;
	/**
	 * 企业编号
	 */
					
	private String qiyebianhao;
	
	/**
	 * 职位名称
	 */
					
	private String jobTitle;
	
	/**
	 * 面试类型
	 */
					
	private String interviewType;
	
	/**
	 * 面试时间
	 */
		
	@JsonFormat(locale="zh", timezone="GMT+8", pattern="yyyy-MM-dd HH:mm:ss")
	@DateTimeFormat 
	private Date interviewDate;
	
	/**
	 * 面试地点
	 */
					
	private String interviewLocation;
	
	/**
	 * 面试官
	 */
					
	private String interviewer;
	
	/**
	 * 联系电话
	 */
					
	private String contactPhone;
	
	/**
	 * 面试备注
	 */
					
	private String interviewNotes;
	
	/**
	 * 状态
	 */
					
	private String status;
	
	/**
	 * 面试结果
	 */
					
	private String result;
	
	/**
	 * 面试反馈
	 */
					
	private String feedback;
	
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
	 * 设置：求职者姓名
	 */
	 
	public void setXingming(String xingming) {
		this.xingming = xingming;
	}
	
	/**
	 * 获取：求职者姓名
	 */
	public String getXingming() {
		return xingming;
	}	
	
	/**
	 * 设置：求职者用户名
	 */
	 
	public void setYonghuming(String yonghuming) {
		this.yonghuming = yonghuming;
	}
	
	/**
	 * 获取：求职者用户名
	 */
	public String getYonghuming() {
		return yonghuming;
	}
				
	
	/**
	 * 设置：企业编号
	 */
	 
	public void setQiyebianhao(String qiyebianhao) {
		this.qiyebianhao = qiyebianhao;
	}
	
	/**
	 * 获取：企业编号
	 */
	public String getQiyebianhao() {
		return qiyebianhao;
	}
				
	
	/**
	 * 设置：职位名称
	 */
	 
	public void setJobTitle(String jobTitle) {
		this.jobTitle = jobTitle;
	}
	
	/**
	 * 获取：职位名称
	 */
	public String getJobTitle() {
		return jobTitle;
	}
				
	
	/**
	 * 设置：面试类型
	 */
	 
	public void setInterviewType(String interviewType) {
		this.interviewType = interviewType;
	}
	
	/**
	 * 获取：面试类型
	 */
	public String getInterviewType() {
		return interviewType;
	}
				
	
	/**
	 * 设置：面试时间
	 */
	 
	public void setInterviewDate(Date interviewDate) {
		this.interviewDate = interviewDate;
	}
	
	/**
	 * 获取：面试时间
	 */
	public Date getInterviewDate() {
		return interviewDate;
	}
				
	
	/**
	 * 设置：面试地点
	 */
	 
	public void setInterviewLocation(String interviewLocation) {
		this.interviewLocation = interviewLocation;
	}
	
	/**
	 * 获取：面试地点
	 */
	public String getInterviewLocation() {
		return interviewLocation;
	}
				
	
	/**
	 * 设置：面试官
	 */
	 
	public void setInterviewer(String interviewer) {
		this.interviewer = interviewer;
	}
	
	/**
	 * 获取：面试官
	 */
	public String getInterviewer() {
		return interviewer;
	}
				
	
	/**
	 * 设置：联系电话
	 */
	 
	public void setContactPhone(String contactPhone) {
		this.contactPhone = contactPhone;
	}
	
	/**
	 * 获取：联系电话
	 */
	public String getContactPhone() {
		return contactPhone;
	}
				
	
	/**
	 * 设置：面试备注
	 */
	 
	public void setInterviewNotes(String interviewNotes) {
		this.interviewNotes = interviewNotes;
	}
	
	/**
	 * 获取：面试备注
	 */
	public String getInterviewNotes() {
		return interviewNotes;
	}
				
	
	/**
	 * 设置：状态
	 */
	 
	public void setStatus(String status) {
		this.status = status;
	}
	
	/**
	 * 获取：状态
	 */
	public String getStatus() {
		return status;
	}
				
	
	/**
	 * 设置：面试结果
	 */
	 
	public void setResult(String result) {
		this.result = result;
	}
	
	/**
	 * 获取：面试结果
	 */
	public String getResult() {
		return result;
	}
				
	
	/**
	 * 设置：面试反馈
	 */
	 
	public void setFeedback(String feedback) {
		this.feedback = feedback;
	}
	
	/**
	 * 获取：面试反馈
	 */
	public String getFeedback() {
		return feedback;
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



