<template>
  <div class="main-content">
    <!-- 列表页 -->
    <div v-if="showFlag">
      <!-- 统计卡片 - 仅非管理员显示 -->
      <el-row :gutter="20" class="stats-row" v-if="!isAdmin">
        <el-col :span="6">
          <div class="stat-card stat-card-pending">
            <div class="stat-icon">
              <i class="el-icon-time"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.pending }}</div>
              <div class="stat-label">待面试</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card-completed">
            <div class="stat-icon">
              <i class="el-icon-circle-check"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.completed }}</div>
              <div class="stat-label">已完成</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card-passed">
            <div class="stat-icon">
              <i class="el-icon-success"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.passed }}</div>
              <div class="stat-label">已通过</div>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="stat-card stat-card-cancelled">
            <div class="stat-icon">
              <i class="el-icon-warning"></i>
            </div>
            <div class="stat-content">
              <div class="stat-value">{{ stats.cancelled }}</div>
              <div class="stat-label">已取消</div>
            </div>
          </div>
        </el-col>
      </el-row>

      <el-form :inline="true" :model="searchForm" class="form-content">
        <el-form-item label="求职者">
          <el-input v-model="searchForm.xingming" 
              placeholder="求职者姓名" clearable></el-input>
        </el-form-item>
        <el-form-item label="职位名称">
          <el-input v-model="searchForm.jobTitle" 
              placeholder="职位名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="面试状态">
          <el-select v-model="searchForm.status" placeholder="请选择面试状态" clearable>
            <el-option label="待面试" value="待面试"></el-option>
            <el-option label="已完成" value="已完成"></el-option>
            <el-option label="已取消" value="已取消"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button round @click="search()">查询</el-button>
          <el-button round @click="reset()">重置</el-button>
          <el-button
            v-if="isAuth('interview_schedules','新增')"
            type="primary"
            @click="addOrUpdateHandler()"
            round
          >新增</el-button>
        </el-form-item>
      </el-form>
      
      <!-- 管理员表格视图 -->
      <div class="table-content" v-if="isAdmin">
        <el-table
          :data="dataList"
          border
          v-loading="dataListLoading"
          @selection-change="selectionChangeHandler"
          style="width: 100%;">
          <el-table-column
            type="selection"
            header-align="center"
            align="center"
            width="50">
          </el-table-column>
          <el-table-column
            prop="xingming"
            header-align="center"
            align="center"
            label="求职者">
          </el-table-column>
          <el-table-column
            prop="jobTitle"
            header-align="center"
            align="center"
            label="职位名称">
          </el-table-column>
          <el-table-column
            prop="interviewType"
            header-align="center"
            align="center"
            label="面试类型">
          </el-table-column>
          <el-table-column
            prop="interviewDate"
            header-align="center"
            align="center"
            label="面试时间"
            width="180">
            <template slot-scope="scope">
              {{ formatDate(scope.row.interviewDate) }}
            </template>
          </el-table-column>
          <el-table-column
            prop="interviewLocation"
            header-align="center"
            align="center"
            label="面试地点"
            show-overflow-tooltip>
          </el-table-column>
          <el-table-column
            prop="interviewer"
            header-align="center"
            align="center"
            label="面试官">
          </el-table-column>
          <el-table-column
            prop="status"
            header-align="center"
            align="center"
            label="状态">
            <template slot-scope="scope">
              <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column
            prop="result"
            header-align="center"
            align="center"
            label="面试结果">
            <template slot-scope="scope">
              <el-tag v-if="scope.row.result" :type="getResultType(scope.row.result)">{{ scope.row.result }}</el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column
            header-align="center"
            align="center"
            label="操作"
            width="200">
            <template slot-scope="scope">
              <el-button v-if="isAuth('interview_schedules','查看')" type="text" icon="el-icon-view" size="small" @click="addOrUpdateHandler(scope.row.id,'info')">详情</el-button>
              <el-button v-if="isAuth('interview_schedules','修改')" type="text" icon="el-icon-edit" size="small" @click="addOrUpdateHandler(scope.row.id)">修改</el-button>
              <el-button v-if="isAuth('interview_schedules','删除')" type="text" icon="el-icon-delete" size="small" @click="deleteHandler(scope.row.id)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 卡片列表 - 仅非管理员显示 -->
      <div class="card-list-content" v-else v-loading="dataListLoading">
        <div v-if="dataList.length === 0" class="empty-data">
          <i class="el-icon-document"></i>
          <p>暂无面试安排</p>
        </div>
        <div v-else class="interview-cards">
          <div class="interview-card" v-for="item in dataList" :key="item.id">
            <div class="card-header">
              <div class="card-title">
                <h3>{{ item.jobTitle }}</h3>
                <el-tag :type="getStatusType(item.status)" size="small">{{ item.status }}</el-tag>
              </div>
              <el-button type="text" class="detail-btn" @click="addOrUpdateHandler(item.id,'info')">详情</el-button>
            </div>
            <div class="card-body">
              <div class="info-grid">
                <div class="info-item">
                  <i class="el-icon-user"></i>
                  <div class="info-content">
                    <span class="label">求职者</span>
                    <span class="value">{{ item.xingming }}</span>
                  </div>
                </div>
                <div class="info-item">
                  <i class="el-icon-time"></i>
                  <div class="info-content">
                    <span class="label">面试时间</span>
                    <span class="value">{{ formatDate(item.interviewDate) }}</span>
                  </div>
                </div>
                <div class="info-item">
                  <i class="el-icon-location-outline"></i>
                  <div class="info-content">
                    <span class="label">面试地点</span>
                    <span class="value">{{ item.interviewLocation }}</span>
                  </div>
                </div>
                <div class="info-item">
                  <i class="el-icon-s-custom"></i>
                  <div class="info-content">
                    <span class="label">面试官</span>
                    <span class="value">{{ item.interviewer || '-' }}</span>
                  </div>
                </div>
              </div>
              <div class="info-secondary">
                <div class="info-item">
                  <i class="el-icon-phone-outline"></i>
                  <span class="label">联系电话：</span>
                  <span class="value">{{ item.contactPhone || '12312312312' }}</span>
                </div>
                <div class="info-item">
                  <i class="el-icon-document"></i>
                  <span class="label">面试类型：</span>
                  <span class="value">{{ item.interviewType }}</span>
                </div>
                <div class="info-item" v-if="item.result">
                  <i class="el-icon-circle-check"></i>
                  <span class="label">面试结果：</span>
                  <el-tag :type="getResultType(item.result)" size="mini">{{ item.result }}</el-tag>
                </div>
              </div>
            </div>
            <div class="card-footer">
              <el-button size="small" icon="el-icon-phone" type="primary" @click="showContactInfo(item)">查看联系</el-button>
              <el-button v-if="item.status === '待面试'" size="small" icon="el-icon-close" type="danger" @click="cancelInterview(item)">取消面试</el-button>
            </div>
          </div>
        </div>
        
        <!-- 联系信息对话框 -->
        <el-dialog title="联系信息" :visible.sync="contactDialogVisible" width="500px">
          <div class="contact-info-dialog">
            <div class="contact-item">
              <i class="el-icon-user"></i>
              <span class="label">面试官：</span>
              <span class="value">{{ currentContact.interviewer || '-' }}</span>
            </div>
            <div class="contact-item">
              <i class="el-icon-phone"></i>
              <span class="label">联系电话：</span>
              <span class="value">{{ currentContact.contactPhone || '12312312312' }}</span>
            </div>
            <div class="contact-item">
              <i class="el-icon-location"></i>
              <span class="label">面试地点：</span>
              <span class="value">{{ currentContact.interviewLocation || '-' }}</span>
            </div>
            <div class="contact-item">
              <i class="el-icon-time"></i>
              <span class="label">面试时间：</span>
              <span class="value">{{ formatDate(currentContact.interviewDate) }}</span>
            </div>
            <div class="contact-item">
              <i class="el-icon-document"></i>
              <span class="label">面试类型：</span>
              <span class="value">{{ currentContact.interviewType || '-' }}</span>
            </div>
            <div class="contact-item" v-if="currentContact.notes">
              <i class="el-icon-edit-outline"></i>
              <span class="label">备注信息：</span>
              <span class="value">{{ currentContact.notes }}</span>
            </div>
          </div>
          <span slot="footer" class="dialog-footer">
            <el-button @click="contactDialogVisible = false">关闭</el-button>
            <el-button type="primary" @click="contactDialogVisible = false">确定</el-button>
          </span>
        </el-dialog>
        <el-pagination
          @size-change="sizeChangeHandle"
          @current-change="currentChangeHandle"
          :current-page="pageIndex"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          :total="totalPage"
          layout="total, sizes, prev, pager, next, jumper"
          class="pagination-content"
        ></el-pagination>
      </div>
    </div>
    <!-- 添加/修改页面 -->
    <add-or-update v-if="addOrUpdateFlag" :parent="this" ref="addOrUpdate" @refreshDataList="refreshList"></add-or-update>
  </div>
</template>

<script>
import AddOrUpdate from './add-or-update'
export default {
  data () {
    return {
      searchForm: {
        yonghuming: '',
        jobTitle: '',
        status: ''
      },
      dataList: [],
      pageIndex: 1,
      pageSize: 10,
      totalPage: 0,
      dataListLoading: false,
      dataListSelections: [],
      showFlag: true,
      addOrUpdateFlag: false,
      stats: {
        pending: 0,
        completed: 0,
        passed: 0,
        cancelled: 0
      },
      contactDialogVisible: false,
      currentContact: {}
    }
  },
  computed: {
    // 判断是否为管理员
    isAdmin() {
      // 使用storage工具获取角色
      let role = this.$storage.get('role')
      console.log('当前角色:', role)
      return role === '管理员'
    }
  },
  components: {
    AddOrUpdate
  },
  mounted () {
    this.getDataList()
  },
  methods: {
    // 计算统计数据
    calculateStats() {
      this.stats.pending = this.dataList.filter(item => item.status === '待面试').length
      this.stats.completed = this.dataList.filter(item => item.status === '已完成').length
      this.stats.passed = this.dataList.filter(item => item.result === '通过').length
      this.stats.cancelled = this.dataList.filter(item => item.status === '已取消').length
    },
    // 搜索
    search() {
      this.pageIndex = 1;
      this.getDataList();
    },
    // 重置
    reset() {
      this.searchForm.yonghuming = '';
      this.searchForm.jobTitle = '';
      this.searchForm.status = '';
      this.pageIndex = 1;
      this.getDataList();
    },
    // 获取数据列表
    getDataList () {
      this.dataListLoading = true
      let params = {
        page: this.pageIndex,
        limit: this.pageSize,
        sort: 'id'
      }
      if(this.searchForm.yonghuming != '' && this.searchForm.yonghuming != undefined){
        params['yonghuming'] = this.searchForm.yonghuming
      }
      if(this.searchForm.jobTitle != '' && this.searchForm.jobTitle != undefined){
        params['jobTitle'] = this.searchForm.jobTitle
      }
      if(this.searchForm.status != '' && this.searchForm.status != undefined){
        params['status'] = this.searchForm.status
      }
      
      this.$http({
        url: 'interview_schedules/page',
        method: 'get',
        params: params
      }).then(({data}) => {
        if (data && data.code === 0) {
          this.dataList = data.data.list
          this.totalPage = data.data.total
          // 计算统计数据
          this.calculateStats()
        } else {
          this.dataList = []
          this.totalPage = 0
        }
        this.dataListLoading = false
      })
    },
    // 格式化日期
    formatDate(date) {
      if (!date) return '-'
      return new Date(date).toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit'
      })
    },
    // 获取状态类型
    getStatusType(status) {
      switch (status) {
        case '待面试': return 'warning'
        case '已完成': return 'success'
        case '已取消': return 'danger'
        default: return 'info'
      }
    },
    // 获取结果类型
    getResultType(result) {
      switch (result) {
        case '通过': return 'success'
        case '未通过': return 'danger'
        case '待定': return 'warning'
        default: return 'info'
      }
    },
    // 每页数
    sizeChangeHandle (val) {
      this.pageSize = val
      this.pageIndex = 1
      this.getDataList()
    },
    // 当前页
    currentChangeHandle (val) {
      this.pageIndex = val
      this.getDataList()
    },
    // 多选
    selectionChangeHandler (val) {
      this.dataListSelections = val
    },
    // 添加/修改
    addOrUpdateHandler(id, type) {
      this.showFlag = false
      this.addOrUpdateFlag = true
      if(type != 'info'){
        type = 'else'
      }
      this.$nextTick(() => {
        this.$refs.addOrUpdate.init(id, type)
      })
    },
    // 刷新列表（弹窗关闭时调用）
    refreshList() {
      this.showFlag = true
      this.addOrUpdateFlag = false
      this.getDataList()
    },
    // 下载
    download(file){
      window.open(`${file}`)
    },
    // 显示联系信息
    showContactInfo(item) {
      this.currentContact = item
      this.contactDialogVisible = true
    },
    // 取消面试
    cancelInterview(item) {
      this.$confirm('确定要取消这次面试吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 更新面试状态为已取消
        this.$http({
          url: 'interview_schedules/update',
          method: 'post',
          data: {
            id: item.id,
            status: '已取消'
          }
        }).then(({data}) => {
          if (data && data.code === 0) {
            this.$message({
              message: '已取消面试',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.getDataList()
              }
            })
          } else {
            this.$message.error(data.msg)
          }
        })
      }).catch(() => {})
    },
    // 删除
    deleteHandler(id) {
      var ids = id ? [Number(id)] : this.dataListSelections.map(item => {
        return Number(item.id)
      })
      this.$confirm(`确定进行[${id ? '删除' : '批量删除'}]操作?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$http({
          url: 'interview_schedules/delete',
          method: 'post',
          data: ids
        }).then(({data}) => {
          if (data && data.code === 0) {
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.search()
              }
            })
          } else {
            this.$message.error(data.msg)
          }
        })
      })
    }
  }
}
</script>

<style lang="scss" scoped>
.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  background: #fff;
  border-radius: 4px;
  padding: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
  
  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.15);
  }
  
  .stat-icon {
    width: 60px;
    height: 60px;
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 28px;
    margin-right: 15px;
  }
  
  .stat-content {
    flex: 1;
    
    .stat-value {
      font-size: 28px;
      font-weight: bold;
      margin-bottom: 5px;
    }
    
    .stat-label {
      font-size: 14px;
      color: #909399;
    }
  }
  
  &.stat-card-pending {
    .stat-icon {
      background: #fdf6ec;
      color: #e6a23c;
    }
    .stat-value {
      color: #e6a23c;
    }
  }
  
  &.stat-card-completed {
    .stat-icon {
      background: #f0f9ff;
      color: #409eff;
    }
    .stat-value {
      color: #409eff;
    }
  }
  
  &.stat-card-passed {
    .stat-icon {
      background: #f0f9ff;
      color: #67c23a;
    }
    .stat-value {
      color: #67c23a;
    }
  }
  
  &.stat-card-cancelled {
    .stat-icon {
      background: #fef0f0;
      color: #f56c6c;
    }
    .stat-value {
      color: #f56c6c;
    }
  }
}

.card-list-content {
  background: #fff;
  padding: 20px;
  border-radius: 4px;
  
  .empty-data {
    text-align: center;
    padding: 60px 0;
    color: #909399;
    
    i {
      font-size: 64px;
      margin-bottom: 20px;
    }
    
    p {
      font-size: 16px;
    }
  }
  
  .interview-cards {
    display: flex;
    flex-direction: column;
    gap: 15px;
    margin-bottom: 20px;
  }
  
  .interview-card {
    border: 2px solid #e8f4ff;
    border-radius: 4px;
    padding: 0;
    transition: all 0.3s;
    background: #fff;
    
    &:hover {
      box-shadow: 0 2px 12px 0 rgba(64, 158, 255, 0.2);
      border-color: #409eff;
    }
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 15px 20px;
      background: #f5f7fa;
      border-bottom: 1px solid #ebeef5;
      
      .card-title {
        display: flex;
        align-items: center;
        gap: 10px;
        
        h3 {
          margin: 0;
          font-size: 18px;
          font-weight: 600;
          color: #303133;
        }
      }
      
      .detail-btn {
        color: #409eff;
        font-size: 14px;
      }
    }
    
    .card-body {
      padding: 20px;
      
      .info-grid {
        display: grid;
        grid-template-columns: repeat(4, 1fr);
        gap: 20px;
        margin-bottom: 15px;
        
        .info-item {
          display: flex;
          align-items: flex-start;
          gap: 10px;
          
          i {
            color: #409eff;
            font-size: 20px;
            margin-top: 2px;
          }
          
          .info-content {
            display: flex;
            flex-direction: column;
            gap: 4px;
            
            .label {
              font-size: 12px;
              color: #909399;
            }
            
            .value {
              font-size: 14px;
              color: #303133;
              font-weight: 500;
            }
          }
        }
      }
      
      .info-secondary {
        display: flex;
        gap: 30px;
        padding-top: 15px;
        border-top: 1px dashed #ebeef5;
        
        .info-item {
          display: flex;
          align-items: center;
          font-size: 13px;
          
          i {
            color: #909399;
            margin-right: 6px;
            font-size: 14px;
          }
          
          .label {
            color: #909399;
            margin-right: 5px;
          }
          
          .value {
            color: #606266;
          }
        }
      }
    }
    
    .card-footer {
      padding: 12px 20px;
      background: #fafafa;
      border-top: 1px solid #ebeef5;
      display: flex;
      gap: 10px;
      justify-content: flex-start;
    }
  }
}

.contact-info-dialog {
  .contact-item {
    display: flex;
    align-items: center;
    padding: 15px 0;
    border-bottom: 1px solid #f0f0f0;
    
    &:last-child {
      border-bottom: none;
    }
    
    i {
      font-size: 18px;
      color: #409eff;
      margin-right: 12px;
      width: 20px;
      text-align: center;
    }
    
    .label {
      font-size: 14px;
      color: #909399;
      min-width: 80px;
    }
    
    .value {
      font-size: 14px;
      color: #303133;
      font-weight: 500;
      flex: 1;
    }
  }
}
</style>
