package com.entity.vo;

import java.io.Serializable;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * 简历模板
 * 手机端接口返回实体辅助类 
 * （主要作用去除一些不必要的字段）
 */
public class ResumeTemplateVO implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	
	private Long id;
		
	/**
	 * 模板名称
	 */
	
	private String templateName;
		
	/**
	 * 模板描述
	 */
	
	private String templateDescription;
		
	/**
	 * 模板内容
	 */
	
	private String templateContent;
		
	/**
	 * 模板类型
	 */
	
	private String templateType;
		
	/**
	 * 预览图片
	 */
	
	private String previewImage;
		
	/**
	 * 是否推荐
	 */
	
	private Integer isRecommended;
		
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
	 * 设置：模板名称
	 */
	 
	public void setTemplateName(String templateName) {
		this.templateName = templateName;
	}
	
	/**
	 * 获取：模板名称
	 */
	public String getTemplateName() {
		return templateName;
	}
				
	
	/**
	 * 设置：模板描述
	 */
	 
	public void setTemplateDescription(String templateDescription) {
		this.templateDescription = templateDescription;
	}
	
	/**
	 * 获取：模板描述
	 */
	public String getTemplateDescription() {
		return templateDescription;
	}
				
	
	/**
	 * 设置：模板内容
	 */
	 
	public void setTemplateContent(String templateContent) {
		this.templateContent = templateContent;
	}
	
	/**
	 * 获取：模板内容
	 */
	public String getTemplateContent() {
		return templateContent;
	}
				
	
	/**
	 * 设置：模板类型
	 */
	 
	public void setTemplateType(String templateType) {
		this.templateType = templateType;
	}
	
	/**
	 * 获取：模板类型
	 */
	public String getTemplateType() {
		return templateType;
	}
				
	
	/**
	 * 设置：预览图片
	 */
	 
	public void setPreviewImage(String previewImage) {
		this.previewImage = previewImage;
	}
	
	/**
	 * 获取：预览图片
	 */
	public String getPreviewImage() {
		return previewImage;
	}
				
	
	/**
	 * 设置：是否推荐
	 */
	 
	public void setIsRecommended(Integer isRecommended) {
		this.isRecommended = isRecommended;
	}
	
	/**
	 * 获取：是否推荐
	 */
	public Integer getIsRecommended() {
		return isRecommended;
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
