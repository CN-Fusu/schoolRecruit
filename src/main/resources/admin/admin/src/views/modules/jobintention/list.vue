<template>
  <div class="main-content">
    <!-- 列表页 -->
    <div v-if="showFlag">
      <el-form :inline="true" :model="searchForm" class="form-content">
        <el-form-item label="用户名">
          <el-input v-model="searchForm.yonghuming" 
              placeholder="用户名" clearable></el-input>
        </el-form-item>
        <el-form-item label="期望职位">
          <el-input v-model="searchForm.desiredPositions" 
              placeholder="期望职位" clearable></el-input>
        </el-form-item>
        <el-form-item label="期望薪资最低">
          <el-input v-model="searchForm.salaryMin" 
              placeholder="期望薪资最低" clearable></el-input>
        </el-form-item>
        <el-form-item>
          <el-button round @click="search()">查询</el-button>
          <el-button
            v-if="isAuth('job_intentions','新增')"
            type="primary"
            @click="addOrUpdateHandler()"
            round
          >新增</el-button>
          <el-button
            v-if="isAuth('job_intentions','删除')"
            :disabled="dataListSelections.length <= 0"
            type="danger"
            @click="deleteHandler()"
            round
          >删除</el-button>
        </el-form-item>
      </el-form>
      <div class="table-content">
        <el-table
            v-if="isAuth('job_intentions','查看')"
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
                prop="yonghuming"
                header-align="center"
                align="center"
                sortable
                label="用户名">
            </el-table-column>
            <el-table-column
                prop="desiredPositions"
                header-align="center"
                align="center"
                sortable
                label="期望职位">
            </el-table-column>
            <el-table-column
                prop="salaryMin"
                header-align="center"
                align="center"
                sortable
                label="期望薪资最低">
            </el-table-column>
            <el-table-column
                prop="salaryMax"
                header-align="center"
                align="center"
                sortable
                label="期望薪资最高">
            </el-table-column>
            <el-table-column
                prop="desiredLocation"
                header-align="center"
                align="center"
                sortable
                label="期望地点">
            </el-table-column>
            <el-table-column
                prop="workType"
                header-align="center"
                align="center"
                sortable
                label="工作类型">
            </el-table-column>
            <el-table-column
                prop="addtime"
                header-align="center"
                align="center"
                sortable
                width="160"
                label="创建时间">
                <template slot-scope="scope">
                  <span>{{ new Date(scope.row.addtime).toLocaleString() }}</span>
                </template>
            </el-table-column>
            <el-table-column
                label="操作"
                align="center"
                width="300"
                class-name="small-padding fixed-width">
                <template slot-scope="scope">
                    <el-button v-if="isAuth('job_intentions','查看')" type="text" icon="el-icon-edit" size="small" @click="addOrUpdateHandler(scope.row.id,'info')">详情</el-button>
                    <el-button v-if="isAuth('job_intentions','修改')" type="text" icon="el-icon-edit" size="small" @click="addOrUpdateHandler(scope.row.id)">修改</el-button>
                    <el-button v-if="isAuth('job_intentions','删除')" type="text" icon="el-icon-delete" size="small" @click="deleteHandler(scope.row.id)">删除</el-button>
                </template>
            </el-table-column>
        </el-table>
      </div>
      <el-pagination
          @size-change="sizeChangeHandle"
          @current-change="currentChangeHandle"
          :current-page="pageIndex"
          :page-sizes="[10, 20, 50, 100]"
          :page-size="pageSize"
          :total="totalPage"
          layout="total, sizes, prev, pager, next, jumper"
          class="pagination-content">
      </el-pagination>
    </div>
    <!-- 新增修改页面 -->
    <add-or-update v-if="addOrUpdateFlag" ref="addOrUpdate" @refreshDataList="search"></add-or-update>
  </div>
</template>

<script>
import AddOrUpdate from './add-or-update'
export default {
  data() {
    return {
      searchForm: {
        yonghuming: '',
        qiwangzhiwei: '',
        qiwangxinzi: ''
      },
      dataList: [],
      pageIndex: 1,
      pageSize: 10,
      totalPage: 0,
      dataListLoading: false,
      dataListSelections: [],
      addOrUpdateFlag: false,
      showFlag: true
    }
  },
  components: {
    AddOrUpdate
  },
  mounted() {
    this.getDataList();
  },
  methods: {
    search() {
      this.pageIndex = 1;
      this.getDataList();
    },
    // 获取数据列表
    getDataList() {
      this.dataListLoading = true;
      let params = {
        page: this.pageIndex,
        limit: this.pageSize,
        sort: 'id',
      }
      if(this.searchForm.yonghuming!='' && this.searchForm.yonghuming!=undefined){
        params['yonghuming'] = '%' + this.searchForm.yonghuming + '%'
      }
      if(this.searchForm.qiwangzhiwei!='' && this.searchForm.qiwangzhiwei!=undefined){
        params['qiwangzhiwei'] = '%' + this.searchForm.qiwangzhiwei + '%'
      }
      if(this.searchForm.qiwangxinzi!='' && this.searchForm.qiwangxinzi!=undefined){
        params['qiwangxinzi'] = '%' + this.searchForm.qiwangxinzi + '%'
      }
      this.$http({
        url: "job-optimization/job-intentions/page",
        method: "get",
        params: params
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.dataList = data.data.list;
          this.totalPage = data.data.total;
        } else {
          this.dataList = [];
          this.totalPage = 0;
        }
        this.dataListLoading = false;
      });
    },
    // 每页数
    sizeChangeHandle(val) {
      this.pageSize = val;
      this.pageIndex = 1;
      this.getDataList();
    },
    // 当前页
    currentChangeHandle(val) {
      this.pageIndex = val;
      this.getDataList();
    },
    // 多选
    selectionChangeHandler(val) {
      this.dataListSelections = val;
    },
    // 新增 / 修改
    addOrUpdateHandler(id, type) {
      this.addOrUpdateFlag = true;
      this.showFlag = false;
      this.$nextTick(() => {
        this.$refs.addOrUpdate.init(id, type);
      });
    },
    // 删除
    deleteHandler(id) {
      var ids = id ? [Number(id)] : this.dataListSelections.map(item => {
        return Number(item.id)
      });
      this.$confirm(`确定进行[${id ? '删除' : '批量删除'}]操作?`, '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        this.$http({
          url: "job-optimization/job-intentions/delete",
          method: "post",
          data: ids
        }).then(({ data }) => {
          if (data && data.code === 0) {
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.search();
              }
            });
          } else {
            this.$message.error(data.msg);
          }
        });
      });
    }
  }
};
</script>



