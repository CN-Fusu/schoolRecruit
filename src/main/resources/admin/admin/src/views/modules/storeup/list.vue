<template>
  <div class="main-content">
    <!-- 列表页 -->
    <div v-if="showFlag">
      <el-form :inline="true" :model="searchForm" class="form-content">
        <el-form-item label="收藏名称">
          <el-input v-model="searchForm.name" 
              placeholder="收藏名称" clearable></el-input>
        </el-form-item>
        <el-form-item label="表名">
          <el-select v-model="searchForm.tablename" placeholder="请选择表名" clearable>
            <el-option label="招聘信息" value="zhaopinxinxi"></el-option>
            <el-option label="求职者信息" value="qiuzhizhexinxi"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button round @click="search()">查询</el-button>
          <el-button round @click="reset()">重置</el-button>
          <el-button
            v-if="isAuth('storeup','删除')"
            :disabled="dataListSelections.length <= 0"
            type="danger"
            @click="deleteHandler()"
            round
          >删除</el-button>
        </el-form-item>
      </el-form>
      <div class="table-content">
        <el-table
            v-if="isAuth('storeup','查看')"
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
                prop="name"
                header-align="center"
                align="center"
                sortable
                label="收藏名称">
                <template slot-scope="scope">
                  {{scope.row.name}}
                </template>
            </el-table-column>
            <el-table-column
                prop="tablename"
                header-align="center"
                align="center"
                sortable
                label="表名">
                <template slot-scope="scope">
                  <el-tag v-if="scope.row.tablename === 'zhaopinxinxi'" type="primary">招聘信息</el-tag>
                  <el-tag v-else-if="scope.row.tablename === 'qiuzhizhexinxi'" type="success">求职者信息</el-tag>
                  <el-tag v-else type="info">{{scope.row.tablename}}</el-tag>
                </template>
            </el-table-column>
            <el-table-column
                prop="picture"
                header-align="center"
                align="center"
                label="图片">
                <template slot-scope="scope">
                  <img v-if="scope.row.picture" :src="getImageUrl(scope.row.picture)" 
                       style="width: 50px; height: 50px; object-fit: cover;" />
                </template>
            </el-table-column>
            <el-table-column
                prop="addtime"
                header-align="center"
                align="center"
                sortable
                label="收藏时间">
                <template slot-scope="scope">
                  {{scope.row.addtime}}
                </template>
            </el-table-column>
            <el-table-column
                header-align="center"
                align="center"
                label="操作">
                <template slot-scope="scope">
                  <el-button v-if="isAuth('storeup','查看')" type="text" icon="el-icon-view" size="small" @click="viewDetail(scope.row)">查看详情</el-button>
                  <el-button v-if="isAuth('storeup','删除')" type="text" icon="el-icon-delete" size="small" @click="deleteHandler(scope.row.id)">删除</el-button>
                </template>
            </el-table-column>
        </el-table>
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
  </div>
</template>
<script>
export default {
  data() {
    return {
      searchForm: {
        name: "",
        tablename: ""
      },
      dataList: [],
      pageIndex: 1,
      pageSize: 10,
      totalPage: 0,
      dataListLoading: false,
      dataListSelections: [],
      showFlag: true,
    };
  },
  mounted() {
    this.getDataList();
  },
  methods: {
    // 获取图片完整URL
    getImageUrl(imageStr) {
      if (!imageStr) return '';
      let fileName = imageStr.split(',')[0].split('|')[0].trim();
      if (fileName.startsWith('http')) return fileName;
      return this.$base.url + 'upload/' + fileName;
    },
    search() {
      this.pageIndex = 1;
      this.getDataList();
    },
    reset() {
      this.searchForm.name = '';
      this.searchForm.tablename = '';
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
      if (this.searchForm.name) {
        params['name'] = `%${this.searchForm.name}%`;
      }
      if (this.searchForm.tablename) {
        params['tablename'] = this.searchForm.tablename;
      }
      this.$http({
        url: "storeup/page",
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
    // 查看详情
    viewDetail(row) {
      // 根据表名跳转到对应的详情页面
      const baseUrl = process.env.NODE_ENV === 'development' ? 'http://localhost:8080/springbootjlvpC/' : this.$storage.get('baseUrl');
      const detailUrl = `${baseUrl}front/front/pages/${row.tablename}/detail.html?id=${row.refid}`;
      window.open(detailUrl, '_blank');
    },
    // 删除
    deleteHandler(id) {
      var ids = id
        ? [Number(id)]
        : this.dataListSelections.map(item => {
            return Number(item.id);
          });
      this.$confirm(`确定进行[${id ? "删除" : "批量删除"}]操作?`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(() => {
        this.$http({
          url: "storeup/delete",
          method: "post",
          data: ids
        }).then(({ data }) => {
          if (data && data.code === 0) {
            this.$message({
              message: "操作成功",
              type: "success",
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
<style lang="scss" scoped>
</style>