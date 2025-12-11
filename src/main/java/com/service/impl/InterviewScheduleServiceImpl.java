package com.service.impl;

import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.List;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.baomidou.mybatisplus.plugins.Page;
import com.baomidou.mybatisplus.service.impl.ServiceImpl;
import com.utils.PageUtils;
import com.utils.Query;

import com.dao.InterviewScheduleDao;
import com.entity.InterviewScheduleEntity;
import com.service.InterviewScheduleService;
import com.entity.vo.InterviewScheduleVO;
import com.entity.view.InterviewScheduleView;

/**
 * 面试安排
 */
@Service("interviewScheduleService")
@SuppressWarnings({"unchecked", "rawtypes"})
public class InterviewScheduleServiceImpl extends ServiceImpl<InterviewScheduleDao, InterviewScheduleEntity> implements InterviewScheduleService {

    @Override
    public PageUtils queryPage(Map<String, Object> params) {
        Page<InterviewScheduleEntity> page = this.selectPage(
                new Query<InterviewScheduleEntity>(params).getPage(),
                new EntityWrapper<InterviewScheduleEntity>()
        );

        return new PageUtils(page);
    }
    
    @Override
	public PageUtils queryPage(Map<String, Object> params, Wrapper<InterviewScheduleEntity> wrapper) {
		System.out.println("InterviewScheduleService.queryPage - 参数: " + params);
		System.out.println("InterviewScheduleService.queryPage - Wrapper: " + wrapper.getSqlSegment());
		
		Page<InterviewScheduleEntity> page = this.selectPage(
			new Query<InterviewScheduleEntity>(params).getPage(),
			wrapper
		);
		
		System.out.println("InterviewScheduleService.queryPage - 查询结果: " + page.getRecords().size() + " 条记录");
		System.out.println("InterviewScheduleService.queryPage - 总记录数: " + page.getTotal());
		
		return new PageUtils(page);
 	}
    
    @Override
	public List<InterviewScheduleVO> selectListVO(Wrapper<InterviewScheduleEntity> wrapper) {
 		return baseMapper.selectListVO(wrapper);
	}
	
	@Override
	public InterviewScheduleVO selectVO(Wrapper<InterviewScheduleEntity> wrapper) {
 		return baseMapper.selectVO(wrapper);
	}
	
	@Override
	public List<InterviewScheduleView> selectListView(Wrapper<InterviewScheduleEntity> wrapper) {
		return baseMapper.selectListView(wrapper);
	}

	@Override
	public InterviewScheduleView selectView(Wrapper<InterviewScheduleEntity> wrapper) {
		return baseMapper.selectView(wrapper);
	}

}
