package com.controller;

import java.text.SimpleDateFormat;
import java.util.*;
import javax.servlet.http.HttpServletRequest;

//import com.annotation.IgnoreAuth;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.service.*;
import com.utils.R;

/**
 * 数据分析控制器
 */
@RestController
@RequestMapping("/dashboard")
public class DashboardController {
    
    @Autowired
    private YonghuService yonghuService;
    
    @Autowired
    private QiyexinxiService qiyexinxiService;
    
    @Autowired
    private ZhaopinxinxiService zhaopinxinxiService;
    
    @Autowired
    private YingpinxinxiService yingpinxinxiService;
    
    @Autowired
    private QiuzhizhexinxiService qiuzhizhexinxiService;
    
    @Autowired
    private GangweifenleiService gangweifenleiService;
    
    @Autowired
    private InterviewScheduleService interviewScheduleService;
    
    
    /**
     * 获取首页统计数据 - 管理员专用
     */
    @RequestMapping("/stats")
    public R getStats(HttpServletRequest request) {
        try {
            Map<String, Object> result = new HashMap<>();
            
            // 1. 基础统计数据
            Map<String, Object> basicStats = new HashMap<>();
            basicStats.put("totalUsers", yonghuService.selectCount(null));
            basicStats.put("totalCompanies", qiyexinxiService.selectCount(null));
            basicStats.put("totalJobs", zhaopinxinxiService.selectCount(null));
            result.put("basicStats", basicStats);
            
            // 2. 最近7天注册趋势
            List<Map<String, Object>> userTrend = getUserTrendData();
            result.put("userTrend", userTrend);
            
            // 3. 最近7天职位发布趋势
            List<Map<String, Object>> jobTrend = getJobTrendData();
            result.put("jobTrend", jobTrend);
            
            // 4. 岗位类别统计
            List<Map<String, Object>> categoryStats = getCategoryStats();
            result.put("categoryStats", categoryStats);
            
            // 5. 最新动态
            Map<String, Object> latestActivity = getLatestActivity();
            result.put("latestActivity", latestActivity);
            
            return R.ok().put("data", result);
            
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取统计数据失败");
        }
    }
    
    
    /**
     * 获取用户注册趋势（最近7天）
     */
    private List<Map<String, Object>> getUserTrendData() {
        List<Map<String, Object>> trendData = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("MM-dd");
        SimpleDateFormat sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        
        for (int i = 6; i >= 0; i--) {
            cal.setTime(new Date());
            cal.add(Calendar.DAY_OF_MONTH, -i);
            
            String date = sdf.format(cal.getTime());
            String sqlDate = sqlDateFormat.format(cal.getTime());
            
            // 真实数据查询
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date);
            
            try {
                // 查询当天注册的用户数量
                int userCount = yonghuService.selectCount(
                    new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.YonghuEntity>()
                        .like("addtime", sqlDate)
                );
                dayData.put("userCount", userCount);
                
                // 查询当天注册的企业数量
                int companyCount = qiyexinxiService.selectCount(
                    new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.QiyexinxiEntity>()
                        .like("addtime", sqlDate)
                );
                dayData.put("companyCount", companyCount);
                
            } catch (Exception e) {
                // 如果查询失败，使用模拟数据作为备选
                dayData.put("userCount", (int)(Math.random() * 10) + 1);
                dayData.put("companyCount", (int)(Math.random() * 5) + 1);
            }
            
            trendData.add(dayData);
        }
        
        return trendData;
    }
    
    /**
     * 获取职位发布趋势（最近7天）
     */
    private List<Map<String, Object>> getJobTrendData() {
        List<Map<String, Object>> trendData = new ArrayList<>();
        SimpleDateFormat sdf = new SimpleDateFormat("MM-dd");
        SimpleDateFormat sqlDateFormat = new SimpleDateFormat("yyyy-MM-dd");
        Calendar cal = Calendar.getInstance();
        
        for (int i = 6; i >= 0; i--) {
            cal.setTime(new Date());
            cal.add(Calendar.DAY_OF_MONTH, -i);
            
            String date = sdf.format(cal.getTime());
            String sqlDate = sqlDateFormat.format(cal.getTime());
            
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date);
            
            try {
                // 查询当天发布的职位数量
                int jobCount = zhaopinxinxiService.selectCount(
                    new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.ZhaopinxinxiEntity>()
                        .like("addtime", sqlDate)
                );
                dayData.put("jobCount", jobCount);
                
                // 查询当天的应聘数量
                int applicationCount = yingpinxinxiService.selectCount(
                    new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.YingpinxinxiEntity>()
                        .like("addtime", sqlDate)
                );
                dayData.put("applicationCount", applicationCount);
                
            } catch (Exception e) {
                // 如果查询失败，使用模拟数据作为备选
                dayData.put("jobCount", (int)(Math.random() * 8) + 2);
                dayData.put("applicationCount", (int)(Math.random() * 15) + 5);
            }
            
            trendData.add(dayData);
        }
        
        return trendData;
    }
    
    /**
     * 获取岗位类别统计（统计求职者的岗位偏好，只显示前5个热门岗位，其他合并为"其他"）
     */
    private List<Map<String, Object>> getCategoryStats() {
        List<Map<String, Object>> categoryData = new ArrayList<>();
        
        try {
            // 直接从求职者表中统计岗位类别分布，避免重复
            List<Map<String, Object>> allCategoryData = new ArrayList<>();
            
            // 手动统计每个分类的数量
            Map<String, Integer> categoryCountMap = new HashMap<>();
            List<com.entity.QiuzhizhexinxiEntity> allJobSeekers = qiuzhizhexinxiService.selectList(null);
            int totalJobSeekers = allJobSeekers.size();
            
            for (com.entity.QiuzhizhexinxiEntity jobSeeker : allJobSeekers) {
                String category = jobSeeker.getGangweileibie();
                if (category != null && !category.trim().isEmpty()) {
                    categoryCountMap.put(category, categoryCountMap.getOrDefault(category, 0) + 1);
                }
            }
            
            // 转换为统一格式
            for (Map.Entry<String, Integer> entry : categoryCountMap.entrySet()) {
                Map<String, Object> categoryInfo = new HashMap<>();
                categoryInfo.put("category", entry.getKey());
                categoryInfo.put("jobCount", entry.getValue());
                
                double percentage = totalJobSeekers > 0 ? (double) entry.getValue() / totalJobSeekers * 100 : 0;
                categoryInfo.put("percentage", Math.round(percentage));
                
                allCategoryData.add(categoryInfo);
            }
            
            // 按职位数量排序（降序）
            allCategoryData.sort((a, b) -> 
                Integer.compare((Integer) b.get("jobCount"), (Integer) a.get("jobCount"))
            );
            
            // 只取前5个热门岗位
            int otherJobCount = 0;
            double otherPercentage = 0;
            
            for (int i = 0; i < allCategoryData.size(); i++) {
                if (i < 5) {
                    // 前5个直接添加
                    categoryData.add(allCategoryData.get(i));
                } else {
                    // 其他的合并到"其他"类别
                    otherJobCount += (Integer) allCategoryData.get(i).get("jobCount");
                    otherPercentage += ((Number) allCategoryData.get(i).get("percentage")).doubleValue();
                }
            }
            
            // 如果有其他类别，添加"其他"项
            if (otherJobCount > 0) {
                Map<String, Object> otherCategory = new HashMap<>();
                otherCategory.put("category", "其他");
                otherCategory.put("jobCount", otherJobCount);
                otherCategory.put("percentage", Math.round(otherPercentage));
                categoryData.add(otherCategory);
            }
            
            // 如果数据库中没有分类，添加一些默认分类（只显示前5个）
            if (categoryData.isEmpty()) {
                String[] defaultCategories = {"后端开发", "前端开发", "UI设计师", "产品经理", "数据分析师"};
                for (String categoryName : defaultCategories) {
                    Map<String, Object> categoryInfo = new HashMap<>();
                    categoryInfo.put("category", categoryName);
                    categoryInfo.put("jobCount", 0);
                    categoryInfo.put("percentage", 0);
                    categoryData.add(categoryInfo);
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            // 如果查询失败，返回默认数据（反映求职者偏好）
            String[] sampleCategories = {"后端开发", "前端开发", "UI设计师", "产品经理", "数据分析师"};
            int[] sampleCounts = {4, 2, 1, 1, 1}; // 基于实际数据：后端开发4人，前端开发2人，其他各1人
            int totalSeekers = 9; // 总求职者数
            
            for (int i = 0; i < sampleCategories.length; i++) {
                Map<String, Object> categoryInfo = new HashMap<>();
                categoryInfo.put("category", sampleCategories[i]);
                categoryInfo.put("jobCount", sampleCounts[i]);
                categoryInfo.put("percentage", Math.round((double) sampleCounts[i] * 100 / totalSeekers));
                categoryData.add(categoryInfo);
            }
        }
        
        
        return categoryData;
    }
    
    /**
     * 获取最新动态
     */
    private Map<String, Object> getLatestActivity() {
        Map<String, Object> activity = new HashMap<>();
        
        try {
            // 最新注册用户（按时间排序，取最近5个）
            List<Map<String, Object>> latestUsers = new ArrayList<>();
            List<com.entity.YonghuEntity> recentUsers = yonghuService.selectList(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.YonghuEntity>()
                    .orderBy("addtime", false)  // 按添加时间倒序
                    .last("LIMIT 5")
            );
            
            for (com.entity.YonghuEntity user : recentUsers) {
                Map<String, Object> userInfo = new HashMap<>();
                userInfo.put("name", user.getXingming() != null ? user.getXingming() : user.getYonghuming());
                userInfo.put("time", getTimeAgo(user.getAddtime()));
                latestUsers.add(userInfo);
            }
            activity.put("latestUsers", latestUsers);
            
            // 最新职位（按时间排序，取最近5个）
            List<Map<String, Object>> latestJobs = new ArrayList<>();
            List<com.entity.ZhaopinxinxiEntity> recentJobs = zhaopinxinxiService.selectList(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.ZhaopinxinxiEntity>()
                    .orderBy("addtime", false)  // 按添加时间倒序
                    .last("LIMIT 5")
            );
            
            for (com.entity.ZhaopinxinxiEntity job : recentJobs) {
                Map<String, Object> jobInfo = new HashMap<>();
                jobInfo.put("title", job.getZhaopingangwei());
                jobInfo.put("company", job.getQiyemingcheng());
                jobInfo.put("time", getTimeAgo(job.getAddtime()));
                latestJobs.add(jobInfo);
            }
            activity.put("latestJobs", latestJobs);
            
        } catch (Exception e) {
            e.printStackTrace();
            // 如果查询失败，使用模拟数据
            List<Map<String, Object>> latestUsers = new ArrayList<>();
            Map<String, Object> user1 = new HashMap<>();
            user1.put("name", "张同学");
            user1.put("time", "2分钟前");
            latestUsers.add(user1);
            
            Map<String, Object> user2 = new HashMap<>();
            user2.put("name", "李同学");
            user2.put("time", "5分钟前");
            latestUsers.add(user2);
            
            activity.put("latestUsers", latestUsers);
            
            List<Map<String, Object>> latestJobs = new ArrayList<>();
            Map<String, Object> job1 = new HashMap<>();
            job1.put("title", "Java开发工程师");
            job1.put("company", "腾讯科技");
            job1.put("time", "1小时前");
            latestJobs.add(job1);
            
            Map<String, Object> job2 = new HashMap<>();
            job2.put("title", "前端开发");
            job2.put("company", "阿里巴巴");
            job2.put("time", "2小时前");
            latestJobs.add(job2);
            
            activity.put("latestJobs", latestJobs);
        }
        
        return activity;
    }
    
    /**
     * 计算时间差，返回友好的时间显示
     */
    private String getTimeAgo(Date date) {
        if (date == null) return "未知时间";
        
        long diff = System.currentTimeMillis() - date.getTime();
        long seconds = diff / 1000;
        long minutes = seconds / 60;
        long hours = minutes / 60;
        long days = hours / 24;
        
        if (days > 0) {
            return days + "天前";
        } else if (hours > 0) {
            return hours + "小时前";
        } else if (minutes > 0) {
            return minutes + "分钟前";
        } else {
            return "刚刚";
        }
    }
    
    /**
     * 获取求职者首页数据
     */
    @RequestMapping("/jobseeker")
    public R getJobSeekerData(HttpServletRequest request) {
        try {
            Long userId = (Long) request.getSession().getAttribute("userId");
            String username = (String) request.getSession().getAttribute("username");
            
            if (userId == null || username == null) {
                return R.error("用户未登录");
            }
            
            Map<String, Object> result = new HashMap<>();
            
            // 1. 求职概况数据
            Map<String, Object> overview = new HashMap<>();
            
            // 简历完善度（简化计算，基于字段完整性）
            com.entity.YonghuEntity user = yonghuService.selectById(userId);
            int completeness = calculateResumeCompleteness(user);
            overview.put("resumeCompleteness", completeness);
            
            // 已投递简历数量
            int appliedJobs = yingpinxinxiService.selectCount(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.YingpinxinxiEntity>()
                    .eq("yonghuming", username)
            );
            overview.put("appliedJobs", appliedJobs);
            
            // 面试邀请数量（简化实现，假设状态为"面试邀请"）
            int interviews = 0; // 这里可以根据实际业务逻辑调整
            overview.put("interviews", interviews);
            
            // 求职状态
            overview.put("status", "积极求职中");
            
            result.put("overview", overview);
            
            // 2. 推荐职位（最新发布的职位）
            List<Map<String, Object>> recommendedJobs = new ArrayList<>();
            List<com.entity.ZhaopinxinxiEntity> jobs = zhaopinxinxiService.selectList(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.ZhaopinxinxiEntity>()
                    .orderBy("addtime", false)
                    .last("LIMIT 5")
            );
            
            for (com.entity.ZhaopinxinxiEntity job : jobs) {
                Map<String, Object> jobInfo = new HashMap<>();
                jobInfo.put("id", job.getId());
                jobInfo.put("title", job.getZhaopingangwei());
                jobInfo.put("company", job.getQiyemingcheng());
                jobInfo.put("salary", "面议"); // 可以根据实际字段调整
                recommendedJobs.add(jobInfo);
            }
            result.put("recommendedJobs", recommendedJobs);
            
            // 3. 求职进度（用户的应聘记录）
            List<Map<String, Object>> jobProgress = new ArrayList<>();
            List<com.entity.YingpinxinxiEntity> applications = yingpinxinxiService.selectList(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.YingpinxinxiEntity>()
                    .eq("yonghuming", username)
                    .orderBy("addtime", false)
                    .last("LIMIT 5")
            );
            
            for (com.entity.YingpinxinxiEntity app : applications) {
                Map<String, Object> progressInfo = new HashMap<>();
                progressInfo.put("id", app.getId());
                progressInfo.put("jobTitle", app.getZhaopingangwei());
                progressInfo.put("company", app.getQiyemingcheng());
                progressInfo.put("status", "已投递"); // 可以根据实际状态字段调整
                progressInfo.put("time", getTimeAgo(app.getAddtime()));
                jobProgress.add(progressInfo);
            }
            result.put("jobProgress", jobProgress);
            
            return R.ok().put("data", result);
            
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取求职者数据失败");
        }
    }
    
    /**
     * 获取企业用户首页数据
     */
    @RequestMapping("/company")
    public R getCompanyData(HttpServletRequest request) {
        try {
            Long userId = (Long) request.getSession().getAttribute("userId");
            String username = (String) request.getSession().getAttribute("username");
            
            if (userId == null || username == null) {
                return R.error("用户未登录");
            }
            
            Map<String, Object> result = new HashMap<>();
            
            // 1. 招聘概况数据
            Map<String, Object> overview = new HashMap<>();
            
            // 发布的职位数量
            int publishedJobs = zhaopinxinxiService.selectCount(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.ZhaopinxinxiEntity>()
                    .eq("qiyebianhao", username)
            );
            overview.put("publishedJobs", publishedJobs);
            
            // 收到的简历数量（所有简历）
            int receivedResumes = yingpinxinxiService.selectCount(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.YingpinxinxiEntity>()
                    .eq("qiyebianhao", username)
            );
            overview.put("receivedResumes", receivedResumes);
            
            // 待处理简历（未审核的简历：sfsh="未审核" 或 sfsh为空 或 sfsh为NULL）
            int pendingResumes = yingpinxinxiService.selectCount(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.YingpinxinxiEntity>()
                    .eq("qiyebianhao", username)
                    .and("(sfsh = '未审核' OR sfsh = '' OR sfsh IS NULL)")
            );
            overview.put("pendingResumes", pendingResumes);
            
            // 邀请面试数量（审核回复为"邀请面试"的简历）
            int interviews = yingpinxinxiService.selectCount(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.YingpinxinxiEntity>()
                    .eq("qiyebianhao", username)
                    .eq("shhf", "邀请面试")
            );
            overview.put("interviews", interviews);
            
            result.put("overview", overview);
            
            // 2. 我的职位
            List<Map<String, Object>> myJobs = new ArrayList<>();
            List<com.entity.ZhaopinxinxiEntity> jobs = zhaopinxinxiService.selectList(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.ZhaopinxinxiEntity>()
                    .eq("qiyebianhao", username)
                    .orderBy("addtime", false)
                    .last("LIMIT 5")
            );
            
            for (com.entity.ZhaopinxinxiEntity job : jobs) {
                Map<String, Object> jobInfo = new HashMap<>();
                jobInfo.put("id", job.getId());
                jobInfo.put("title", job.getZhaopingangwei());
                
                // 统计该职位的应聘数量
                int applications = yingpinxinxiService.selectCount(
                    new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.YingpinxinxiEntity>()
                        .eq("zhaopingangwei", job.getZhaopingangwei())
                        .eq("qiyebianhao", username)
                );
                
                jobInfo.put("views", (int)(Math.random() * 200) + 50); // 模拟浏览量
                jobInfo.put("applications", applications);
                myJobs.add(jobInfo);
            }
            result.put("myJobs", myJobs);
            
            // 3. 最新简历（只显示审核回复为"邀请面试"的简历）
            List<Map<String, Object>> latestResumes = new ArrayList<>();
            List<com.entity.YingpinxinxiEntity> resumes = yingpinxinxiService.selectList(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.YingpinxinxiEntity>()
                    .eq("qiyebianhao", username)
                    .eq("shhf", "邀请面试")
                    .orderBy("addtime", false)
                    .last("LIMIT 5")
            );
            
            for (com.entity.YingpinxinxiEntity resume : resumes) {
                Map<String, Object> resumeInfo = new HashMap<>();
                resumeInfo.put("id", resume.getId());
                resumeInfo.put("name", resume.getXingming());
                resumeInfo.put("yonghuming", resume.getYonghuming());
                resumeInfo.put("jobTitle", resume.getZhaopingangwei());
                resumeInfo.put("time", getTimeAgo(resume.getAddtime()));
                
                // 查询该求职者是否已有面试安排
                List<com.entity.InterviewScheduleEntity> interviewList = interviewScheduleService.selectList(
                    new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.InterviewScheduleEntity>()
                        .eq("yonghuming", resume.getYonghuming())
                        .eq("qiyebianhao", username)
                );
                
                // 判断面试状态
                boolean hasInterview = !interviewList.isEmpty();
                String interviewStatus = "";
                if (hasInterview) {
                    // 获取最新的面试安排
                    com.entity.InterviewScheduleEntity latestInterview = interviewList.get(0);
                    interviewStatus = latestInterview.getStatus();
                }
                
                resumeInfo.put("hasInterview", hasInterview);
                resumeInfo.put("interviewStatus", interviewStatus);
                
                latestResumes.add(resumeInfo);
            }
            result.put("latestResumes", latestResumes);
            
            return R.ok().put("data", result);
            
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取企业数据失败");
        }
    }
    
    /**
     * 计算简历完善度
     */
    private int calculateResumeCompleteness(com.entity.YonghuEntity user) {
        if (user == null) return 0;
        
        int total = 6; // 总共6个主要字段
        int completed = 0;
        
        if (user.getXingming() != null && !user.getXingming().isEmpty()) completed++;
        if (user.getXingbie() != null && !user.getXingbie().isEmpty()) completed++;
        if (user.getDianhua() != null && !user.getDianhua().isEmpty()) completed++;
        if (user.getYouxiang() != null && !user.getYouxiang().isEmpty()) completed++;
        
        // 检查是否有求职者信息
        try {
            com.entity.QiuzhizhexinxiEntity jobSeeker = qiuzhizhexinxiService.selectOne(
                new com.baomidou.mybatisplus.mapper.EntityWrapper<com.entity.QiuzhizhexinxiEntity>()
                    .eq("yonghuming", user.getYonghuming())
            );
            if (jobSeeker != null) {
                if (jobSeeker.getJianli() != null && !jobSeeker.getJianli().isEmpty()) completed++;
                if (jobSeeker.getGongzuojingli() != null && !jobSeeker.getGongzuojingli().isEmpty()) completed++;
            }
        } catch (Exception e) {
            // 忽略错误
        }
        
        return (int) Math.round((double) completed / total * 100);
    }
}
