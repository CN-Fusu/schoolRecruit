<template>
  <div class="application-history">
    <!-- 页面标题 -->
    <div class="page-header">
      <h2>我的应聘记录</h2>
      <p>查看您投递的所有职位和应聘状态</p>
    </div>

    <!-- 筛选条件 -->
    <el-card class="filter-card" shadow="never">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="企业名称">
          <el-input 
            v-model="searchForm.qiyemingcheng" 
            placeholder="请输入企业名称" 
            clearable
            style="width: 200px;">
          </el-input>
        </el-form-item>
        <el-form-item label="职位名称">
          <el-input 
            v-model="searchForm.zhaopingangwei" 
            placeholder="请输入职位名称" 
            clearable
            style="width: 200px;">
          </el-input>
        </el-form-item>
        <el-form-item label="审核状态">
          <el-select 
            v-model="searchForm.sfsh" 
            placeholder="请选择状态" 
            clearable
            style="width: 150px;">
            <el-option label="全部" value=""></el-option>
            <el-option label="待审核" value="待审核"></el-option>
            <el-option label="已通过" value="是"></el-option>
            <el-option label="未通过" value="否"></el-option>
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
            <div class="stat-number">{{ totalApplications }}</div>
            <div class="stat-label">总投递数</div>
          </div>
          <i class="el-icon-s-order stat-icon"></i>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ pendingApplications }}</div>
            <div class="stat-label">待审核</div>
          </div>
          <i class="el-icon-time stat-icon"></i>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ approvedApplications }}</div>
            <div class="stat-label">已通过</div>
          </div>
          <i class="el-icon-success stat-icon"></i>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-number">{{ rejectedApplications }}</div>
            <div class="stat-label">未通过</div>
          </div>
          <i class="el-icon-error stat-icon"></i>
        </el-card>
      </el-col>
    </el-row>

    <!-- 应聘记录列表 -->
    <el-card class="list-card" shadow="never">
      <div slot="header" class="card-header">
        <span>应聘记录</span>
        <div class="header-actions">
          <el-button 
            type="primary" 
            size="small" 
            @click="goToJobList"
            icon="el-icon-plus">
            继续投递
          </el-button>
        </div>
      </div>

      <div v-loading="dataListLoading" class="application-list">
        <div v-if="dataList.length === 0" class="empty-state">
          <i class="el-icon-document-remove"></i>
          <p>暂无应聘记录</p>
          <el-button type="primary" @click="goToJobList">去投递简历</el-button>
        </div>

        <div v-else class="application-items">
          <div 
            v-for="item in dataList" 
            :key="item.id" 
            class="application-item">
            
            <div class="item-header">
              <div class="job-info">
                <h3 class="job-title">{{ item.zhaopingangwei || '职位名称' }}</h3>
                <p class="company-name">{{ item.qiyemingcheng || '企业名称' }}</p>
              </div>
              <div class="status-info">
                <el-tag 
                  :type="getStatusType(item.sfsh)" 
                  size="medium">
                  {{ getStatusText(item.sfsh) }}
                </el-tag>
              </div>
            </div>

            <div class="item-content">
              <div class="info-row">
                <div class="info-item">
                  <label>联系人：</label>
                  <span>{{ item.fuzeren || '未提供' }}</span>
                </div>
                <div class="info-item">
                  <label>联系电话：</label>
                  <span>{{ item.lianxidianhua || '未提供' }}</span>
                </div>
                <div class="info-item">
                  <label>投递时间：</label>
                  <span>{{ formatDate(item.addtime) }}</span>
                </div>
              </div>

              <div v-if="item.shhf" class="feedback-section">
                <label>企业反馈：</label>
                <p class="feedback-content">{{ item.shhf }}</p>
              </div>
            </div>

            <div class="item-actions">
              <el-button 
                type="text" 
                size="small" 
                @click="viewJobDetail(item)"
                icon="el-icon-view">
                查看职位
              </el-button>
              <el-button 
                v-if="item.jianli"
                type="text" 
                size="small" 
                @click="previewResume(item.jianli)"
                icon="el-icon-document">
                查看简历
              </el-button>
              <el-button 
                v-if="item.sfsh === '是'"
                type="text" 
                size="small" 
                @click="checkInterview(item)"
                icon="el-icon-date">
                查看面试
              </el-button>
              <el-button 
                type="text" 
                size="small" 
                @click="deleteApplication(item)"
                icon="el-icon-delete"
                class="danger-text">
                删除记录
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
            :page-sizes="[10, 20, 50, 100]"
            :page-size="pageSize"
            :total="totalPage"
            layout="total, sizes, prev, pager, next, jumper">
          </el-pagination>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  data() {
    return {
      // 搜索表单
      searchForm: {
        qiyemingcheng: '',
        zhaopingangwei: '',
        sfsh: ''
      },
      
      // 列表数据
      dataList: [],
      dataListLoading: false,
      pageIndex: 1,
      pageSize: 10,
      totalPage: 0,
      
      // 统计数据
      totalApplications: 0,
      pendingApplications: 0,
      approvedApplications: 0,
      rejectedApplications: 0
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
        const params = {
          page: this.pageIndex,
          limit: this.pageSize,
          yonghuming: username, // 只获取当前用户的应聘记录
          ...this.searchForm
        };
        
        const response = await this.$http({
          url: '/applications/page',
          method: 'get',
          params: params
        });
        
        if (response.data && response.data.code === 0) {
          this.dataList = response.data.data.list || [];
          this.totalPage = response.data.data.total || 0;
        } else {
          this.$message.error('获取应聘记录失败');
        }
      } catch (error) {
        console.error('获取应聘记录失败:', error);
        this.$message.error('获取应聘记录失败');
      } finally {
        this.dataListLoading = false;
      }
    },
    
    async getStatistics() {
      try {
        const username = this.$storage.get('adminName');
        const response = await this.$http({
          url: '/applications/page',
          method: 'get',
          params: {
            page: 1,
            limit: 1000, // 获取所有记录用于统计
            yonghuming: username
          }
        });
        
        if (response.data && response.data.code === 0) {
          const allData = response.data.data.list || [];
          this.totalApplications = allData.length;
          this.pendingApplications = allData.filter(item => item.sfsh === '待审核').length;
          this.approvedApplications = allData.filter(item => item.sfsh === '是').length;
          this.rejectedApplications = allData.filter(item => item.sfsh === '否').length;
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
        qiyemingcheng: '',
        zhaopingangwei: '',
        sfsh: ''
      };
      this.search();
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
        '待审核': 'warning',
        '是': 'success',
        '否': 'danger'
      };
      return statusMap[status] || 'info';
    },
    
    getStatusText(status) {
      const statusMap = {
        '待审核': '待审核',
        '是': '已通过',
        '否': '未通过'
      };
      return statusMap[status] || '未知';
    },
    
    formatDate(timestamp) {
      if (!timestamp) return '未知';
      const date = new Date(timestamp);
      return date.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      });
    },
    
    viewJobDetail(item) {
      // 跳转到职位详情页面
      this.$router.push({
        path: '/job_postings',
        query: { id: item.zhaopinxinxiId }
      });
    },
    
    previewResume(resumeUrl) {
      if (!resumeUrl) {
        this.$message.warning('暂无简历文件');
        return;
      }
      
      // 判断文件类型
      const fileExtension = resumeUrl.split('.').pop().toLowerCase();
      
      if (['pdf'].includes(fileExtension)) {
        // PDF文件直接在新窗口打开
        window.open(resumeUrl, '_blank');
      } else if (['doc', 'docx'].includes(fileExtension)) {
        // Word文档提示下载
        this.$message.info('Word文档将开始下载');
        this.downloadResume(resumeUrl);
      } else if (['jpg', 'jpeg', 'png', 'gif'].includes(fileExtension)) {
        // 图片文件在新窗口打开
        window.open(resumeUrl, '_blank');
      } else {
        // 其他文件类型直接下载
        this.downloadResume(resumeUrl);
      }
    },
    
    downloadResume(resumeUrl) {
      if (!resumeUrl) {
        this.$message.warning('暂无简历文件');
        return;
      }
      
      const link = document.createElement('a');
      link.href = resumeUrl;
      link.download = `简历_${new Date().getTime()}`;
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
    },
    
    checkInterview(item) {
      // 跳转到面试安排页面，并筛选该应聘记录相关的面试
      this.$router.push({
        path: '/interview_schedules',
        query: { 
          yonghuming: item.yonghuming,
          jobTitle: item.zhaopingangwei
        }
      });
    },
    
    async deleteApplication(item) {
      try {
        await this.$confirm('确定要删除这条应聘记录吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        });
        
        const response = await this.$http({
          url: '/applications/delete',
          method: 'post',
          data: [item.id]
        });
        
        if (response.data && response.data.code === 0) {
          this.$message.success('删除成功');
          this.getDataList();
          this.getStatistics();
        } else {
          this.$message.error('删除失败');
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('删除应聘记录失败:', error);
          this.$message.error('删除失败');
        }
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
.application-history {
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
    
    .application-list {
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
      
      .application-items {
        .application-item {
          border: 1px solid #EBEEF5;
          border-radius: 8px;
          padding: 20px;
          margin-bottom: 16px;
          transition: all 0.3s;
          
          &:hover {
            box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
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
            }
          }
          
          .item-content {
            margin-bottom: 16px;
            
            .info-row {
              display: grid;
              grid-template-columns: 1fr 1fr 1fr;
              gap: 16px;
              margin-bottom: 12px;
              
              .info-item {
                display: flex;
                
                label {
                  font-weight: 500;
                  color: #606266;
                  min-width: 80px;
                }
                
                span {
                  color: #303133;
                }
              }
            }
            
            .feedback-section {
              padding: 12px;
              background-color: #f5f7fa;
              border-radius: 4px;
              
              label {
                font-weight: 500;
                color: #606266;
                display: block;
                margin-bottom: 8px;
              }
              
              .feedback-content {
                margin: 0;
                color: #303133;
                line-height: 1.6;
              }
            }
          }
          
          .item-actions {
            display: flex;
            gap: 16px;
            
            .danger-text {
              color: #F56C6C !important;
            }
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
</style>


