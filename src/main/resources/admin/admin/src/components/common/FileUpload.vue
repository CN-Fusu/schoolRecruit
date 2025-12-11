<template>
  <div>
    <!-- 上传文件组件 -->
    <el-upload
      ref="upload"
      :action="getActionUrl"
      :list-type="getListType"
      :multiple="multiple"
      :limit="limit"
      :headers="myHeaders"
      :file-list="fileList"
      :on-exceed="handleExceed"
      :on-preview="handleUploadPreview"
      :on-remove="handleRemove"
      :on-success="handleUploadSuccess"
      :on-error="handleUploadErr"
      :before-upload="handleBeforeUpload"
    >
      <i class="el-icon-plus" v-if="getListType === 'picture-card'"></i>
      <el-button size="small" type="primary" v-if="getListType === 'text'">
        <i class="el-icon-upload el-icon--right"></i>选择文件
      </el-button>
      <div slot="tip" class="el-upload__tip" style="color:#838fa1;">{{tip}}</div>
    </el-upload>
    
    <!-- 图片预览对话框 -->
    <el-dialog :visible.sync="dialogVisible" size="tiny" append-to-body v-if="isImageFile">
      <img width="100%" :src="dialogImageUrl" alt>
    </el-dialog>
    
    <!-- 文档预览对话框 -->
    <el-dialog title="文件预览" :visible.sync="documentDialogVisible" width="80%" append-to-body v-if="!isImageFile">
      <div class="document-preview">
        <div class="file-info">
          <i :class="getFileIcon(dialogDocumentUrl)" style="font-size: 48px; margin-right: 15px;"></i>
          <div>
            <h3>{{ currentFileName || getFileName(dialogDocumentUrl) }}</h3>
            <p>{{ getFileSize(dialogDocumentUrl) }}</p>
          </div>
        </div>
        <div class="file-actions" style="margin-top: 20px;">
          <el-button type="primary" @click="downloadFile(dialogDocumentUrl)">
            <i class="el-icon-download"></i> 下载文件
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>
<script>
import storage from "@/utils/storage";
import base from "@/utils/base";
export default {
  data() {
    return {
      // 查看大图
      dialogVisible: false,
      // 查看大图
      dialogImageUrl: "",
      // 文档预览对话框
      documentDialogVisible: false,
      // 文档预览URL
      dialogDocumentUrl: "",
      // 当前预览文件的原始名称
      currentFileName: "",
      // 组件渲染图片的数组字段，有特殊格式要求
      fileList: [],
      fileUrlList: [],
      myHeaders:{}
    };
  },
  props: ["tip", "action", "limit", "multiple", "fileUrls", "listType"],
  mounted() {
    this.init();
    this.myHeaders= {
      'Token':storage.get("Token")
    }
  },
  watch: {
    fileUrls: function(val, oldVal) {
      //   console.log("new: %s, old: %s", val, oldVal);
      this.init();
    }
  },
  computed: {
    // 计算属性的 getter
    getActionUrl: function() {
      // return base.url + this.action + "?token=" + storage.get("token");
      return `/${this.$base.name}/` + this.action;
    },
    // 根据文件类型决定列表类型
    getListType: function() {
      // 优先使用外部传入的listType
      if (this.listType) {
        return this.listType;
      }
      // 如果tip中包含简历、文档等关键词，使用text类型
      if (this.tip && (this.tip.includes('简历') || this.tip.includes('文档') || this.tip.includes('文件'))) {
        return 'text';
      }
      return 'picture-card';
    },
    // 判断是否为图片文件
    isImageFile: function() {
      if (!this.dialogImageUrl && !this.dialogDocumentUrl) return true;
      const url = this.dialogImageUrl || this.dialogDocumentUrl;
      const imageExts = ['.jpg', '.jpeg', '.png', '.gif', '.bmp', '.webp'];
      return imageExts.some(ext => url.toLowerCase().includes(ext));
    }
  },
  methods: {
    // 初始化
    init() {
      if (this.fileUrls && this.fileUrls.trim()) {
        let fileArray = [];
        let urlArray = [];
        
        // 按逗号分隔多个文件
        const files = this.fileUrls.split(",").filter(f => f.trim());
        
        files.forEach((fileStr, index) => {
          let url, name;
          
          // 检查是否包含原始文件名信息（格式：服务器文件名|原始文件名）
          if (fileStr.includes('|')) {
            const parts = fileStr.split('|');
            const serverFileName = parts[0].trim();
            const originalFileName = parts[1].trim();
            
            // 如果服务器文件名已经是完整URL，直接使用
            if (serverFileName.startsWith('http')) {
              url = serverFileName;
            } else {
              // 否则构建完整URL
              url = this.$base.url + "upload/" + serverFileName;
            }
            name = originalFileName;
          } else {
            // 兼容旧格式：直接是文件名或完整URL
            const item = fileStr.trim();
            
            // 如果是完整URL，直接使用
            if (item.startsWith('http')) {
              url = item;
              name = item.split('/').pop() || `文件${index + 1}`;
            } else {
              // 如果只是文件名，构建完整URL
              url = this.$base.url + "upload/" + item;
              name = item;
            }
          }
          
          urlArray.push(url);
          fileArray.push({
            name: name,
            url: url
          });
        });
        
        this.fileUrlList = urlArray;
        this.setFileList(fileArray);
      } else {
        // 清空文件列表
        this.fileList = [];
        this.fileUrlList = [];
      }
    },
    handleBeforeUpload(file) {
	
    },
    // 上传文件成功后执行
    handleUploadSuccess(res, file, fileList) {
      if (res && res.code === 0) {
        const uploadedFile = fileList[fileList.length - 1];
        uploadedFile["url"] = this.$base.url + "upload/" + file.response.file;
        // 保持原始文件名用于显示
        uploadedFile.name = file.name;
        this.setFileList(fileList);
        
        // 构建包含原始文件名的数据格式：服务器文件名|原始文件名
        const fileWithOriginalName = file.response.file + "|" + file.name;
        this.$emit("change", fileWithOriginalName);
      } else {
        this.$message.error(res.msg);
      }
    },
    // 图片上传失败
    handleUploadErr(err, file, fileList) {
      this.$message.error("文件上传失败");
    },
    // 移除图片
    handleRemove(file, fileList) {
      this.setFileList(fileList);
      this.$emit("change", this.fileUrlList.join(","));
    },
    // 查看文件（图片或文档）
    handleUploadPreview(file) {
      const imageExts = ['.jpg', '.jpeg', '.png', '.gif', '.bmp', '.webp'];
      const isImage = imageExts.some(ext => file.url.toLowerCase().includes(ext));
      
      if (isImage) {
        this.dialogImageUrl = file.url;
        this.dialogVisible = true;
      } else {
        this.dialogDocumentUrl = file.url;
        this.currentFileName = file.name; // 保存原始文件名
        this.documentDialogVisible = true;
      }
    },
    // 限制图片数量
    handleExceed(files, fileList) {
      this.$message.warning(`最多上传${this.limit}张图片`);
    },
    // 重新对fileList进行赋值
    setFileList(fileList) {
      var fileArray = [];
      var fileUrlArray = [];
      // 静态资源已配置为公开访问，不需要token
      fileList.forEach(function(item, index) {
        var url = item.url.split("?")[0];
        var name = item.name;
        var file = {
          name: name,
          url: url
        };
        fileArray.push(file);
        fileUrlArray.push(url);
      });
      this.fileList = fileArray;
      this.fileUrlList = fileUrlArray;
    },
    
    // 获取文件图标
    getFileIcon(url) {
      if (!url) return 'el-icon-document';
      
      const fileName = url.toLowerCase();
      if (fileName.includes('.pdf')) {
        return 'el-icon-document';
      } else if (fileName.includes('.doc') || fileName.includes('.docx')) {
        return 'el-icon-document';
      } else if (fileName.includes('.txt')) {
        return 'el-icon-tickets';
      } else if (fileName.includes('.xls') || fileName.includes('.xlsx')) {
        return 'el-icon-s-grid';
      } else {
        return 'el-icon-document';
      }
    },
    
    // 获取文件名
    getFileName(url) {
      if (!url) return '';
      return url.split('/').pop() || '未知文件';
    },
    
    // 获取文件大小（模拟）
    getFileSize(url) {
      // 这里可以根据实际需求实现文件大小获取
      return '文件大小未知';
    },
    
    
    // 下载文件
    downloadFile(url) {
      if (url) {
        const link = document.createElement('a');
        link.href = url;
        // 使用保存的原始文件名，如果没有则从URL提取
        link.download = this.currentFileName || this.getFileName(url);
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
      }
    }
  }
};
</script>
<style lang="scss" scoped>
.document-preview {
  .file-info {
    display: flex;
    align-items: center;
    padding: 20px;
    background: #f5f7fa;
    border-radius: 8px;
    
    h3 {
      margin: 0 0 8px 0;
      font-size: 16px;
      color: #303133;
    }
    
    p {
      margin: 0;
      color: #909399;
      font-size: 12px;
    }
  }
  
  .file-actions {
    text-align: center;
    
    .el-button {
      margin: 0 8px;
    }
  }
}

// 文档列表样式优化
.el-upload-list--text {
  .el-upload-list__item {
    border: 1px solid #e4e7ed;
    border-radius: 6px;
    padding: 10px;
    margin-bottom: 8px;
    
    &:hover {
      background-color: #f5f7fa;
    }
  }
}
</style>
