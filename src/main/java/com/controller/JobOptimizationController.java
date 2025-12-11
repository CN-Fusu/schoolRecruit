package com.controller;

import java.util.Map;
import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Date;

import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.entity.JobIntentionEntity;
import com.entity.YonghuEntity;
import com.entity.ZhaopinxinxiEntity;
import com.entity.YingpinxinxiEntity;
import com.service.JobIntentionService;

import com.service.YonghuService;
import com.service.ZhaopinxinxiService;
import com.service.YingpinxinxiService;
import com.utils.R;


/**
 * 求职体验优化控制器
 * 提供智能推荐、一键申请、简历优化等功能
 */
@RestController
@RequestMapping("/job-optimization")
@SuppressWarnings("rawtypes")
public class JobOptimizationController {
    
    @Autowired
    private JobIntentionService jobIntentionService;
    
    
    @Autowired
    private YonghuService yonghuService;
    
    @Autowired
    private ZhaopinxinxiService zhaopinxinxiService;
    
    @Autowired
    private YingpinxinxiService yingpinxinxiService;
    
    /**
     * 获取智能职位推荐
     */
    @RequestMapping("/smart-recommendations")
    public R getSmartRecommendations(HttpServletRequest request) {
        try {
            String username = (String) request.getSession().getAttribute("username");
            if (username == null) {
                return R.error("用户未登录");
            }
            
            // 获取用户信息
            YonghuEntity user = yonghuService.selectOne(
                new EntityWrapper<YonghuEntity>().eq("yonghuming", username)
            );
            
            // 获取用户求职意向
            JobIntentionEntity intention = jobIntentionService.selectOne(
                new EntityWrapper<JobIntentionEntity>().eq("yonghuming", username)
            );
            
            List<Map<String, Object>> recommendations = new ArrayList<>();
            
            // 基于求职意向进行职位推荐
            EntityWrapper<ZhaopinxinxiEntity> wrapper = new EntityWrapper<>();
            
            if (intention != null && intention.getDesiredPositions() != null) {
                // 根据期望职位推荐
                String[] positions = intention.getDesiredPositions().split(",");
                for (String position : positions) {
                    wrapper.or().like("zhaopingangwei", position.trim());
                }
            } else {
                // 如果没有求职意向，推荐最新职位
                wrapper.orderBy("addtime", false);
            }
            
            List<ZhaopinxinxiEntity> jobs = zhaopinxinxiService.selectList(wrapper.last("LIMIT 10"));
            
            for (ZhaopinxinxiEntity job : jobs) {
                Map<String, Object> jobInfo = new HashMap<>();
                jobInfo.put("id", job.getId());
                jobInfo.put("title", job.getZhaopingangwei());
                jobInfo.put("company", job.getQiyemingcheng());
                jobInfo.put("salary", "面议"); // 简化处理，招聘信息表中没有薪资字段
                jobInfo.put("location", "不限"); // 简化处理，招聘信息表中没有地点字段
                jobInfo.put("matchScore", calculateMatchScore(intention, job));
                jobInfo.put("addtime", job.getAddtime());
                
                // 检查是否已申请
                int appliedCount = yingpinxinxiService.selectCount(
                    new EntityWrapper<YingpinxinxiEntity>()
                        .eq("yonghuming", username)
                        .eq("zhaopingangwei", job.getZhaopingangwei())
                        .eq("qiyemingcheng", job.getQiyemingcheng())
                );
                jobInfo.put("isApplied", appliedCount > 0);
                
                recommendations.add(jobInfo);
            }
            
            // 按匹配度排序
            recommendations.sort((a, b) -> 
                Integer.compare((Integer) b.get("matchScore"), (Integer) a.get("matchScore"))
            );
            
            return R.ok().put("data", recommendations);
            
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取推荐职位失败");
        }
    }
    
    /**
     * 一键申请职位
     */
    @RequestMapping("/quick-apply")
    public R quickApply(@RequestBody Map<String, Object> params, HttpServletRequest request) {
        try {
            String username = (String) request.getSession().getAttribute("username");
            Long userId = (Long) request.getSession().getAttribute("userId");
            
            if (username == null || userId == null) {
                return R.error("用户未登录");
            }
            
            Long jobId = Long.parseLong(params.get("jobId").toString());
            
            // 获取职位信息
            ZhaopinxinxiEntity job = zhaopinxinxiService.selectById(jobId);
            if (job == null) {
                return R.error("职位不存在");
            }
            
            // 检查是否已申请
            int existCount = yingpinxinxiService.selectCount(
                new EntityWrapper<YingpinxinxiEntity>()
                    .eq("yonghuming", username)
                    .eq("zhaopingangwei", job.getZhaopingangwei())
                    .eq("qiyemingcheng", job.getQiyemingcheng())
            );
            
            if (existCount > 0) {
                return R.error("您已经申请过该职位");
            }
            
            // 获取用户信息
            YonghuEntity user = yonghuService.selectById(userId);
            
            // 创建应聘记录
            YingpinxinxiEntity application = new YingpinxinxiEntity();
            application.setYonghuming(username);
            application.setXingming(user.getXingming());
            application.setDianhua(user.getDianhua());
            // 设置用户的简历文件
            application.setJianli(user.getJianli());
            application.setZhaopingangwei(job.getZhaopingangwei());
            application.setQiyemingcheng(job.getQiyemingcheng());
            application.setQiyebianhao(job.getQiyebianhao());
            application.setAddtime(new Date());
            
            yingpinxinxiService.insert(application);
            
            return R.ok("申请成功");
            
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("申请失败");
        }
    }
    
    
    /**
     * 求职意向分页查询
     */
    @RequestMapping("/job-intentions/page")
    public R getJobIntentionsPage(@RequestParam Map<String, Object> params) {
        try {
            // 构建查询条件
            EntityWrapper<JobIntentionEntity> ew = new EntityWrapper<JobIntentionEntity>();
            
            // 添加查询条件
            if (params.get("yonghuming") != null) {
                ew.like("yonghuming", params.get("yonghuming").toString());
            }
            if (params.get("qiwangzhiwei") != null) {
                ew.like("qiwangzhiwei", params.get("qiwangzhiwei").toString());
            }
            if (params.get("qiwangxinzi") != null) {
                ew.like("qiwangxinzi", params.get("qiwangxinzi").toString());
            }
            
            // 分页参数
            int page = params.get("page") != null ? Integer.parseInt(params.get("page").toString()) : 1;
            int limit = params.get("limit") != null ? Integer.parseInt(params.get("limit").toString()) : 10;
            
            // 查询数据
            List<JobIntentionEntity> list = jobIntentionService.selectPage(
                new com.baomidou.mybatisplus.plugins.Page<JobIntentionEntity>(page, limit), ew
            ).getRecords();
            
            // 查询总数
            int total = jobIntentionService.selectCount(ew);
            
            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("list", list);
            result.put("total", total);
            result.put("page", page);
            result.put("limit", limit);
            
            return R.ok().put("data", result);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("查询求职意向失败");
        }
    }
    
    /**
     * 求职意向详情查询
     */
    @RequestMapping("/job-intentions/info/{id}")
    public R getJobIntentionInfo(@PathVariable("id") Long id) {
        try {
            JobIntentionEntity intention = jobIntentionService.selectById(id);
            return R.ok().put("data", intention);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("查询求职意向详情失败");
        }
    }
    
    /**
     * 求职意向新增
     */
    @RequestMapping("/job-intentions/save")
    public R saveJobIntention(@RequestBody JobIntentionEntity intention) {
        try {
            intention.setAddtime(new Date());
            jobIntentionService.insert(intention);
            return R.ok("保存成功");
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("保存失败");
        }
    }
    
    /**
     * 求职意向修改
     */
    @RequestMapping("/job-intentions/update")
    public R updateJobIntention(@RequestBody JobIntentionEntity intention) {
        try {
            intention.setUpdatetime(new Date());
            jobIntentionService.updateById(intention);
            return R.ok("修改成功");
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("修改失败");
        }
    }
    
    /**
     * 求职意向删除
     */
    @RequestMapping("/job-intentions/delete")
    public R deleteJobIntention(@RequestBody Long[] ids) {
        try {
            for (Long id : ids) {
                jobIntentionService.deleteById(id);
            }
            return R.ok("删除成功");
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("删除失败");
        }
    }

    /**
     * 保存或更新求职意向（原有接口保持兼容）
     */
    @RequestMapping("/save-intention")
    public R saveJobIntention(@RequestBody JobIntentionEntity intention, HttpServletRequest request) {
        try {
            // 兼容不同的session key
            String username = (String) request.getSession().getAttribute("username");
            if (username == null) {
                username = (String) request.getSession().getAttribute("adminName");
            }
            
            System.out.println("保存求职意向 - 用户名: " + username);
            System.out.println("求职意向数据: " + intention);
            
            if (username == null) {
                return R.error("用户未登录");
            }
            
            intention.setYonghuming(username);
            
            // 检查是否已存在
            JobIntentionEntity existing = jobIntentionService.selectOne(
                new EntityWrapper<JobIntentionEntity>().eq("yonghuming", username)
            );
            
            if (existing != null) {
                intention.setId(existing.getId());
                intention.setUpdatetime(new Date());
                jobIntentionService.updateById(intention);
                System.out.println("更新求职意向成功");
            } else {
                intention.setAddtime(new Date());
                intention.setUpdatetime(new Date());
                jobIntentionService.insert(intention);
                System.out.println("新增求职意向成功");
            }
            
            return R.ok("保存成功");
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("保存失败");
        }
    }
    
    /**
     * 获取用户求职意向
     */
    @RequestMapping("/get-intention")
    public R getJobIntention(HttpServletRequest request) {
        try {
            // 兼容不同的session key
            String username = (String) request.getSession().getAttribute("username");
            if (username == null) {
                username = (String) request.getSession().getAttribute("adminName");
            }
            
            System.out.println("获取求职意向 - 用户名: " + username);
            
            if (username == null) {
                return R.error("用户未登录");
            }
            
            JobIntentionEntity intention = jobIntentionService.selectOne(
                new EntityWrapper<JobIntentionEntity>().eq("yonghuming", username)
            );
            
            System.out.println("查询到的求职意向: " + intention);
            
            return R.ok().put("data", intention);
        } catch (Exception e) {
            e.printStackTrace();
            return R.error("获取求职意向失败");
        }
    }
    
    /**
     * 计算职位匹配度
     */
    private int calculateMatchScore(JobIntentionEntity intention, ZhaopinxinxiEntity job) {
        if (intention == null) {
            return 60; // 默认匹配度
        }
        
        int score = 0;
        
        // 职位匹配度 (40分)
        if (intention.getDesiredPositions() != null && job.getZhaopingangwei() != null) {
            String[] positions = intention.getDesiredPositions().split(",");
            for (String position : positions) {
                if (job.getZhaopingangwei().contains(position.trim())) {
                    score += 40;
                    break;
                }
            }
        }
        
        // 地点匹配度 (30分) - 暂时简化处理
        // if (intention.getDesiredLocation() != null) {
        //     score += 15; // 给一个基础分
        // }
        
        // 薪资匹配度 (30分) - 暂时简化处理
        // if (intention.getSalaryMin() != null) {
        //     score += 20; // 给一个基础分
        // }
        
        return Math.min(score + 30, 100); // 基础分30分，最高100分
    }
}
