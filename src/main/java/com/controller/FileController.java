package com.controller;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.ResourceUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.annotation.IgnoreAuth;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.entity.ConfigEntity;
import com.entity.EIException;
import com.service.ConfigService;
import com.utils.R;

/**
 * 上传文件映射表
 */
@RestController
@RequestMapping("file")
@SuppressWarnings({"unchecked","rawtypes"})
public class FileController{
	@Autowired
    private ConfigService configService;
	/**
	 * 上传文件
	 */
	@IgnoreAuth
	@RequestMapping("/upload")
	public R upload(@RequestParam("file") MultipartFile file,String type) throws Exception {
		if (file.isEmpty()) {
			throw new EIException("上传文件不能为空");
		}
		String originalFilename = file.getOriginalFilename();
		if (originalFilename == null || originalFilename.isEmpty()) {
			throw new EIException("文件名不能为空");
		}
		String fileExt = originalFilename.substring(originalFilename.lastIndexOf(".")+1);
		
		// 优先保存到源码目录，确保文件不会在重新编译时丢失
		File sourceUploadDir = new File("src/main/resources/static/upload/");
		if (!sourceUploadDir.exists()) {
			sourceUploadDir.mkdirs();
		}
		
		// 同时保存到编译目录，确保当前运行时可以访问
		File path = new File(ResourceUtils.getURL("classpath:static").getPath());
		if(!path.exists()) {
		    path = new File("");
		}
		File upload = new File(path.getAbsolutePath(),"/upload/");
		if(!upload.exists()) {
		    upload.mkdirs();
		}
		
		String fileName = new Date().getTime()+"."+fileExt;
		
		// 保存到源码目录
		File sourceDest = new File(sourceUploadDir.getAbsolutePath() + "/" + fileName);
		file.transferTo(sourceDest);
		
		// 复制到编译目录
		File dest = new File(upload.getAbsolutePath()+"/"+fileName);
		FileUtils.copyFile(sourceDest, dest);
		if(StringUtils.isNotBlank(type) && type.equals("1")) {
			ConfigEntity configEntity = configService.selectOne(new EntityWrapper<ConfigEntity>().eq("name", "faceFile"));
			if(configEntity==null) {
				configEntity = new ConfigEntity();
				configEntity.setName("faceFile");
				configEntity.setValue(fileName);
			} else {
				configEntity.setValue(fileName);
			}
			configService.insertOrUpdate(configEntity);
		}
		return R.ok().put("file", fileName);
	}
	
	/**
	 * 下载文件
	 */
	@IgnoreAuth
	@RequestMapping("/download")
	public ResponseEntity<byte[]> download(@RequestParam String fileName, @RequestParam(defaultValue = "false") boolean preview) {
		try {
			// 优先从源码目录读取文件
			File sourceFile = new File("src/main/resources/static/upload/" + fileName);
			File file = sourceFile;
			
			// 如果源码目录没有，再从编译目录读取
			if (!sourceFile.exists()) {
				File path = new File(ResourceUtils.getURL("classpath:static").getPath());
				if(!path.exists()) {
				    path = new File("");
				}
				File upload = new File(path.getAbsolutePath(),"/upload/");
				if(!upload.exists()) {
				    upload.mkdirs();
				}
				file = new File(upload.getAbsolutePath()+"/"+fileName);
			}
			if(file.exists()){
				/*if(!fileService.canRead(file, SessionManager.getSessionUser())){
					getResponse().sendError(403);
				}*/
				HttpHeaders headers = new HttpHeaders();
				
				// 根据文件类型设置Content-Type
				String fileExt = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
				if (preview) {
					// 预览模式：设置正确的Content-Type，不设置attachment
					switch (fileExt) {
						case "pdf":
							headers.setContentType(MediaType.APPLICATION_PDF);
							break;
						case "doc":
						case "docx":
							headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
							headers.setContentDispositionFormData("inline", fileName);
							break;
						default:
							headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
							headers.setContentDispositionFormData("inline", fileName);
					}
				} else {
					// 下载模式：强制下载
					headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);    
					headers.setContentDispositionFormData("attachment", fileName);
				}
				
			    return new ResponseEntity<byte[]>(FileUtils.readFileToByteArray(file), headers, HttpStatus.OK);
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
		return new ResponseEntity<byte[]>(HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
}
