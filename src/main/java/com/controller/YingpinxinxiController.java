package com.controller;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Map;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Date;
import java.util.List;
import javax.servlet.http.HttpServletRequest;

import com.utils.ValidatorUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.mapper.Wrapper;
import com.annotation.IgnoreAuth;

import com.entity.YingpinxinxiEntity;
import com.entity.view.YingpinxinxiView;
import com.entity.QiyexinxiEntity;

import com.service.YingpinxinxiService;
import com.service.QiyexinxiService;
import com.service.TokenService;
import com.utils.PageUtils;
import com.utils.R;
import com.utils.MPUtil;
import com.utils.CommonUtil;


/**
 * 应聘信息
 */
@RestController
@RequestMapping("/yingpinxinxi")
public class YingpinxinxiController {
    @Autowired
    private YingpinxinxiService yingpinxinxiService;
    
    @Autowired
    private QiyexinxiService qiyexinxiService;

    /**
     * 后端列表
     */
    @RequestMapping("/page")
    public R page(@RequestParam Map<String, Object> params,YingpinxinxiEntity yingpinxinxi, HttpServletRequest request){
		String tableName = request.getSession().getAttribute("tableName").toString();
		if(tableName.equals("companies")) {
			yingpinxinxi.setQiyebianhao((String)request.getSession().getAttribute("username"));
		}
		if(tableName.equals("yonghu")) {
			yingpinxinxi.setYonghuming((String)request.getSession().getAttribute("username"));
		}
        EntityWrapper<YingpinxinxiEntity> ew = new EntityWrapper<YingpinxinxiEntity>();
		PageUtils page = yingpinxinxiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yingpinxinxi), params), params));

        return R.ok().put("data", page);
    }
    
    /**
     * 前端列表
     */
    @RequestMapping("/list")
    public R list(@RequestParam Map<String, Object> params,YingpinxinxiEntity yingpinxinxi, HttpServletRequest request){
        EntityWrapper<YingpinxinxiEntity> ew = new EntityWrapper<YingpinxinxiEntity>();
		PageUtils page = yingpinxinxiService.queryPage(params, MPUtil.sort(MPUtil.between(MPUtil.likeOrEq(ew, yingpinxinxi), params), params));
        return R.ok().put("data", page);
    }

	/**
     * 列表
     */
    @RequestMapping("/lists")
    public R list( YingpinxinxiEntity yingpinxinxi){
       	EntityWrapper<YingpinxinxiEntity> ew = new EntityWrapper<YingpinxinxiEntity>();
      	ew.allEq(MPUtil.allEQMapPre( yingpinxinxi, "applications")); 
        return R.ok().put("data", yingpinxinxiService.selectListView(ew));
    }

	 /**
     * 查询
     */
    @RequestMapping("/query")
    public R query(YingpinxinxiEntity yingpinxinxi){
        EntityWrapper< YingpinxinxiEntity> ew = new EntityWrapper< YingpinxinxiEntity>();
 		ew.allEq(MPUtil.allEQMapPre( yingpinxinxi, "applications")); 
		YingpinxinxiView yingpinxinxiView =  yingpinxinxiService.selectView(ew);
		return R.ok("查询应聘信息成功").put("data", yingpinxinxiView);
    }
	
    /**
     * 后端详情
     */
    @RequestMapping("/info/{id}")
    public R info(@PathVariable("id") String id){
        YingpinxinxiEntity yingpinxinxi = yingpinxinxiService.selectById(id);
        return R.ok().put("data", yingpinxinxi);
    }

    /**
     * 前端详情
     */
    @RequestMapping("/detail/{id}")
    public R detail(@PathVariable("id") String id){
        YingpinxinxiEntity yingpinxinxi = yingpinxinxiService.selectById(id);
        return R.ok().put("data", yingpinxinxi);
    }
    



    /**
     * 后端保存
     */
    @RequestMapping("/save")
    public R save(@RequestBody YingpinxinxiEntity yingpinxinxi, HttpServletRequest request){
    	yingpinxinxi.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
    	//ValidatorUtils.validateEntity(yingpinxinxi);
    	
    	// 根据企业编号查询企业信息，填充负责人和联系电话
    	if (yingpinxinxi.getQiyebianhao() != null && !yingpinxinxi.getQiyebianhao().isEmpty()) {
    		EntityWrapper<QiyexinxiEntity> wrapper = new EntityWrapper<QiyexinxiEntity>();
    		wrapper.eq("qiyebianhao", yingpinxinxi.getQiyebianhao());
    		QiyexinxiEntity qiyexinxi = qiyexinxiService.selectOne(wrapper);
    		if (qiyexinxi != null) {
    			yingpinxinxi.setFuzeren(qiyexinxi.getFuzeren());
    			yingpinxinxi.setLianxidianhua(qiyexinxi.getLianxidianhua());
    		}
    	}
    	
        yingpinxinxiService.insert(yingpinxinxi);
        return R.ok();
    }
    
    /**
     * 前端保存
     */
    @RequestMapping("/add")
    public R add(@RequestBody YingpinxinxiEntity yingpinxinxi, HttpServletRequest request){
    	yingpinxinxi.setId(new Date().getTime()+new Double(Math.floor(Math.random()*1000)).longValue());
    	//ValidatorUtils.validateEntity(yingpinxinxi);
    	
    	// 检查是否已经投递过该职位
    	EntityWrapper<YingpinxinxiEntity> checkWrapper = new EntityWrapper<YingpinxinxiEntity>();
    	checkWrapper.eq("yonghuming", yingpinxinxi.getYonghuming());
    	checkWrapper.eq("zhaopingangwei", yingpinxinxi.getZhaopingangwei());
    	checkWrapper.eq("qiyebianhao", yingpinxinxi.getQiyebianhao());
    	int count = yingpinxinxiService.selectCount(checkWrapper);
    	if (count > 0) {
    		return R.error("您已经投递过该职位，请勿重复投递");
    	}
    	
    	// 根据企业编号查询企业信息，填充负责人和联系电话
    	if (yingpinxinxi.getQiyebianhao() != null && !yingpinxinxi.getQiyebianhao().isEmpty()) {
    		EntityWrapper<QiyexinxiEntity> wrapper = new EntityWrapper<QiyexinxiEntity>();
    		wrapper.eq("qiyebianhao", yingpinxinxi.getQiyebianhao());
    		QiyexinxiEntity qiyexinxi = qiyexinxiService.selectOne(wrapper);
    		if (qiyexinxi != null) {
    			yingpinxinxi.setFuzeren(qiyexinxi.getFuzeren());
    			yingpinxinxi.setLianxidianhua(qiyexinxi.getLianxidianhua());
    		}
    	}
    	
        yingpinxinxiService.insert(yingpinxinxi);
        return R.ok();
    }

    /**
     * 修改
     */
    @RequestMapping("/update")
    public R update(@RequestBody YingpinxinxiEntity yingpinxinxi, HttpServletRequest request){
        //ValidatorUtils.validateEntity(yingpinxinxi);
        yingpinxinxiService.updateById(yingpinxinxi);//全部更新
        return R.ok();
    }
    

    /**
     * 删除
     */
    @RequestMapping("/delete")
    public R delete(@RequestBody Long[] ids){
        yingpinxinxiService.deleteBatchIds(Arrays.asList(ids));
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
		
		Wrapper<YingpinxinxiEntity> wrapper = new EntityWrapper<YingpinxinxiEntity>();
		if(map.get("remindstart")!=null) {
			wrapper.ge(columnName, map.get("remindstart"));
		}
		if(map.get("remindend")!=null) {
			wrapper.le(columnName, map.get("remindend"));
		}

		String tableName = request.getSession().getAttribute("tableName").toString();
		if(tableName.equals("companies")) {
			wrapper.eq("qiyebianhao", (String)request.getSession().getAttribute("username"));
		}
		if(tableName.equals("yonghu")) {
			wrapper.eq("yonghuming", (String)request.getSession().getAttribute("username"));
		}

		int count = yingpinxinxiService.selectCount(wrapper);
		return R.ok().put("count", count);
	}
	
	/**
	 * 修复应聘信息中的负责人和联系电话字段
	 */
	@IgnoreAuth
	@RequestMapping("/fixCompanyInfo")
	public R fixCompanyInfo() {
		try {
			// 查询所有应聘信息
			List<YingpinxinxiEntity> list = yingpinxinxiService.selectList(null);
			int fixedCount = 0;
			
			for (YingpinxinxiEntity yingpinxinxi : list) {
				// 如果负责人或联系电话为空，则从企业信息中查询并更新
				if ((yingpinxinxi.getFuzeren() == null || yingpinxinxi.getFuzeren().isEmpty() ||
					 yingpinxinxi.getLianxidianhua() == null || yingpinxinxi.getLianxidianhua().isEmpty()) &&
					yingpinxinxi.getQiyebianhao() != null && !yingpinxinxi.getQiyebianhao().isEmpty()) {
					
					EntityWrapper<QiyexinxiEntity> wrapper = new EntityWrapper<QiyexinxiEntity>();
					wrapper.eq("qiyebianhao", yingpinxinxi.getQiyebianhao());
					QiyexinxiEntity qiyexinxi = qiyexinxiService.selectOne(wrapper);
					
					if (qiyexinxi != null) {
						yingpinxinxi.setFuzeren(qiyexinxi.getFuzeren());
						yingpinxinxi.setLianxidianhua(qiyexinxi.getLianxidianhua());
						yingpinxinxiService.updateById(yingpinxinxi);
						fixedCount++;
					}
				}
			}
			
			return R.ok("成功修复 " + fixedCount + " 条应聘信息");
		} catch (Exception e) {
			e.printStackTrace();
			return R.error("修复失败：" + e.getMessage());
		}
	}

}
