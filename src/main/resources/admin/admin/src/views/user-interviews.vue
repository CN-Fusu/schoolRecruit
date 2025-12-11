<template>
  <div class="user-interviews">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>我的面试安排</h2>
      <p>查看和管理您收到的所有面试邀请</p>
    </div>

    <!-- 筛选条件 -->
    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="企业名称">
          <el-input 
            v-model="searchForm.qiyebianhao" 
            placeholder="请输入企业名称" 
            clearable
            style="width: 200px;">
          </el-input>
        </el-form-item>
        <el-form-item label="职位名称">
          <el-input 
            v-model="searchForm.jobTitle" 
            placeholder="请输入职位名称" 
            clearable
            style="width: 200px;">
          </el-input>
        </el-form-item>
        <el-form-item label="面试状态">
          <el-select 
            v-model="searchForm.status" 
            placeholder="请选择状态" 
            clearable
            style="width: 150px;">
            <el-option label="全部" value=""></el-option>
            <el-option label="待面试" value="待面试"></el-option>
            <el-option label="面试完成" value="面试完成"></el-option>
            <el-option label="已录用" value="已录用"></el-option>
            <el-option label="未通过" value="未通过"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search()" icon="el-icon-search">搜索</el-button>
          <el-button @click="resetSearch()" icon="el-icon-refresh">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 统计信息 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ totalInterviews }}</div>
            <div class="stat-label">总面试数</div>
          </div>
          <i class="el-icon-date stat-icon"></i>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ pendingInterviews }}</div>
            <div class="stat-label">待面试</div>
          </div>
          <i class="el-icon-time stat-icon"></i>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ completedInterviews }}</div>
            <div class="stat-label">已完成</div>
          </div>
          <i class="el-icon-success stat-icon"></i>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ upcomingInterviews }}</div>
            <div class="stat-label">即将到来</div>
          </div>
          <i class="el-icon-bell stat-icon"></i>
        </el-card>
      </el-col>
    </el-row>

    <!-- 面试列表 -->
    <el-card class="list-card" shadow="never">
      <div slot="header" class="card-header">
        <span>面试邀请</span>
        <div class="header-actions">
          <el-button 
            type="primary" 
            size="small" 
            @click="refreshData"
            icon="el-icon-refresh">
            刷新
          </el-button>
        </div>
      </div>

      <div v-loading="dataListLoading" class="interview-list">
        <div v-if="dataList.length === 0" class="empty-state">
          <i class="el-icon-date"></i>
          <p>暂无面试邀请</p>
          <el-button type="primary" @click="goToJobList">去投递简历</el-button>
        </div>

        <div v-else class="interview-items">
          <div 
            v-for="item in dataList" 
            :key="item.id" 
            class="interview-item"
            :class="getItemClass(item)">
            
            <div class="item-header">
              <div class="job-info">
                <h3 class="job-title">{{ item.jobTitle || '职位名称' }}</h3>
                <p class="company-name">{{ item.qiyebianhao || '企业名称' }}</p>
              </div>
              <div class="status-info">
                <el-tag 
                  :type="getStatusType(item.status)" 
                  size="medium">
                  {{ item.status || '待面试' }}
                </el-tag>
                <div v-if="isUpcoming(item)" class="urgent-badge">
                  <i class="el-icon-warning"></i>
                  即将开始
                </div>
              </div>
            </div>

            <div class="item-content">
              <div class="interview-details">
                <div class="detail-row">
                  <div class="detail-item">
                    <i class="el-icon-time"></i>
                    <label>面试时间：</label>
                    <span class="time-info">{{ formatInterviewDate(item.interviewDate) }}</span>
                  </div>
                  <div class="detail-item">
                    <i class="el-icon-video-camera"></i>
                    <label>面试方式：</label>
                    <span>{{ item.interviewType || '现场面试' }}</span>
                  </div>
                </div>
                
                <div class="detail-row">
                  <div class="detail-item">
                    <i class="el-icon-location"></i>
                    <label>面试地点：</label>
                    <span>{{ item.interviewLocation || '待确定' }}</span>
                  </div>
                  <div class="detail-item">
                    <i class="el-icon-user"></i>
                    <label>面试官：</label>
                    <span>{{ item.interviewer || '待确定' }}</span>
                  </div>
                </div>
                
                <div v-if="item.contactPhone" class="detail-row">
                  <div class="detail-item">
                    <i class="el-icon-phone"></i>
                    <label>联系电话：</label>
                    <span>{{ item.contactPhone }}</span>
                  </div>
                </div>

                <div v-if="item.interviewNotes" class="notes-section">
                  <label><i class="el-icon-document"></i> 面试备注：</label>
                  <p class="notes-content">{{ item.interviewNotes }}</p>
                </div>
              </div>
            </div>

            <div class="item-actions">
              <!-- 待面试状态的按钮 -->
              <el-button 
                v-if="item.status === '待面试'"
                type="success" 
                size="small" 
                @click="confirmInterview(item)"
                icon="el-icon-check">
                确认参加
              </el-button>
              <el-button 
                v-if="item.status === '待面试'"
                type="warning" 
                size="small" 
                @click="rescheduleInterview(item)"
                icon="el-icon-edit">
                申请改期
              </el-button>
              <el-button 
                v-if="item.status === '待面试'"
                type="danger" 
                size="small" 
                @click="declineInterview(item)"
                icon="el-icon-close">
                拒绝面试
              </el-button>
              
              <!-- 已确认状态的按钮 -->
              <el-button 
                v-if="item.status === '已确认'"
                type="info" 
                size="small" 
                disabled
                icon="el-icon-success">
                已确认参加
              </el-button>
              <el-button 
                v-if="item.status === '已确认'"
                type="warning" 
                size="small" 
                @click="rescheduleInterview(item)"
                icon="el-icon-edit">
                申请改期
              </el-button>
              
              <!-- 通用按钮 -->
              <el-button 
                type="text" 
                size="small" 
                @click="viewJobDetail(item)"
                icon="el-icon-view">
                查看职位
              </el-button>
              <el-button 
                type="text" 
                size="small" 
                @click="contactCompany(item)"
                icon="el-icon-phone">
                联系企业
              </el-button>
            </div>
          </div>
        </div>

        <!-- 分页 -->
        <div class="pagination-wrapper">
          <el-pagination
            @size-change="sizeChangeHandler"
            @current-change="currentChangeHandler"
            :current-page="pageIndex"
            :page-sizes="[10, 20, 50]"
            :page-size="pageSize"
            :total="totalPage"
            layout="total, sizes, prev, pager, next, jumper">
          </el-pagination>
        </div>
      </div>
    </el-card>

    <!-- 职位详情弹窗 -->
    <el-dialog 
      title="职位详情" 
      :visible.sync="jobDetailVisible" 
      width="600px"
      :close-on-click-modal="false">
      <div class="job-detail-content" v-if="selectedJob">
        <div class="job-header">
          <h3>{{ selectedJob.zhiweiname }}</h3>
          <p class="company-name">{{ selectedJob.qiyebianhao }}</p>
        </div>
        
        <div class="job-info">
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="info-item">
                <span class="label">薪资待遇：</span>
                <span class="value">{{ selectedJob.xinzi || '面议' }}</span>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="info-item">
                <span class="label">工作地点：</span>
                <span class="value">{{ selectedJob.gongzuodidian || '不限' }}</span>
              </div>
            </el-col>
          </el-row>
          
          <el-row :gutter="20">
            <el-col :span="12">
              <div class="info-item">
                <span class="label">学历要求：</span>
                <span class="value">{{ selectedJob.xueli || '不限' }}</span>
              </div>
            </el-col>
            <el-col :span="12">
              <div class="info-item">
                <span class="label">工作年限：</span>
                <span class="value">{{ selectedJob.gongzuonianxian || '不限' }}</span>
              </div>
            </el-col>
          </el-row>
          
          <div class="info-item full-width">
            <span class="label">职位描述：</span>
            <div class="description">
              {{ selectedJob.zhiweimiaoshu || '暂无描述' }}
            </div>
          </div>
          
          <div class="info-item">
            <span class="label">发布时间：</span>
            <span class="value">{{ formatDate(selectedJob.addtime) }}</span>
          </div>
        </div>
      </div>
      
      <div slot="footer" class="dialog-footer">
        <el-button @click="jobDetailVisible = false">关闭</el-button>
        <el-button type="primary" @click="contactCompanyFromDialog">联系企业</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      // 搜索表单
      searchForm: {
        qiyebianhao: '',
        jobTitle: '',
        status: ''
      },
      
      // 列表数据
      dataList: [],
      dataListLoading: false,
      pageIndex: 1,
      pageSize: 10,
      totalPage: 0,
      
      // 职位详情弹窗
      jobDetailVisible: false,
      selectedJob: {},
      
      // 统计数据
      totalInterviews: 0,
      pendingInterviews: 0,
      completedInterviews: 0,
      upcomingInterviews: 0
    };
  },
  
  mounted() {
    this.init();
  },
  
  methods: {
    init() {
      this.getDataList();
      this.getStatistics();
    },
    
    async getDataList() {
      this.dataListLoading = true;
      try {
        const username = this.$storage.get('adminName');
        
        const response = await this.$http({
          url: `/interview_schedules/user/${username}`,
          method: 'get'
        });
        
        if (response.data && response.data.code === 0) {
          let allData = response.data.data || [];
          
          // 应用筛选条件
          if (this.searchForm.qiyebianhao) {
            allData = allData.filter(item => 
              item.qiyebianhao && item.qiyebianhao.includes(this.searchForm.qiyebianhao)
            );
          }
          if (this.searchForm.jobTitle) {
            allData = allData.filter(item => 
              item.jobTitle && item.jobTitle.includes(this.searchForm.jobTitle)
            );
          }
          if (this.searchForm.status) {
            allData = allData.filter(item => item.status === this.searchForm.status);
          }
          
          // 分页处理
          this.totalPage = allData.length;
          const startIndex = (this.pageIndex - 1) * this.pageSize;
          const endIndex = startIndex + this.pageSize;
          this.dataList = allData.slice(startIndex, endIndex);
          
        } else {
          this.$message.error('获取面试安排失败');
        }
      } catch (error) {
        console.error('获取面试安排失败:', error);
        this.$message.error('获取面试安排失败');
      } finally {
        this.dataListLoading = false;
      }
    },
    
    async getStatistics() {
      try {
        const username = this.$storage.get('adminName');
        const response = await this.$http({
          url: `/interview_schedules/user/${username}`,
          method: 'get'
        });
        
        if (response.data && response.data.code === 0) {
          const allData = response.data.data || [];
          this.totalInterviews = allData.length;
          this.pendingInterviews = allData.filter(item => item.status === '待面试').length;
          this.completedInterviews = allData.filter(item => 
            ['面试完成', '已录用', '未通过'].includes(item.status)
          ).length;
          
          // 计算即将到来的面试（24小时内）
          const now = new Date();
          const tomorrow = new Date(now.getTime() + 24 * 60 * 60 * 1000);
          this.upcomingInterviews = allData.filter(item => {
            if (!item.interviewDate || item.status !== '待面试') return false;
            const interviewDate = new Date(item.interviewDate);
            return interviewDate >= now && interviewDate <= tomorrow;
          }).length;
        }
      } catch (error) {
        console.error('获取统计数据失败:', error);
      }
    },
    
    search() {
      this.pageIndex = 1;
      this.getDataList();
    },
    
    resetSearch() {
      this.searchForm = {
        qiyebianhao: '',
        jobTitle: '',
        status: ''
      };
      this.search();
    },
    
    refreshData() {
      this.init();
      this.$message.success('数据已刷新');
    },
    
    sizeChangeHandler(val) {
      this.pageSize = val;
      this.pageIndex = 1;
      this.getDataList();
    },
    
    currentChangeHandler(val) {
      this.pageIndex = val;
      this.getDataList();
    },
    
    getStatusType(status) {
      const statusMap = {
        '待面试': 'warning',
        '已确认': 'success',
        '面试完成': 'info',
        '已录用': 'success',
        '未通过': 'danger'
      };
      return statusMap[status] || 'info';
    },
    
    getItemClass(item) {
      if (this.isUpcoming(item)) {
        return 'upcoming';
      }
      return '';
    },
    
    isUpcoming(item) {
      if (!item.interviewDate || item.status !== '待面试') return false;
      const now = new Date();
      const interviewDate = new Date(item.interviewDate);
      const timeDiff = interviewDate - now;
      return timeDiff > 0 && timeDiff <= 24 * 60 * 60 * 1000; // 24小时内
    },
    
    formatInterviewDate(dateStr) {
      if (!dateStr) return '待确定';
      try {
        const date = new Date(dateStr);
        const now = new Date();
        const timeDiff = date - now;
        
        let timeStr = date.toLocaleString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit',
          hour: '2-digit',
          minute: '2-digit'
        });
        
        if (timeDiff > 0 && timeDiff <= 24 * 60 * 60 * 1000) {
          const hours = Math.ceil(timeDiff / (60 * 60 * 1000));
          timeStr += ` (${hours}小时后)`;
        } else if (timeDiff < 0 && Math.abs(timeDiff) <= 24 * 60 * 60 * 1000) {
          timeStr += ' (已过期)';
        }
        
        return timeStr;
      } catch (e) {
        return dateStr;
      }
    },
    
    async confirmInterview(item) {
      try {
        await this.$confirm('确认参加这场面试吗？', '确认面试', {
          confirmButtonText: '确认参加',
          cancelButtonText: '取消',
          type: 'info'
        });
        
        // 调用API更新面试状态
        const response = await this.$http({
          url: '/interview_schedules/update',
          method: 'post',
          data: {
            ...item,
            status: '已确认'
          }
        });
        
        if (response.data && response.data.code === 0) {
          this.$message.success('已确认参加面试，请按时到达面试地点');
          // 刷新数据
          this.getDataList();
          this.getStatistics();
        } else {
          this.$message.error('确认失败，请稍后再试');
        }
        
      } catch (error) {
        if (error !== 'cancel') {
          console.error('确认面试失败:', error);
          this.$message.error('确认失败，请稍后再试');
        }
      }
    },
    
    async rescheduleInterview(item) {
      try {
        const { value } = await this.$prompt('请说明申请改期的原因：', '申请改期', {
          confirmButtonText: '提交申请',
          cancelButtonText: '取消',
          inputType: 'textarea',
          inputPlaceholder: '请输入改期原因...'
        });
        
        if (value) {
          // TODO: 调用API提交改期申请
          this.$message.success('改期申请已提交，请等待企业回复');
        }
        
      } catch (error) {
        if (error !== 'cancel') {
          console.error('申请改期失败:', error);
        }
      }
    },
    
    async declineInterview(item) {
      try {
        const { value } = await this.$prompt('请说明拒绝面试的原因：', '拒绝面试', {
          confirmButtonText: '确认拒绝',
          cancelButtonText: '取消',
          inputType: 'textarea',
          inputPlaceholder: '请输入拒绝原因...',
          confirmButtonClass: 'el-button--danger'
        });
        
        if (value) {
          // TODO: 调用API更新面试状态
          this.$message.success('已拒绝面试邀请');
          this.getDataList();
        }
        
      } catch (error) {
        if (error !== 'cancel') {
          console.error('拒绝面试失败:', error);
        }
      }
    },
    
    async viewJobDetail(item) {
      try {
        // 根据职位名称和企业查询完整的职位信息
        const response = await this.$http({
          url: '/job_postings/page',
          method: 'get',
          params: {
            page: 1,
            limit: 10,
            zhiweiname: item.jobTitle || item.zhiweiname,
            qiyebianhao: item.qiyebianhao
          }
        });
        
        if (response.data && response.data.code === 0) {
          const jobs = response.data.data.list || [];
          if (jobs.length > 0) {
            this.selectedJob = jobs[0]; // 取第一个匹配的职位
            this.jobDetailVisible = true;
          } else {
            // 如果没找到完整职位信息，显示面试邀请中的基本信息
            this.selectedJob = {
              zhiweiname: item.jobTitle || item.zhiweiname || '职位信息',
              qiyebianhao: item.qiyebianhao || '企业信息',
              gongzuodidian: item.interviewLocation || '工作地点',
              xinzi: '面议',
              xueli: '不限',
              gongzuonianxian: '不限',
              zhiweimiaoshu: '详细信息请联系企业咨询',
              addtime: item.addtime
            };
            this.jobDetailVisible = true;
          }
        } else {
          this.$message.error('获取职位信息失败');
        }
      } catch (error) {
        console.error('查看职位详情失败:', error);
        this.$message.error('获取职位信息失败，请稍后再试');
      }
    },
    
    contactCompany(item) {
      if (item.contactPhone) {
        this.$confirm(`是否拨打企业联系电话：${item.contactPhone}？`, '联系企业', {
          confirmButtonText: '拨打电话',
          cancelButtonText: '取消',
          type: 'info'
        }).then(() => {
          // 在移动端可以直接拨打电话
          window.location.href = `tel:${item.contactPhone}`;
        }).catch(() => {});
      } else {
        this.$message.info('暂无企业联系方式');
      }
    },
    
    contactCompanyFromDialog() {
      // 从职位详情弹窗中联系企业
      this.jobDetailVisible = false;
      // 可以跳转到企业详情页面或显示联系方式
      this.$message.info('请通过面试邀请中的联系方式与企业联系');
    },
    
    formatDate(dateStr) {
      if (!dateStr) return '-';
      try {
        const date = new Date(dateStr);
        return date.toLocaleDateString('zh-CN', {
          year: 'numeric',
          month: '2-digit',
          day: '2-digit'
        });
      } catch (e) {
        return dateStr;
      }
    },
    
    goToJobList() {
      // 跳转到职位列表页面
      this.$router.push('/job_postings');
    }
  }
};
</script>

<style lang="scss" scoped>
.user-interviews {
  padding: 20px;
  
  .page-header {
    margin-bottom: 20px;
    
    h2 {
      margin: 0 0 8px 0;
      color: #303133;
    }
    
    p {
      margin: 0;
      color: #909399;
      font-size: 14px;
    }
  }
  
  .filter-card {
    margin-bottom: 20px;
    
    .search-form {
      margin: 0;
    }
  }
  
  .stats-row {
    margin-bottom: 20px;
    
    .stat-card {
      .el-card__body {
        padding: 20px;
        display: flex;
        align-items: center;
        justify-content: space-between;
      }
      
      .stat-content {
        .stat-number {
          font-size: 28px;
          font-weight: bold;
          color: #303133;
          line-height: 1;
          margin-bottom: 8px;
        }
        
        .stat-label {
          font-size: 14px;
          color: #909399;
        }
      }
      
      .stat-icon {
        font-size: 40px;
        color: #409EFF;
        opacity: 0.8;
      }
    }
  }
  
  .list-card {
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      
      span {
        font-weight: 600;
        color: #303133;
      }
    }
    
    .interview-list {
      .empty-state {
        text-align: center;
        padding: 60px 20px;
        color: #909399;
        
        i {
          font-size: 64px;
          margin-bottom: 20px;
          display: block;
        }
        
        p {
          font-size: 16px;
          margin-bottom: 20px;
        }
      }
      
      .interview-items {
        .interview-item {
          border: 1px solid #EBEEF5;
          border-radius: 8px;
          padding: 20px;
          margin-bottom: 16px;
          transition: all 0.3s;
          
          &:hover {
            box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
          }
          
          &.upcoming {
            border-color: #E6A23C;
            background-color: #FDF6EC;
          }
          
          .item-header {
            display: flex;
            justify-content: space-between;
            align-items: flex-start;
            margin-bottom: 16px;
            
            .job-info {
              flex: 1;
              
              .job-title {
                margin: 0 0 8px 0;
                font-size: 18px;
                font-weight: 600;
                color: #303133;
              }
              
              .company-name {
                margin: 0;
                font-size: 14px;
                color: #606266;
              }
            }
            
            .status-info {
              margin-left: 20px;
              text-align: right;
              
              .urgent-badge {
                margin-top: 8px;
                color: #E6A23C;
                font-size: 12px;
                
                i {
                  margin-right: 4px;
                }
              }
            }
          }
          
          .item-content {
            margin-bottom: 16px;
            
            .interview-details {
              .detail-row {
                display: grid;
                grid-template-columns: 1fr 1fr;
                gap: 20px;
                margin-bottom: 12px;
                
                .detail-item {
                  display: flex;
                  align-items: center;
                  
                  i {
                    margin-right: 8px;
                    color: #409EFF;
                    width: 16px;
                  }
                  
                  label {
                    font-weight: 500;
                    color: #606266;
                    min-width: 80px;
                  }
                  
                  span {
                    color: #303133;
                    
                    &.time-info {
                      font-weight: 500;
                    }
                  }
                }
              }
              
              .notes-section {
                margin-top: 16px;
                padding: 12px;
                background-color: #f5f7fa;
                border-radius: 4px;
                
                label {
                  font-weight: 500;
                  color: #606266;
                  display: flex;
                  align-items: center;
                  margin-bottom: 8px;
                  
                  i {
                    margin-right: 8px;
                    color: #409EFF;
                  }
                }
                
                .notes-content {
                  margin: 0;
                  color: #303133;
                  line-height: 1.6;
                }
              }
            }
          }
          
          .item-actions {
            display: flex;
            gap: 12px;
            flex-wrap: wrap;
          }
        }
      }
      
      .pagination-wrapper {
        margin-top: 20px;
        text-align: center;
      }
    }
  }
}

/* 职位详情弹窗样式 */
.job-detail-content {
  .job-header {
    text-align: center;
    margin-bottom: 20px;
    padding-bottom: 15px;
    border-bottom: 1px solid #ebeef5;
    
    h3 {
      margin: 0 0 10px 0;
      color: #303133;
      font-size: 20px;
      font-weight: 600;
    }
    
    .company-name {
      margin: 0;
      color: #909399;
      font-size: 14px;
    }
  }
  
  .job-info {
    .info-item {
      margin-bottom: 15px;
      display: flex;
      align-items: flex-start;
      
      .label {
        font-weight: 600;
        color: #606266;
        min-width: 80px;
        margin-right: 10px;
      }
      
      .value {
        color: #303133;
        flex: 1;
      }
      
      &.full-width {
        flex-direction: column;
        
        .description {
          margin-top: 8px;
          padding: 10px;
          background-color: #f5f7fa;
          border-radius: 4px;
          line-height: 1.6;
          color: #606266;
          white-space: pre-wrap;
        }
      }
    }
  }
}
</style>
