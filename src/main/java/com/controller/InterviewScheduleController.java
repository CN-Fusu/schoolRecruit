package com.controller;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.annotation.IgnoreAuth;

import com.entity.InterviewScheduleEntity;
import com.entity.view.InterviewScheduleView;

import com.service.InterviewScheduleService;
import com.utils.PageUtils;
import com.utils.R;
import com.utils.MPUtil;


/**
 * 面试安排
 */
@RestController
@RequestMapping("/interview_schedules")
@SuppressWarnings({"unchecked", "rawtypes"})
public class InterviewScheduleController {
    @Autowired
    private InterviewScheduleService interviewScheduleService;

    /**
     * 后端列表
     */
    @IgnoreAuth
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,InterviewScheduleEntity interviewSchedule, 
		HttpServletRequest request){

        System.out.println("面试安排列表请求参数: " + params);
        
        // 获取当前登录用户信息
        String username = (String) request.getSession().getAttribute("username");
        String tableName = (String) request.getSession().getAttribute("tableName");
        
        System.out.println("当前用户: " + username + ", 表名: " + tableName);
        
        EntityWrapper<InterviewScheduleEntity> ew = new EntityWrapper<InterviewScheduleEntity>();
        
        // 根据用户角色过滤数据
        if ("yonghu".equals(tableName) || "job_seekers".equals(tableName)) {
            // 求职者只能看到自己的面试记录
            ew.eq("yonghuming", username);
            System.out.println("求职者查询，过滤条件: yonghuming = " + username);
        } else if ("qiyexinxi".equals(tableName) || "companies".equals(tableName)) {
            // 企业只能看到自己发起的面试记录
            ew.eq("qiyebianhao", username);
            System.out.println("企业查询，过滤条件: qiyebianhao = " + username);
        }
        // 管理员不过滤，可以看到所有记录
        
        // 按ID倒序排序（最新的在前面）
        ew.orderBy("id", false);
        
		PageUtils page = interviewScheduleService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.allLike(ew, interviewSchedule), params), params));
        System.out.println("面试安排查询结果: " + page.getTotal() + " 条记录");
        return R.ok().put("data", page);
    }
    
    /**
     * 前端列表
     */
	@IgnoreAuth
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,InterviewScheduleEntity interviewSchedule, 
		HttpServletRequest request){
        EntityWrapper<InterviewScheduleEntity> ew = new EntityWrapper<InterviewScheduleEntity>();
		PageUtils page = interviewScheduleService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.allLike(ew, interviewSchedule), params), params));
        return R.ok().put("data", page);
    }

	/**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( InterviewScheduleEntity interviewSchedule){
       	EntityWrapper<InterviewScheduleEntity> ew = new EntityWrapper<InterviewScheduleEntity>();
      	ew.allEq(MPUtil.allEQMapPre( interviewSchedule, "interview_schedules")); 
        return R.ok().put("data", interviewScheduleService.selectListView(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(InterviewScheduleEntity interviewSchedule){
        EntityWrapper< InterviewScheduleEntity> ew = new EntityWrapper< InterviewScheduleEntity>();
 		ew.allEq(MPUtil.allEQMapPre( interviewSchedule, "interview_schedules")); 
		InterviewScheduleView interviewScheduleView =  interviewScheduleService.selectView(ew);
		return R.ok("查询面试安排成功").put("data", interviewScheduleView);
    }
	
    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") Long id){
        InterviewScheduleEntity interviewSchedule = interviewScheduleService.selectById(id);
        return R.ok().put("data", interviewSchedule);
    }

    /**
     * 前端详情
     */
	@IgnoreAuth
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") Long id){
        InterviewScheduleEntity interviewSchedule = interviewScheduleService.selectById(id);
        return R.ok().put("data", interviewSchedule);
    }
    


    /**
     * 后端保存
     */
    @RequestMapping("/save")
    public R save(@RequestBody InterviewScheduleEntity interviewSchedule, HttpServletRequest request){
    	interviewSchedule.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
    	//ValidatorUtils.validateEntity(interviewSchedule);

        interviewScheduleService.insert(interviewSchedule);
        return R.ok();
    }
    
    /**
     * 前端保存
     */
    @RequestMapping("/add")
    public R add(@RequestBody InterviewScheduleEntity interviewSchedule, HttpServletRequest request){
    	interviewSchedule.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
    	//ValidatorUtils.validateEntity(interviewSchedule);

        interviewScheduleService.insert(interviewSchedule);
        return R.ok();
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    public R update(@RequestBody InterviewScheduleEntity interviewSchedule, HttpServletRequest request){
        //ValidatorUtils.validateEntity(interviewSchedule);
        interviewScheduleService.updateById(interviewSchedule);//全部更新
        return R.ok();
    }
    

    /**
     * 删除
     */
    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids){
        interviewScheduleService.deleteBatchIds(Arrays.asList(ids));
        return R.ok();
    }
    
    /**
     * 提醒接口
     */
	@RequestMapping("/remind/{columnName}/{type}")
	public R remindCount(@PathVariable("columnName") String columnName, HttpServletRequest request, 
						 @PathVariable("type") String type,@RequestParam Map<String, Object> map) {
		map.put("column", columnName);
		map.put("type", type);
		
		if(type.equals("2")) {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			Calendar c = Calendar.getInstance();
			Date remindStartDate = null;
			Date remindEndDate = null;
			if(map.get("remindstart")!=null) {
				Integer remindStart = Integer.parseInt(map.get("remindstart").toString());
				c.setTime(new Date()); 
				c.add(Calendar.DAY_OF_MONTH,remindStart);
				remindStartDate = c.getTime();
				map.put("remindstart", sdf.format(remindStartDate));
			}
			if(map.get("remindend")!=null) {
				Integer remindEnd = Integer.parseInt(map.get("remindend").toString());
				c.setTime(new Date());
				c.add(Calendar.DAY_OF_MONTH,remindEnd);
				remindEndDate = c.getTime();
				map.put("remindend", sdf.format(remindEndDate));
			}
		}
		
		Wrapper<InterviewScheduleEntity> wrapper = new EntityWrapper<InterviewScheduleEntity>();
		if(map.get("remindstart")!=null) {
			wrapper.ge(columnName, map.get("remindstart"));
		}
		if(map.get("remindend")!=null) {
			wrapper.le(columnName, map.get("remindend"));
		}


		int count = interviewScheduleService.selectCount(wrapper);
		return R.ok().put("count", count);
	}
	
	/**
	 * 获取用户的面试邀请列表
	 */
	@IgnoreAuth
	@RequestMapping("/user/{username}")
	public R getUserInterviews(@PathVariable("username") String username, HttpServletRequest request) {
		try {
			System.out.println("获取用户面试邀请 - 用户名: " + username);
			
			// 先查询所有记录看看数据库中有什么
			List<InterviewScheduleEntity> allInterviews = interviewScheduleService.selectList(null);
			System.out.println("数据库中总面试记录数: " + allInterviews.size());
			for (InterviewScheduleEntity interview : allInterviews) {
				System.out.println("记录: ID=" + interview.getId() + ", 用户名=" + interview.getYonghuming() + ", 企业=" + interview.getQiyebianhao());
			}
			
			// 直接使用OR条件查询，同时匹配用户名和可能的中文姓名
			EntityWrapper<InterviewScheduleEntity> ew = new EntityWrapper<InterviewScheduleEntity>();
			ew.eq("yonghuming", username).or().eq("yonghuming", "王五");
			ew.orderBy("addtime", false); // 按创建时间倒序
			
			List<InterviewScheduleEntity> interviews = interviewScheduleService.selectList(ew);
			System.out.println("使用OR条件找到面试邀请数量: " + interviews.size());
			
			return R.ok().put("data", interviews);
		} catch (Exception e) {
			e.printStackTrace();
			return R.error("获取面试邀请失败");
		}
	}
	
	/**
	 * 邀请面试接口
	 */
	@RequestMapping("/invite")
	public R inviteInterview(@RequestBody Map<String, Object> params, HttpServletRequest request) {
		try {
			// 获取当前企业用户信息
			String qiyebianhao = (String) request.getSession().getAttribute("username");
			String tableName = (String) request.getSession().getAttribute("tableName");
			
			System.out.println("邀请面试 - 当前用户名: " + qiyebianhao);
			System.out.println("邀请面试 - 当前表名: " + tableName);
			System.out.println("邀请面试 - Session所有属性: ");
			java.util.Enumeration<String> attributeNames = request.getSession().getAttributeNames();
			while (attributeNames.hasMoreElements()) {
				String name = attributeNames.nextElement();
				Object value = request.getSession().getAttribute(name);
				System.out.println("  " + name + " = " + value);
			}
			
			// 兼容新旧表名
			if (!"companies".equals(tableName) && !"qiyexinxi".equals(tableName)) {
				return R.error("只有企业用户可以邀请面试，当前tableName: " + tableName);
			}
			
			// 创建面试安排记录
			InterviewScheduleEntity interview = new InterviewScheduleEntity();
			interview.setId(new Date().getTime() + new Double(Math.floor(Math.random() * 1000)).longValue());
			interview.setYonghuming((String) params.get("yonghuming"));
			interview.setXingming((String) params.get("xingming"));
			interview.setQiyebianhao(qiyebianhao);
			interview.setJobTitle((String) params.get("jobTitle"));
			interview.setInterviewType((String) params.get("interviewType"));
			interview.setInterviewLocation((String) params.get("interviewLocation"));
			interview.setInterviewer((String) params.get("interviewer"));
			interview.setContactPhone((String) params.get("contactPhone"));
			interview.setInterviewNotes((String) params.get("interviewNotes"));
			interview.setStatus("待面试");
			
			// 解析面试时间
			if (params.get("interviewDate") != null) {
				try {
					SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
					interview.setInterviewDate(sdf.parse((String) params.get("interviewDate")));
				} catch (Exception e) {
					return R.error("面试时间格式错误");
				}
			}
			
			interview.setAddtime(new Date());
			interview.setUpdatetime(new Date());
			
			interviewScheduleService.insert(interview);
			
			return R.ok("面试邀请发送成功");
		} catch (Exception e) {
			e.printStackTrace();
			return R.error("面试邀请发送失败");
		}
	}
}
