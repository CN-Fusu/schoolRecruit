<template>
  <div class="main-content">
    <!-- 列表页 -->
    <div v-if="!showFlag">
      <div class="table-content">
        <el-table :data="dataList" border v-loading="dataListLoading" style="width: 100%;">
          <el-table-column prop="id" header-align="center" align="center" sortable label="编号" width="80"></el-table-column>
          <el-table-column prop="name" header-align="center" align="center" sortable label="配置项" min-width="150"></el-table-column>
          <el-table-column header-align="center" align="center" sortable label="配置内容" min-width="200">
            <template slot-scope="scope">
              <div v-if="isImageConfig(scope.row)" style="display: flex; justify-content: center; align-items: center;">
                <img 
                  :src="scope.row.value" 
                  style="max-width: 100px; max-height: 60px; object-fit: cover; border-radius: 4px; border: 1px solid #ddd;"
                  @error="handleImageError"
                  :alt="scope.row.name"
                />
              </div>
              <div v-else class="text-value">
                {{ scope.row.value }}
              </div>
            </template>
          </el-table-column>
          <el-table-column
            fixed="right"
            header-align="center"
            align="center"
            width="150"
            label="操作"
          >
            <template slot-scope="scope">
              <el-button
                type="text"
                icon="el-icon-edit"
                size="small"
                @click="addOrUpdateHandler(scope.row)"
              >修改</el-button>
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
    <!-- 添加/修改页面  将父组件的search方法传递给子组件-->
    <add-or-update v-else :parent="this" ref="addOrUpdate"></add-or-update>
  </div>
</template>
<script>
import AddOrUpdate from "./add-or-update";
export default {
  data() {
    return {
      dataList: [],
      pageIndex: 1,
      pageSize: 10,
      totalPage: 0,
      dataListLoading: false,
      showFlag: false
    };
  },
  mounted() {
    this.getDataList();
  },
  components: {
    AddOrUpdate
  },
  methods: {
    search() {
      this.pageIndex = 1;
      this.getDataList();
    },
    // 获取数据列表
    getDataList() {
      this.dataListLoading = true;
      this.$http({
        url: this.$api.configpage,
        method: "get",
        params: {
          page: this.pageIndex,
          limit: this.pageSize,
          sort: 'id'
        }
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
    // 添加/修改
    addOrUpdateHandler(row) {
      this.showFlag = true;
      this.$nextTick(() => {
        this.$refs.addOrUpdate.init(row);
      });
    },
    // 判断是否为图片配置
    isImageConfig(row) {
      if (!row.name && !row.value) return false;
      
      // 根据名称判断
      if (row.name) {
        const name = row.name.toLowerCase();
        if (name.indexOf('picture') >= 0 || 
            name === 'homepage' ||
            name.indexOf('banner') >= 0 ||
            name.indexOf('logo') >= 0 ||
            name.indexOf('image') >= 0 ||
            name.indexOf('轮播') >= 0 ||
            name.indexOf('图片') >= 0) {
          return true;
        }
      }
      
      // 根据值判断（如果包含图片URL或文件扩展名）
      if (row.value && typeof row.value === 'string') {
        const value = row.value.toLowerCase();
        if (value.indexOf('upload/') >= 0 ||
            value.indexOf('.jpg') >= 0 ||
            value.indexOf('.png') >= 0 ||
            value.indexOf('.jpeg') >= 0 ||
            value.indexOf('.gif') >= 0 ||
            value.indexOf('.webp') >= 0 ||
            value.indexOf('.bmp') >= 0) {
          return true;
        }
      }
      
      return false;
    },
    // 处理图片加载错误
    handleImageError(event) {
      console.warn('图片加载失败:', event.target.src);
      event.target.style.display = 'none';
      // 可以在这里显示一个默认的占位图或错误提示
    }
  }
};
</script>
<style lang="scss" scoped>
.text-value {
  max-width: 200px;
  word-break: break-all;
  word-wrap: break-word;
  line-height: 1.4;
  padding: 8px;
}

.el-table .cell {
  padding: 8px 0;
}

// 图片预览样式
img {
  transition: transform 0.2s ease;
  cursor: pointer;
  
  &:hover {
    transform: scale(1.1);
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  }
}
</style>
