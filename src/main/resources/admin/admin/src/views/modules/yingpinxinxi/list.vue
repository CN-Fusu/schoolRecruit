<template>
  <div class="main-content">
    <!-- 列表页 -->
    <div v-if="showFlag">
      <el-form :inline="true" :model="searchForm" class="form-content">
                                                              <el-form-item label="企业名称">
                <el-input v-model="searchForm.qiyemingcheng" 
                    placeholder="企业名称" clearable></el-input>
              </el-form-item>
                                                                                                                        <el-form-item label="用户名">
                <el-input v-model="searchForm.yonghuming" 
                    placeholder="用户名" clearable></el-input>
              </el-form-item>
                                                                                                                                <el-form-item>
          <el-button round @click="search()">查询</el-button>
          <el-button round @click="reset()">重置</el-button>
          <el-button
            v-if="isAuth('applications','新增')"
            type="primary"
            @click="addOrUpdateHandler()"
            round
          >新增</el-button>
          <el-button
            v-if="isAuth('applications','删除')"
            :disabled="dataListSelections.length <= 0"
            type="danger"
            @click="deleteHandler()"
            round
          >删除</el-button>
                  </el-form-item>
      </el-form>
      <div class="table-content">
        <el-table
            v-if="isAuth('applications','查看')"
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
                    prop="qiyebianhao"
                    header-align="center"
                    align="center"
                    sortable
                    label="企业编号">
                    <template slot-scope="scope">
                      {{scope.row.qiyebianhao}}
                    </template>
                </el-table-column>
                                                            <el-table-column
                    prop="qiyemingcheng"
                    header-align="center"
                    align="center"
                    sortable
                    label="企业名称">
                    <template slot-scope="scope">
                      {{scope.row.qiyemingcheng}}
                    </template>
                </el-table-column>
                                                            <el-table-column
                    prop="fuzeren"
                    header-align="center"
                    align="center"
                    sortable
                    label="负责人">
                    <template slot-scope="scope">
                      {{scope.row.fuzeren}}
                    </template>
                </el-table-column>
                                                            <el-table-column
                    prop="lianxidianhua"
                    header-align="center"
                    align="center"
                    sortable
                    label="联系电话">
                    <template slot-scope="scope">
                      {{scope.row.lianxidianhua}}
                    </template>
                </el-table-column>
                                                            <el-table-column
                    prop="zhaopingangwei"
                    header-align="center"
                    align="center"
                    sortable
                    label="招聘岗位">
                    <template slot-scope="scope">
                      {{scope.row.zhaopingangwei}}
                    </template>
                </el-table-column>
                                                            <el-table-column
                    prop="xingming"
                    header-align="center"
                    align="center"
                    sortable
                    label="姓名">
                    <template slot-scope="scope">
                      {{scope.row.xingming}}
                    </template>
                </el-table-column>
                                                            <el-table-column
                    prop="dianhua"
                    header-align="center"
                    align="center"
                    sortable
                    label="电话">
                    <template slot-scope="scope">
                      {{scope.row.dianhua}}
                    </template>
                </el-table-column>
                                                              <el-table-column prop="jianli" 
                    header-align="center"
                    align="center"
                    label="简历">
                    <template slot-scope="scope">
                      <div v-if="hasValidResume(scope.row.jianli)">
                        <el-button type="text" size="small" icon="el-icon-download" @click="downloadResume(scope.row.jianli)">下载</el-button>
                      </div>
                      <el-tag v-else type="info" size="small">未上传</el-tag>
                    </template>
                  </el-table-column>
                                                                                                                                              <el-table-column
                  prop="shhf"
                  header-align="center"
                  align="center"
                  sortable
                  label="审核回复">
              </el-table-column>
              <el-table-column
                  v-if="isAuth('applications','审核')"
                  prop="sfsh"
                  header-align="center"
                  align="center"
                  sortable
                  label="审核状态">
                  <template slot-scope="scope">
                    <el-tag :type="scope.row.sfsh=='已审核'?'success':'warning'" size="small" style="margin-right:10px">
                      {{scope.row.sfsh || '未审核'}}
                    </el-tag>
                    <el-button type="text" icon="el-icon-edit" size="small" @click="shDialog(scope.row)">审核</el-button>
                  </template>
              </el-table-column>
                        <el-table-column
                header-align="center"
                align="center"
                label="操作">
                <template slot-scope="scope">
                                <el-button v-if="isAuth('applications','查看')" type="text" icon="el-icon-edit" size="small" @click="addOrUpdateHandler(scope.row.id,'info')">详情</el-button>
                                                <el-button v-if="isAuth('applications','修改')" type="text" icon="el-icon-edit" size="small" @click="addOrUpdateHandler(scope.row.id)">修改</el-button>
                <el-button v-if="isAuth('applications','删除')" type="text" icon="el-icon-delete" size="small" @click="deleteHandler(scope.row.id)">删除</el-button>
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
    <add-or-update v-if="addOrUpdateFlag" :parent="this" ref="addOrUpdate"></add-or-update>

    
        <el-dialog
      title="审核"
      :visible.sync="sfshVisiable"
      width="50%">
      <el-form ref="form" :model="form" label-width="100px">
        <el-form-item label="审核状态">
          <el-select v-model="shForm.sfsh" placeholder="请选择审核状态">
            <el-option label="已审核" value="已审核"></el-option>
            <el-option label="未审核" value="未审核"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="内容">
          <el-select v-model="shForm.shhf" placeholder="请选择审核结果">
            <el-option label="邀请面试" value="邀请面试"></el-option>
            <el-option label="审核不通过" value="审核不通过"></el-option>
            <el-option label="待定" value="待定"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <span slot="footer" class="dialog-footer">
        <el-button @click="shDialog">取 消</el-button>
        <el-button type="primary" @click="shHandler">确 定</el-button>
      </span>
    </el-dialog>
    
    
  </div>
</template>
<script>
import AddOrUpdate from "./add-or-update";
export default {
  data() {
    return {
                                                                                                                                                                                                                                          searchForm: {
        key: ""
      },
      dataList: [],
      pageIndex: 1,
      pageSize: 10,
      totalPage: 0,
      dataListLoading: false,
      dataListSelections: [],
      showFlag: true,
      sfshVisiable: false,
      shForm: {},
      chartVisiable: false,
      addOrUpdateFlag:false,
          };
  },
  mounted() {
    this.init();
    this.getDataList();
  },
  filters: {
    htmlfilter: function (val) {
      return val.replace(/<[^>]*>/g).replace(/undefined/g,'');
    }
  },
  components: {
    AddOrUpdate,
      },
  methods: {
    // 检查简历字段是否有效
    hasValidResume(jianli) {
      // 严格检查：必须是非空字符串
      if (!jianli) return false;
      if (typeof jianli !== 'string') return false;
      const trimmed = jianli.trim();
      if (trimmed === '') return false;
      if (trimmed === 'null') return false;
      if (trimmed === 'undefined') return false;
      
      // 提取文件名（处理 serverFileName|originalFileName 格式）
      let fileName = trimmed;
      if (trimmed.includes('|')) {
        fileName = trimmed.split('|')[0].trim();
      }
      
      // 提取纯文件名（去掉路径）
      if (fileName.includes('/')) {
        const parts = fileName.split('/');
        fileName = parts[parts.length - 1];
      }
      
      // 检查文件名是否包含扩展名（必须有.号）
      if (!fileName.includes('.')) return false;
      
      // 检查文件名长度是否合理
      if (fileName.length < 5) return false; // 至少要有 "a.pdf" 这样的长度
      
      return true;
    },
    init () {
                                                                                                                                                                                                                                                                                                                                          },
    search() {
      this.pageIndex = 1;
      this.getDataList();
    },
    reset() {
      this.searchForm.qiyemingcheng = '';
      this.searchForm.yonghuming = '';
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
                                                                if(this.searchForm.qiyemingcheng!='' && this.searchForm.qiyemingcheng!=undefined){
            params['qiyemingcheng'] = '%' + this.searchForm.qiyemingcheng + '%'
          }
                                                                                                                              if(this.searchForm.yonghuming!='' && this.searchForm.yonghuming!=undefined){
            params['yonghuming'] = '%' + this.searchForm.yonghuming + '%'
          }
                                                                                                                                            this.$http({
        url: "yingpinxinxi/page",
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
    // 添加/修改
    addOrUpdateHandler(id,type) {
      this.showFlag = false;
      this.addOrUpdateFlag = true;
      this.crossAddOrUpdateFlag = false;
      if(type!='info'){
        type = 'else';
      }
      this.$nextTick(() => {
        this.$refs.addOrUpdate.init(id,type);
      });
    },
        // 审核窗口
    shDialog(row){
      this.sfshVisiable = !this.sfshVisiable;
      if(row){
        this.shForm = {
                    qiyebianhao: row.qiyebianhao,
                    qiyemingcheng: row.qiyemingcheng,
                    fuzeren: row.fuzeren,
                    lianxidianhua: row.lianxidianhua,
                    zhaopingangwei: row.zhaopingangwei,
                    yonghuming: row.yonghuming,
                    xingming: row.xingming,
                    dianhua: row.dianhua,
                    jianli: row.jianli,
                    sfsh: row.sfsh,
                    shhf: row.shhf,
                    id: row.id
        }
      }
    },
    // 审核
    shHandler(){
      this.$confirm(`确定操作?`, "提示", {
        confirmButtonText: "确定",
        cancelButtonText: "取消",
        type: "warning"
      }).then(() => {
        this.$http({
          url: "yingpinxinxi/update",
          method: "post",
          data: this.shForm
        }).then(({ data }) => {
          if (data && data.code === 0) {
            this.$message({
              message: "操作成功",
              type: "success",
              duration: 1500,
              onClose: () => {
                this.getDataList();
                this.shDialog();
                
                // 如果选择了"邀请面试"，弹出面试安排弹窗
                if (this.shForm.shhf === '邀请面试') {
                  this.showInterviewDialog(this.shForm);
                }
              }
            });
          } else {
            this.$message.error(data.msg);
          }
        });
      });
    },
    
    // 显示面试邀请对话框
    showInterviewDialog(resume) {
      this.$prompt(`
        <div style="text-align: left;">
          <h4 style="margin-bottom: 15px;">邀请 ${resume.xingming} 参加面试</h4>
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
          xingming: resume.xingming,
          jobTitle: resume.zhaopingangwei || '未指定职位',
          interviewType: document.getElementById('interviewType').value,
          interviewDate: document.getElementById('interviewDate').value.replace('T', ' ') + ':00',
          interviewLocation: document.getElementById('interviewLocation').value,
          interviewer: document.getElementById('interviewer').value,
          contactPhone: document.getElementById('contactPhone').value,
          interviewNotes: document.getElementById('interviewNotes').value
        };

        // 调用后端API发送面试邀请
        const response = await this.$http({
          url: '/interview_schedules/invite',
          method: 'post',
          data: interviewData
        });

        if (response.data && response.data.code === 0) {
          this.$message.success('面试邀请已发送');
        } else {
          this.$message.error(response.data.msg || '发送面试邀请失败');
        }
      }).catch(() => {
        // 用户取消了面试邀请
      });
    },
    // 下载简历
    downloadResume(fileUrl) {
      if (!fileUrl || fileUrl.trim() === '') {
        this.$message.warning('暂无简历文件');
        return;
      }
      
      // 处理文件URL（可能包含服务器文件名|原始文件名的格式）
      let downloadFileName = fileUrl.trim();
      
      // 如果包含|分隔符，提取原始文件名
      if (downloadFileName.includes('|')) {
        const parts = downloadFileName.split('|');
        downloadFileName = parts.length > 1 ? parts[1].trim() : parts[0].trim();
      }
      
      // 如果文件名包含路径，提取文件名
      if (downloadFileName.includes('/')) {
        downloadFileName = downloadFileName.substring(downloadFileName.lastIndexOf('/') + 1);
      }
      
      // 如果没有扩展名，默认为简历
      if (!downloadFileName.includes('.')) {
        downloadFileName = '简历';
      }
      
      // 创建下载链接
      const link = document.createElement('a');
      
      // 如果是完整的HTTP地址，直接使用
      if (fileUrl.startsWith('http://') || fileUrl.startsWith('https://')) {
        link.href = fileUrl;
      } else {
        // 如果是相对路径，添加base URL
        link.href = this.$base.url + fileUrl;
      }
      
      link.download = downloadFileName;
      link.target = '_blank';
      document.body.appendChild(link);
      link.click();
      document.body.removeChild(link);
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
          url: "yingpinxinxi/delete",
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
