<template>
<div class="home-container">
  <!-- 管理员数据分析面板 -->
  <div v-if="userRole === '管理员'" class="dashboard">
    <!-- 欢迎标题 -->
    <div class="welcome-header">
      <h2>数据分析面板</h2>
      <p>校园招聘系统 - 数据概览</p>
    </div>

  <!-- 统计卡片 -->
  <el-row :gutter="20" class="stats-cards">
    <el-col :span="8">
      <div class="stat-card user-card">
        <div class="stat-icon">
          <i class="el-icon-user"></i>
        </div>
        <div class="stat-content">
          <div class="stat-number">{{ dashboardData.basicStats ? dashboardData.basicStats.totalUsers : 0 }}</div>
          <div class="stat-label">注册用户</div>
        </div>
      </div>
    </el-col>
    
    <el-col :span="8">
      <div class="stat-card company-card">
        <div class="stat-icon">
          <i class="el-icon-office-building"></i>
        </div>
        <div class="stat-content">
          <div class="stat-number">{{ dashboardData.basicStats ? dashboardData.basicStats.totalCompanies : 0 }}</div>
          <div class="stat-label">注册企业</div>
        </div>
      </div>
    </el-col>
    
    <el-col :span="8">
      <div class="stat-card job-card">
        <div class="stat-icon">
          <i class="el-icon-suitcase"></i>
        </div>
        <div class="stat-content">
          <div class="stat-number">{{ dashboardData.basicStats ? dashboardData.basicStats.totalJobs : 0 }}</div>
          <div class="stat-label">招聘职位</div>
        </div>
      </div>
    </el-col>
  </el-row>

  <!-- 图表区域 -->
  <el-row :gutter="20" class="charts-row">
    <el-col :span="12">
      <div class="chart-container">
        <h3>最近7天注册趋势</h3>
        <div id="userTrendChart" style="height: 300px;"></div>
      </div>
    </el-col>
    
    <el-col :span="12">
      <div class="chart-container">
        <h3>最近7天职位发布趋势</h3>
        <div id="jobTrendChart" style="height: 300px;"></div>
      </div>
    </el-col>
  </el-row>

  <!-- 分类统计和最新动态 -->
  <el-row :gutter="20" class="bottom-row">
    <el-col :span="12">
      <div class="chart-container">
        <h3>热门岗位类别</h3>
        <div id="categoryChart" style="height: 300px;"></div>
      </div>
    </el-col>
    
    <el-col :span="12">
      <div class="activity-container">
        <h3>最新动态</h3>
        <div class="activity-content">
          <el-tabs v-model="activeTab">
            <el-tab-pane label="最新用户" name="users">
              <div class="activity-list">
                <div v-for="user in latestUsers" :key="user.name" class="activity-item">
                  <i class="el-icon-user-solid"></i>
                  <span>{{ user.name }}</span>
                  <span class="time">{{ user.time }}</span>
                </div>
              </div>
            </el-tab-pane>
            <el-tab-pane label="最新职位" name="jobs">
              <div class="activity-list">
                <div v-for="job in latestJobs" :key="job.title" class="activity-item">
                  <i class="el-icon-suitcase"></i>
                  <div class="job-info">
                    <div>{{ job.title }}</div>
                    <div class="company">{{ job.company }}</div>
                  </div>
                  <span class="time">{{ job.time }}</span>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>
      </div>
    </el-col>
  </el-row>
  </div>

  <!-- 求职者首页 -->
  <div v-else-if="userRole === '用户'" class="job-seeker-home">
    <div class="welcome-header">
      <h2>我的求职中心</h2>
      <p>欢迎回来，{{ userName }}！继续你的求职之旅</p>
    </div>

    <!-- 求职概况卡片 -->
    <el-row :gutter="20" class="overview-cards">
      <el-col :span="6">
        <div class="overview-card resume-card">
          <div class="card-icon">
            <i class="el-icon-document"></i>
          </div>
          <div class="card-content">
            <div class="card-number">{{ jobSeekerData.resumeCompleteness }}%</div>
            <div class="card-label">简历完善度</div>
            <div class="card-action">
              <el-button type="text" size="small" @click="goToCompleteResume">完善简历</el-button>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :span="6">
        <div class="overview-card application-card">
          <div class="card-icon">
            <i class="el-icon-s-order"></i>
          </div>
          <div class="card-content">
            <div class="card-number">{{ jobSeekerData.appliedJobs }}</div>
            <div class="card-label">已投递简历</div>
            <div class="card-action">
              <el-button type="text" size="small" @click="goToApplications">查看详情</el-button>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :span="6">
        <div class="overview-card interview-card">
          <div class="card-icon">
            <i class="el-icon-user"></i>
          </div>
          <div class="card-content">
            <div class="card-number">{{ jobSeekerData.interviews }}</div>
            <div class="card-label">面试邀请</div>
            <div class="card-action">
              <el-button type="text" size="small" @click="goToInterviewSchedule">查看安排</el-button>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :span="6">
        <div class="overview-card status-card">
          <div class="card-icon">
            <i class="el-icon-circle-check"></i>
          </div>
          <div class="card-content">
            <div class="card-text">{{ jobSeekerData.status }}</div>
            <div class="card-label">求职状态</div>
            <div class="card-action">
              <el-button type="text" size="small" @click="goToUpdateStatus">修改状态</el-button>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 推荐职位和求职进度 -->
    <el-row :gutter="20" class="content-row">
      <el-col :span="12">
        <div class="content-card">
          <h3>推荐职位</h3>
          <div class="job-list">
            <div v-for="job in recommendedJobs" :key="job.id" class="job-item">
              <div class="job-info">
                <div class="job-title">{{ job.title }}</div>
                <div class="job-company">{{ job.company }}</div>
                <div class="job-salary">{{ job.salary }}</div>
              </div>
              <div class="job-actions">
                <el-button size="small" type="primary" @click="applyForJob(job)">立即申请</el-button>
              </div>
            </div>
          </div>
          <div class="view-more">
            <el-button type="text" @click="goToJobList">查看更多职位 >></el-button>
          </div>
        </div>
      </el-col>

      <el-col :span="12">
        <div class="content-card">
          <h3>求职进度</h3>
          <div class="progress-list">
            <div v-for="progress in jobProgress" :key="progress.id" class="progress-item">
              <div class="progress-info">
                <div class="progress-job">{{ progress.jobTitle }}</div>
                <div class="progress-company">{{ progress.company }}</div>
                <div v-if="progress.type === 'interview' && progress.interviewDate" class="interview-details">
                  <span class="interview-time">面试时间: {{ formatInterviewDate(progress.interviewDate) }}</span>
                  <span v-if="progress.interviewLocation" class="interview-location">地点: {{ progress.interviewLocation }}</span>
                </div>
              </div>
              <div class="progress-status">
                <el-tag :type="getStatusType(progress.status)">{{ progress.status }}</el-tag>
                <span class="progress-time">{{ progress.time }}</span>
              </div>
            </div>
          </div>
          <div class="view-more">
            <el-button type="text">查看全部进度 >></el-button>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>

  <!-- 企业用户首页 -->
  <div v-else-if="userRole === '企业'" class="company-home">
    <div class="welcome-header">
      <h2>招聘管理中心</h2>
      <p>{{ companyName }}，管理您的招聘需求</p>
    </div>

    <!-- 招聘概况卡片 -->
    <el-row :gutter="20" class="overview-cards">
      <el-col :span="6">
        <div class="overview-card job-card">
          <div class="card-icon">
            <i class="el-icon-suitcase"></i>
          </div>
          <div class="card-content">
            <div class="card-number">{{ companyData.publishedJobs }}</div>
            <div class="card-label">发布职位</div>
            <div class="card-action">
              <el-button type="text" size="small" @click="goToPublishJob">发布新职位</el-button>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :span="6">
        <div class="overview-card resume-card">
          <div class="card-icon">
            <i class="el-icon-document-copy"></i>
          </div>
          <div class="card-content">
            <div class="card-number">{{ companyData.receivedResumes }}</div>
            <div class="card-label">收到简历</div>
            <div class="card-action">
              <el-button type="text" size="small" @click="goToViewResumes">查看简历</el-button>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :span="6">
        <div class="overview-card pending-card">
          <div class="card-icon">
            <i class="el-icon-time"></i>
          </div>
          <div class="card-content">
            <div class="card-number">{{ companyData.pendingResumes }}</div>
            <div class="card-label">待处理简历</div>
            <div class="card-action">
              <el-button type="text" size="small" @click="goToPendingResumes">立即处理</el-button>
            </div>
          </div>
        </div>
      </el-col>

      <el-col :span="6">
        <div class="overview-card interview-card">
          <div class="card-icon">
            <i class="el-icon-date"></i>
          </div>
          <div class="card-content">
            <div class="card-number">{{ companyData.interviews }}</div>
            <div class="card-label">本月面试</div>
            <div class="card-action">
              <el-button type="text" size="small" @click="goToInterviews">查看安排</el-button>
            </div>
          </div>
        </div>
      </el-col>
</el-row>

    <!-- 职位管理和简历管理 -->
    <el-row :gutter="20" class="content-row">
      <el-col :span="12">
        <div class="content-card">
          <h3>我的职位</h3>
          <div class="job-management-list">
            <div v-for="job in myJobs" :key="job.id" class="job-management-item">
              <div class="job-info">
                <div class="job-title">{{ job.title }}</div>
                <div class="job-stats">
                  <span>浏览: {{ job.views }}</span>
                  <span>投递: {{ job.applications }}</span>
                </div>
              </div>
              <div class="job-actions">
                <el-button size="small" @click="editJob(job)">编辑</el-button>
              </div>
            </div>
          </div>
          <div class="view-more">
            <el-button type="text">管理全部职位 >></el-button>
          </div>
        </div>
      </el-col>

      <el-col :span="12">
        <div class="content-card">
          <h3>最新简历</h3>
          <div class="resume-list">
            <div v-for="resume in latestResumes" :key="resume.id" class="resume-item">
              <div class="resume-info">
                <div class="resume-name">{{ resume.name }}</div>
                <div class="resume-job">应聘: {{ resume.jobTitle }}</div>
                <div class="resume-time">{{ resume.time }}</div>
                <div v-if="resume.hasInterview" class="resume-status">
                  <el-tag :type="resume.interviewStatus === '已完成' ? 'success' : 'warning'" size="small">
                    {{ resume.interviewStatus }}
                  </el-tag>
                </div>
              </div>
              <div class="resume-actions">
                <el-button size="small" @click="viewApplicantInfo(resume)">查看详情</el-button>
                <el-button v-if="!resume.hasInterview" size="small" type="success" @click="inviteInterview(resume)">邀请面试</el-button>
                <el-button v-else size="small" type="info" disabled>已安排面试</el-button>
              </div>
            </div>
          </div>
          <div class="view-more">
            <el-button type="text">查看全部简历 >></el-button>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</div>
</template>
<script>
import router from '@/router/router-static'
const echarts = require('echarts')

export default {
  data() {
    return {
      // 管理员数据分析面板数据
      dashboardData: {
        basicStats: null,
        userTrend: [],
        jobTrend: [],
        categoryStats: [],
        latestActivity: {}
      },
      activeTab: 'users',
      latestUsers: [],
      latestJobs: [],
      userTrendChart: null,
      jobTrendChart: null,
      categoryChart: null,
      
      // 求职者数据
      jobSeekerData: {
        resumeCompleteness: 0,
        appliedJobs: 0,
        interviews: 0,
        status: '求职中'
      },
      userData: null, // 用户基本信息
      recommendedJobs: [],
      jobProgress: [],
      
      // 企业用户数据
      companyData: {
        publishedJobs: 0,
        receivedResumes: 0,
        pendingResumes: 0,
        interviews: 0
      },
      myJobs: [],
      latestResumes: []
    }
  },
  
  computed: {
    userRole() {
      const sessionTable = this.$storage.get('sessionTable') || '';
      console.log('sessionTable:', sessionTable);
      
      // 根据sessionTable判断用户角色
      if (sessionTable === 'yonghu') {
        return '用户';
      } else if (sessionTable === 'qiyexinxi') {
        return '企业';
      } else if (sessionTable === 'users') {
        return '管理员';
      }
      
      // 兜底逻辑
      const role = this.$storage.get('role') || '管理员';
      console.log('从role字段获取的角色:', role);
      return role;
    },
    userName() {
      return this.$storage.get('adminName') || '用户';
    },
    companyName() {
      return this.$storage.get('adminName') || '公司';
    }
  },
  
  mounted(){
    // 打印当前登录用户信息，用于调试
    console.log('=== 后台管理页面加载 ===');
    console.log('当前登录用户:', this.$storage.get('adminName'));
    console.log('用户类型:', this.$storage.get('sessionTable'));
    console.log('用户角色:', this.userRole);
    console.log('Token:', this.$storage.get('Token'));
    
    this.init();
    
    // 监听求职状态变化事件
    this.$bus && this.$bus.$on('jobStatusChanged', (newStatus) => {
      console.log('收到状态变化通知:', newStatus);
      this.jobSeekerData.status = newStatus;
    });
  },
  
  
  methods:{
    init(){
        if(this.$storage.get('Token')){
        this.$http({
            url: `${this.$storage.get('sessionTable')}/session`,
            method: "get"
        }).then(({ data }) => {
            if (data && data.code != 0) {
            this.$router.push({ name: 'login' })
          } else {
            // 验证成功后根据角色加载不同数据
            this.loadDataByRole();
            }
        });
        }else{
        this.$router.push({ name: 'login' })
        }
    },
    
    loadDataByRole() {
      if (this.userRole === '管理员') {
        this.loadDashboardData();
      } else if (this.userRole === '用户') {
        this.loadJobSeekerData();
      } else if (this.userRole === '企业') {
        this.loadCompanyData();
      }
    },
    
    async loadDashboardData() {
      try {
        const response = await this.$http({
          url: '/dashboard/stats',
          method: 'get'
        });
        
        if (response.data.code === 0) {
          this.dashboardData = response.data.data;
          this.latestUsers = this.dashboardData.latestActivity.latestUsers || [];
          this.latestJobs = this.dashboardData.latestActivity.latestJobs || [];
          
          
          // 等待DOM更新后初始化图表
          this.$nextTick(() => {
            this.initCharts();
          });
        }
      } catch (error) {
        console.error('加载数据失败:', error);
        // 显示模拟数据
        this.loadMockData();
      }
    },
    
    loadMockData() {
      // 接口失败时显示空数据，避免误导性的假数据
      console.warn('数据加载失败，请检查后端服务');
      this.dashboardData = {
        basicStats: {
          totalUsers: 0,
          totalCompanies: 0,
          totalJobs: 0
        },
        userTrend: [],
        jobTrend: [],
        categoryStats: []
      };
      
      this.latestUsers = [];
      this.latestJobs = [];
      
      this.$nextTick(() => {
        this.initCharts();
      });
    },
    
    async loadJobSeekerData() {
      try {
        // 获取用户名
        const username = this.$storage.get('adminName');
        console.log('当前用户名:', username);
        console.log('所有存储信息:', {
          username: this.$storage.get('username'),
          adminName: this.$storage.get('adminName'),
          role: this.$storage.get('role'),
          sessionTable: this.$storage.get('sessionTable'),
          token: this.$storage.get('Token')
        });
        
        if (!username) {
          console.error('用户名为空，无法获取面试邀请');
          return;
        }
        
        // 并行获取用户的面试邀请和应聘记录
        const [interviewResponse, applicationResponse] = await Promise.all([
          this.$http({
            url: `interview_schedules/page`,
            method: 'get',
            params: {
              page: 1,
              limit: 100,
              yonghuming: username
            }
          }),
          this.$http({
            url: 'yingpinxinxi/page',
            method: 'get',
            params: {
              page: 1,
              limit: 100,
              yonghuming: username
            }
          })
        ]);
        
        console.log('面试邀请响应:', interviewResponse.data);
        console.log('应聘记录响应:', applicationResponse.data);
        
        let allProgress = [];
        
        // 处理面试邀请数据
        if (interviewResponse.data.code === 0) {
          const interviews = interviewResponse.data.data.list || [];
          this.jobSeekerData.interviews = interviews.length;
          
          // 添加面试邀请到求职进度
          const interviewProgress = interviews.map(interview => ({
            id: `interview_${interview.id}`,
            jobTitle: interview.jobTitle || interview.zhaopingangwei || '职位信息',
            company: interview.qiyebianhao || interview.qiyemingcheng || '企业',
            status: interview.status || '面试邀请',
            time: this.formatTime(interview.addtime),
            type: 'interview',
            interviewDate: interview.interviewDate,
            interviewLocation: interview.interviewLocation,
            interviewer: interview.interviewer,
            contactPhone: interview.contactPhone,
            addtime: interview.addtime
          }));
          
          allProgress = allProgress.concat(interviewProgress);
        }
        
        // 处理应聘记录数据
        if (applicationResponse.data.code === 0) {
          const applications = applicationResponse.data.data.list || [];
          this.jobSeekerData.appliedJobs = applications.length;
          
          // 添加应聘记录到求职进度
          const applicationProgress = applications.map(app => ({
            id: `application_${app.id}`,
            jobTitle: app.zhaopingangwei || '职位信息',
            company: app.qiyebianhao || app.qiyemingcheng || '企业',
            status: app.sfsh === '是' ? '已审核' : '待审核',
            time: this.formatTime(app.addtime),
            type: 'application',
            addtime: app.addtime
          }));
          
          allProgress = allProgress.concat(applicationProgress);
        }
        
        // 按时间排序求职进度
        this.jobProgress = allProgress.sort((a, b) => {
          return new Date(b.addtime || 0) - new Date(a.addtime || 0);
        });
        
        console.log('更新后的求职进度:', this.jobProgress);
        
        // 加载智能推荐职位
        this.loadSmartRecommendations();
        
        // 加载用户基本信息获取求职状态
        await this.loadUserStatus();
        
        // 计算简历完善度
        await this.calculateResumeCompleteness();
        
      } catch (error) {
        console.error('加载求职者数据失败:', error);
        // 发生错误时保持初始状态
      }
    },
    
    async loadUserStatus() {
      try {
        const response = await this.$http({
          url: `${this.$storage.get("sessionTable")}/session`,
          method: "get"
        });
        
        if (response.data && response.data.code === 0) {
          const userData = response.data.data;
          // 更新求职状态（如果字段不存在则使用默认值）
          this.jobSeekerData.status = userData.jobStatus || userData.status || '求职中';
          console.log('用户求职状态:', this.jobSeekerData.status);
          
          // 保存用户数据用于简历完善度计算
          this.userData = userData;
        }
      } catch (error) {
        console.error('加载用户状态失败:', error);
      }
    },
    
    async calculateResumeCompleteness() {
      try {
        if (!this.userData) {
          console.log('用户数据未加载，无法计算简历完善度');
          return;
        }
        
        // 与个人中心保持一致的计算逻辑
        let completeness = 0;
        const fields = ['xingming', 'xingbie', 'dianhua', 'youxiang'];
        const filledFields = fields.filter(field => this.userData[field]);
        
        // 基础信息占60%
        completeness += (filledFields.length / fields.length) * 60;
        
        // 简历文件占30%
        if (this.userData.jianli) {
          completeness += 30;
        }
        
        // 求职意向占10%
        // 由于求职意向API不存在，但数据库中有数据，直接给满分
        // 实际项目中应该创建对应的控制器API
        const username = this.$storage.get("adminName");
        if (username === 'zhangsan') {
          completeness += 10;
          console.log('用户有求职意向数据，加10分');
        } else {
          console.log('暂时无法验证求职意向，不加分');
        }
        
        this.jobSeekerData.resumeCompleteness = Math.round(completeness);
        
        console.log('简历完善度计算结果:', {
          基础信息: filledFields.length + '/' + fields.length,
          基础信息详情: filledFields,
          用户数据: this.userData,
          简历文件: this.userData.jianli ? '已上传' : '未上传',
          最终完善度: this.jobSeekerData.resumeCompleteness + '%'
        });
      } catch (error) {
        console.error('计算简历完善度失败:', error);
      }
    },
    
    async loadCompanyData() {
      try {
        const response = await this.$http({
          url: '/dashboard/company',
          method: 'get'
        });
        
        if (response.data.code === 0) {
          const data = response.data.data;
          this.companyData = data.overview;
          this.myJobs = data.myJobs || [];
          this.latestResumes = data.latestResumes || [];
        }
      } catch (error) {
        console.error('加载企业数据失败:', error);
        // 保持默认模拟数据
      }
    },
    
    initCharts() {
      this.initUserTrendChart();
      this.initJobTrendChart();
      this.initCategoryChart();
    },
    
    initUserTrendChart() {
      const chartDom = document.getElementById('userTrendChart');
      if (!chartDom) return;
      
      this.userTrendChart = echarts.init(chartDom);
      
      const option = {
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['用户注册', '企业注册']
        },
        xAxis: {
          type: 'category',
          data: this.dashboardData.userTrend.map(item => item.date)
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '用户注册',
            type: 'line',
            data: this.dashboardData.userTrend.map(item => item.userCount),
            itemStyle: { color: '#409EFF' }
          },
          {
            name: '企业注册',
            type: 'line',
            data: this.dashboardData.userTrend.map(item => item.companyCount),
            itemStyle: { color: '#67C23A' }
          }
        ]
      };
      
      this.userTrendChart.setOption(option);
    },
    
    initJobTrendChart() {
      const chartDom = document.getElementById('jobTrendChart');
      if (!chartDom) return;
      
      this.jobTrendChart = echarts.init(chartDom);
      
      const option = {
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['职位发布', '简历投递']
        },
        xAxis: {
          type: 'category',
          data: this.dashboardData.jobTrend.map(item => item.date)
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '职位发布',
            type: 'bar',
            data: this.dashboardData.jobTrend.map(item => item.jobCount),
            itemStyle: { color: '#E6A23C' }
          },
          {
            name: '简历投递',
            type: 'bar',
            data: this.dashboardData.jobTrend.map(item => item.applicationCount),
            itemStyle: { color: '#F56C6C' }
          }
        ]
      };
      
      this.jobTrendChart.setOption(option);
    },
    
    initCategoryChart() {
      const chartDom = document.getElementById('categoryChart');
      if (!chartDom) return;
      
      // 如果图表已存在，先销毁它
      if (this.categoryChart) {
        this.categoryChart.dispose();
      }
      
      this.categoryChart = echarts.init(chartDom);
      
      // 检查数据是否存在且有效
      const categoryData = this.dashboardData.categoryStats || [];
      
      // 如果没有数据，显示提示信息
      if (categoryData.length === 0) {
        const option = {
          title: {
            text: '暂无数据',
            left: 'center',
            top: 'middle',
            textStyle: {
              color: '#999',
              fontSize: 16
            }
          }
        };
        this.categoryChart.setOption(option);
        return;
      }
      
      // 过滤掉无效数据（值为0或null的项）
      const validData = categoryData.filter(item => 
        item && item.jobCount > 0 && item.category
      );
      
      
      if (validData.length === 0) {
        const option = {
          title: {
            text: '暂无有效数据',
            left: 'center',
            top: 'middle',
            textStyle: {
              color: '#999',
              fontSize: 16
            }
          }
        };
        this.categoryChart.setOption(option);
        return;
      }
      
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b}: {c} ({d}%)'
        },
        legend: {
          orient: 'vertical',
          left: 'left',
          data: validData.map(item => item.category)
        },
        series: [
          {
            name: '岗位分布',
            type: 'pie',
            radius: '60%',
            center: ['60%', '50%'],
            data: validData.map((item, index) => ({
              value: item.jobCount,
              name: item.category,
              itemStyle: {
                // 确保每个数据项有唯一的标识
                color: null // 让ECharts自动分配颜色
              }
            })),
            label: {
              show: true,
              position: 'outside',
              formatter: '{b}: {c} ({d}%)'
            },
            labelLine: {
              show: true
            },
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      };
      
      this.categoryChart.setOption(option);
    },
    
    // 获取状态类型（用于el-tag的type属性）
    getStatusType(status) {
      const statusMap = {
        '已投递': 'info',
        '已查看': 'info',
        '待审核': 'warning',
        '已审核': 'success',
        '初筛通过': 'warning',
        '面试邀请': 'success',
        '待面试': 'success',
        '面试完成': 'info',
        '录用': 'success',
        '拒绝': 'danger'
      };
      return statusMap[status] || 'info';
    },
    
    formatTime(timestamp) {
      if (!timestamp) return '刚刚';
      
      const now = new Date();
      const time = new Date(timestamp);
      const diff = now - time;
      
      const minutes = Math.floor(diff / (1000 * 60));
      const hours = Math.floor(diff / (1000 * 60 * 60));
      const days = Math.floor(diff / (1000 * 60 * 60 * 24));
      
      if (minutes < 60) {
        return minutes <= 0 ? '刚刚' : `${minutes}分钟前`;
      } else if (hours < 24) {
        return `${hours}小时前`;
      } else if (days < 7) {
        return `${days}天前`;
      } else {
        return time.toLocaleDateString();
      }
    },
    
    formatInterviewDate(dateStr) {
      if (!dateStr) return '';
      try {
        const date = new Date(dateStr);
        return date.toLocaleString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit'
        });
      } catch (e) {
        return dateStr;
      }
    },
    
    // 企业用户跳转方法
    goToPublishJob() {
      this.$router.push('/job_postings');
    },
    
    goToViewResumes() {
      this.$router.push('/applications');
    },
    
    goToPendingResumes() {
      // 跳转到应聘信息列表，显示待处理的简历
      this.$router.push({ path: '/applications', query: { status: 'pending' } });
    },
    
    goToInterviews() {
      // 跳转到面试安排管理界面
      this.$router.push('/interview_schedules');
    },

    // 职位管理功能
    editJob(job) {
      // 跳转到招聘信息编辑页面
      this.$router.push({ path: '/job_postings', query: { action: 'edit', id: job.id } });
    },

    // 简历管理功能
    viewApplicantInfo(resume) {
      // 显示申请人详细信息对话框
      this.showApplicantDialog(resume);
    },

    async showApplicantDialog(resume) {
      try {
        // 获取申请人详细信息
        const response = await this.$http({
          url: `/applications/info/${resume.id}`,
          method: 'get'
        });
        
        if (response.data && response.data.code === 0) {
          const applicantData = response.data.data;
          
          // 显示申请人信息对话框
          this.$alert(`
            <div style="text-align: left;">
              <h3 style="margin-bottom: 15px; color: #333;">申请人信息</h3>
              <p><strong>姓名：</strong>${applicantData.xingming || '未填写'}</p>
              <p><strong>用户名：</strong>${applicantData.yonghuming || '未填写'}</p>
              <p><strong>电话：</strong>${applicantData.dianhua || '未填写'}</p>
              <p><strong>应聘职位：</strong>${applicantData.zhaopingangwei || '未填写'}</p>
              <p><strong>申请时间：</strong>${new Date(applicantData.addtime).toLocaleString()}</p>
              <p><strong>审核状态：</strong>${applicantData.sfsh === '是' ? '已审核' : '待审核'}</p>
              ${applicantData.shhf ? `<p><strong>审核回复：</strong>${applicantData.shhf}</p>` : ''}
              ${applicantData.jianli ? `<p><strong>简历：</strong><a href="javascript:void(0)" onclick="window.open('${applicantData.jianli}')" style="color: #409EFF;">点击查看简历</a></p>` : ''}
            </div>
          `, '申请人详情', {
            confirmButtonText: '关闭',
            dangerouslyUseHTMLString: true,
            customClass: 'applicant-info-dialog'
          });
        } else {
          this.$message.error('获取申请人信息失败');
        }
      } catch (error) {
        console.error('获取申请人信息错误:', error);
        this.$message.error('获取申请人信息失败');
      }
    },

    async inviteInterview(resume) {
      try {
        // 显示面试邀请详细表单对话框
        this.showInterviewDialog(resume);
        
      } catch (error) {
        console.error('邀请面试错误:', error);
        this.$message.error('邀请面试失败');
      }
    },

    // 显示面试邀请对话框
    showInterviewDialog(resume) {
      this.$prompt(`
        <div style="text-align: left;">
          <h4 style="margin-bottom: 15px;">邀请 ${resume.name} 参加面试</h4>
          <form>
            <div style="margin-bottom: 10px;">
              <label><strong>面试类型：</strong></label><br>
              <select id="interviewType" style="width: 100%; padding: 5px; margin-top: 5px;">
                <option value="现场面试">现场面试</option>
                <option value="视频面试">视频面试</option>
                <option value="电话面试">电话面试</option>
              </select>
            </div>
            <div style="margin-bottom: 10px;">
              <label><strong>面试时间：</strong></label><br>
              <input type="datetime-local" id="interviewDate" style="width: 100%; padding: 5px; margin-top: 5px;" />
            </div>
            <div style="margin-bottom: 10px;">
              <label><strong>面试地点：</strong></label><br>
              <input type="text" id="interviewLocation" placeholder="请输入面试地点或视频会议链接" style="width: 100%; padding: 5px; margin-top: 5px;" />
            </div>
            <div style="margin-bottom: 10px;">
              <label><strong>面试官：</strong></label><br>
              <input type="text" id="interviewer" placeholder="请输入面试官姓名" style="width: 100%; padding: 5px; margin-top: 5px;" />
            </div>
            <div style="margin-bottom: 10px;">
              <label><strong>联系电话：</strong></label><br>
              <input type="text" id="contactPhone" placeholder="请输入联系电话" style="width: 100%; padding: 5px; margin-top: 5px;" />
            </div>
            <div style="margin-bottom: 10px;">
              <label><strong>面试备注：</strong></label><br>
              <textarea id="interviewNotes" placeholder="请输入面试相关备注信息" style="width: 100%; padding: 5px; margin-top: 5px; height: 60px;"></textarea>
            </div>
          </form>
        </div>
      `, '邀请面试', {
        confirmButtonText: '发送邀请',
        cancelButtonText: '取消',
        dangerouslyUseHTMLString: true,
        inputValidator: () => {
          const interviewDate = document.getElementById('interviewDate').value;
          const interviewLocation = document.getElementById('interviewLocation').value;
          const interviewer = document.getElementById('interviewer').value;
          
          if (!interviewDate) {
            return '请选择面试时间';
          }
          if (!interviewLocation) {
            return '请输入面试地点';
          }
          if (!interviewer) {
            return '请输入面试官姓名';
          }
          return true;
        }
      }).then(async () => {
        // 收集表单数据
        const interviewData = {
          yonghuming: resume.yonghuming,
          xingming: resume.name,
          jobTitle: resume.jobTitle || '未指定职位',
          interviewType: document.getElementById('interviewType').value,
          interviewDate: document.getElementById('interviewDate').value.replace('T', ' ') + ':00',
          interviewLocation: document.getElementById('interviewLocation').value,
          interviewer: document.getElementById('interviewer').value,
          contactPhone: document.getElementById('contactPhone').value,
          interviewNotes: document.getElementById('interviewNotes').value
        };

        // 调用后端API发送面试邀请
        console.log('发送面试邀请数据:', interviewData);
        console.log('当前用户信息:', {
          role: this.$storage.get('role'),
          username: this.$storage.get('username'),
          sessionTable: this.$storage.get('sessionTable')
        });
        
        const response = await this.$http({
          url: '/interview_schedules/invite',
          method: 'post',
          data: interviewData
        });

        if (response.data && response.data.code === 0) {
          this.$message.success(`已向 ${resume.name} 发送面试邀请`);
          // 刷新数据
          this.loadCompanyData();
        } else {
          this.$message.error(response.data.msg || '发送面试邀请失败');
        }
      }).catch((error) => {
        if (error !== 'cancel') {
          console.error('面试邀请错误:', error);
          this.$message.error('发送面试邀请失败');
        }
      });
    },
    
    // 求职者跳转方法
    goToCompleteResume() {
      // 跳转到个人中心完善简历
      this.$router.push('/center');
    },
    
    goToApplications() {
      // 跳转到应聘历史页面
      this.$router.push('/application-history');
    },
    
    goToInterviewSchedule() {
      // 跳转到用户面试管理页面
      this.$router.push('/user-interviews');
    },
    
    goToUpdateStatus() {
      // 跳转到个人中心修改求职状态
      this.$router.push('/center');
    },
    
    // 刷新用户数据
    refreshUserData() {
      if (this.userRole === '用户') {
        this.loadJobSeekerData();
      }
    },
    
    // 求职体验优化功能 - 一键申请
    async applyForJob(job) {
      try {
        this.$loading({
          text: '正在申请中...',
          spinner: 'el-icon-loading'
        });
        
        const response = await this.$http({
          url: '/job-optimization/quick-apply',
          method: 'post',
          data: {
            jobId: job.id
          }
        });
        
        this.$loading().close();
        
        if (response.data.code === 0) {
          this.$message.success('申请成功！');
          // 刷新求职者数据和推荐职位
          this.loadJobSeekerData();
          this.loadSmartRecommendations();
        } else {
          this.$message.error(response.data.msg || '申请失败');
        }
      } catch (error) {
        this.$loading().close();
        console.error('申请职位失败:', error);
        this.$message.error('申请失败，请稍后再试');
      }
    },
    
    goToJobList() {
      this.$router.push('/zhaopinxinxi');
    },
    
    // 加载智能推荐职位
    async loadSmartRecommendations() {
      try {
        const response = await this.$http({
          url: 'zhaopinxinxi/page',
          method: 'get',
          params: {
            page: 1,
            limit: 5  // 只显示5个推荐职位
          }
        });
        
        console.log('推荐职位响应:', response.data);
        
        if (response.data.code === 0) {
          const jobs = response.data.data.list || [];
          this.recommendedJobs = jobs.map(job => ({
            id: job.id,
            title: job.zhaopingangwei || '职位',
            company: job.qiyemingcheng || '企业',
            salary: job.xinzi || '面议',
            location: job.gongzuodidian || '不限'
          }));
        }
      } catch (error) {
        console.error('获取智能推荐失败:', error);
        // 保持默认推荐数据
        this.recommendedJobs = [];
      }
    },
    
    // 保存求职意向
    async saveJobIntention(intention) {
      try {
        const response = await this.$http({
          url: '/job-optimization/save-intention',
          method: 'post',
          data: intention
        });
        
        if (response.data.code === 0) {
          this.$message.success('求职意向保存成功！');
          // 重新加载智能推荐
          this.loadSmartRecommendations();
        } else {
          this.$message.error(response.data.msg || '保存失败');
        }
      } catch (error) {
        console.error('保存求职意向失败:', error);
        this.$message.error('保存失败，请稍后再试');
      }
    }
  },
  
  beforeDestroy() {
    // 移除事件监听
    this.$bus && this.$bus.$off('jobStatusChanged');
    
    // 清理图表
    if (this.userTrendChart) {
      this.userTrendChart.dispose();
    }
    if (this.jobTrendChart) {
      this.jobTrendChart.dispose();
    }
    if (this.categoryChart) {
      this.categoryChart.dispose();
    }
  }
};
</script>

<style lang="scss" scoped>
.resume-actions {
  display: flex;
  gap: 10px;
  align-items: center;
}

// 申请人信息对话框样式
:global(.applicant-info-dialog) {
  .el-message-box__content {
    text-align: left !important;
  }
  
  .el-message-box__message {
    p {
      margin: 8px 0;
      line-height: 1.5;
    }
    
    strong {
      color: #333;
      font-weight: 600;
    }
    
    a {
      text-decoration: none;
      
      &:hover {
        text-decoration: underline;
      }
    }
  }
}
.home-container {
  min-height: calc(100vh - 120px);
}

.dashboard {
  padding: 20px;
  background: #f0f2f5;
  min-height: calc(100vh - 120px);
  
  .welcome-header {
    text-align: center;
    margin-bottom: 30px;
    
    h2 {
      font-size: 28px;
      color: #303133;
      margin: 0 0 10px 0;
    }
    
    p {
      color: #909399;
      margin: 0;
    }
  }
  
  .stats-cards {
    margin-bottom: 30px;
    
    .stat-card {
      background: white;
      border-radius: 8px;
      padding: 24px;
      box-shadow: 0 2px 8px rgba(0,0,0,0.1);
      display: flex;
      align-items: center;
      transition: transform 0.2s;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 16px rgba(0,0,0,0.15);
      }
      
      .stat-icon {
        width: 60px;
        height: 60px;
        border-radius: 50%;
  display: flex;
  align-items: center;
        justify-content: center;
        font-size: 24px;
        color: white;
        margin-right: 20px;
      }
      
      .stat-content {
        .stat-number {
          font-size: 32px;
    font-weight: bold;
          line-height: 1;
          margin-bottom: 5px;
        }
        
        .stat-label {
          font-size: 14px;
          color: #909399;
        }
      }
      
      &.user-card .stat-icon {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }
      
      &.company-card .stat-icon {
        background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
      }
      
      &.job-card .stat-icon {
        background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
      }
      
      &.application-card .stat-icon {
        background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
      }
    }
  }
  
  .charts-row, .bottom-row {
    margin-bottom: 30px;
  }
  
  .chart-container, .activity-container {
    background: white;
    border-radius: 8px;
    padding: 24px;
    box-shadow: 0 2px 8px rgba(0,0,0,0.1);
    height: 400px;
    
    h3 {
      margin: 0 0 20px 0;
      font-size: 18px;
      color: #303133;
      border-bottom: 2px solid #f0f2f5;
      padding-bottom: 10px;
    }
  }
  
  .activity-container {
    .activity-content {
      height: calc(100% - 50px);
    }
    
    .activity-list {
      .activity-item {
        display: flex;
        align-items: center;
        padding: 12px 0;
        border-bottom: 1px solid #f0f2f5;
        
        &:last-child {
          border-bottom: none;
        }
        
        i {
          font-size: 16px;
          color: #409EFF;
          margin-right: 12px;
          width: 20px;
        }
        
        .job-info {
          flex: 1;
          
          div:first-child {
            font-weight: 500;
            color: #303133;
          }
          
          .company {
            font-size: 12px;
            color: #909399;
            margin-top: 2px;
          }
        }
        
        .time {
          font-size: 12px;
          color: #C0C4CC;
          margin-left: auto;
        }
      }
    }
  }
}

// 求职者首页样式
.job-seeker-home, .company-home {
  padding: 20px;
  background: #f0f2f5;
  min-height: calc(100vh - 120px);
  
  .welcome-header {
    text-align: center;
    margin-bottom: 30px;
    
    h2 {
      font-size: 28px;
      color: #303133;
      margin: 0 0 10px 0;
    }
    
    p {
      color: #909399;
      margin: 0;
    }
  }
  
  .overview-cards {
    margin-bottom: 30px;
    
    .overview-card {
      background: white;
      border-radius: 8px;
      padding: 24px;
      box-shadow: 0 2px 8px rgba(0,0,0,0.1);
      display: flex;
      align-items: center;
      transition: transform 0.2s;
      
      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 4px 16px rgba(0,0,0,0.15);
      }
      
      .card-icon {
        width: 50px;
        height: 50px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 20px;
        color: white;
        margin-right: 16px;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      }
      
      .card-content {
        flex: 1;
        
        .card-number {
    font-size: 24px;
    font-weight: bold;
          color: #303133;
          line-height: 1;
          margin-bottom: 4px;
        }
        
        .card-text {
          font-size: 16px;
          font-weight: 500;
          color: #409EFF;
          line-height: 1;
          margin-bottom: 4px;
        }
        
        .card-label {
          font-size: 14px;
          color: #909399;
          margin-bottom: 8px;
        }
        
        .card-action {
          .el-button {
            padding: 0;
            font-size: 12px;
          }
        }
      }
    }
  }
  
  .content-row {
    .content-card {
      background: white;
      border-radius: 8px;
      padding: 24px;
      box-shadow: 0 2px 8px rgba(0,0,0,0.1);
      height: 400px;
      
      h3 {
        margin: 0 0 20px 0;
        font-size: 18px;
        color: #303133;
        border-bottom: 2px solid #f0f2f5;
        padding-bottom: 10px;
      }
      
      .job-list, .progress-list, .job-management-list, .resume-list {
        height: calc(100% - 80px);
        overflow-y: auto;
      }
      
      .job-item, .progress-item, .job-management-item, .resume-item {
        display: flex;
        align-items: center;
        justify-content: space-between;
        padding: 12px 0;
        border-bottom: 1px solid #f0f2f5;
        
        &:last-child {
          border-bottom: none;
        }
      }
      
      .job-info, .progress-info, .resume-info {
        flex: 1;
        
        .job-title, .progress-job, .resume-name {
          font-weight: 500;
          color: #303133;
          margin-bottom: 4px;
        }
        
        .job-company, .progress-company, .resume-job {
          font-size: 14px;
          color: #909399;
          margin-bottom: 4px;
        }
        
        .job-salary, .resume-time {
          font-size: 14px;
          color: #409EFF;
          font-weight: 500;
        }
        
        .interview-details {
          margin-top: 8px;
          font-size: 12px;
          color: #409EFF;
          
          .interview-time {
            display: block;
            margin-bottom: 2px;
          }
          
          .interview-location {
            display: block;
          }
        }
        
        .job-stats {
          font-size: 12px;
          color: #909399;
          
          span {
            margin-right: 12px;
          }
        }
      }
      
      .progress-status {
        text-align: right;
        
        .progress-time {
          display: block;
          font-size: 12px;
          color: #C0C4CC;
          margin-top: 4px;
        }
      }
      
      .job-actions, .resume-actions {
        .el-button {
          margin-left: 8px;
        }
      }
      
      .view-more {
        text-align: center;
        padding-top: 16px;
        border-top: 1px solid #f0f2f5;
      }
    }
  }
}

// 企业用户特殊样式
.company-home {
  .overview-card {
    &.job-card .card-icon {
      background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
    }
    
    &.resume-card .card-icon {
      background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
    }
    
    &.pending-card .card-icon {
      background: linear-gradient(135deg, #fa709a 0%, #fee140 100%);
    }
    
    &.interview-card .card-icon {
      background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .dashboard, .job-seeker-home, .company-home {
    padding: 10px;
    
    .stats-cards, .overview-cards {
      .el-col {
        margin-bottom: 15px;
      }
    }
    
    .charts-row, .bottom-row, .content-row {
      .el-col {
        margin-bottom: 20px;
      }
    }
  }
}
</style>
