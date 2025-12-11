<template>
  <el-dialog
    :title="type === 'info' ? '详情' : (!dataForm.id ? '新增' : '修改')"
    :close-on-click-modal="false"
    :visible.sync="visible"
    @close="handleClose">
    <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" label-width="120px">
      <el-form-item label="求职者姓名" prop="xingming">
        <el-input v-model="dataForm.xingming" placeholder="求职者姓名" :disabled="type === 'info'"></el-input>
      </el-form-item>
      <el-form-item label="企业编号" prop="qiyebianhao">
        <el-input v-model="dataForm.qiyebianhao" placeholder="企业编号" :disabled="true"></el-input>
      </el-form-item>
      <el-form-item label="职位名称" prop="jobTitle">
        <el-input v-model="dataForm.jobTitle" placeholder="职位名称" :disabled="type === 'info'"></el-input>
      </el-form-item>
      <el-form-item label="面试类型" prop="interviewType">
        <el-select v-model="dataForm.interviewType" placeholder="请选择面试类型" :disabled="type === 'info'">
          <el-option label="现场面试" value="现场面试"></el-option>
          <el-option label="视频面试" value="视频面试"></el-option>
          <el-option label="电话面试" value="电话面试"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="面试时间" prop="interviewDate">
        <el-date-picker
          v-model="dataForm.interviewDate"
          type="datetime"
          placeholder="选择面试时间"
          format="yyyy-MM-dd HH:mm:ss"
          value-format="yyyy-MM-dd HH:mm:ss"
          :disabled="type === 'info'">
        </el-date-picker>
      </el-form-item>
      <el-form-item label="面试地点" prop="interviewLocation">
        <el-input v-model="dataForm.interviewLocation" placeholder="面试地点或视频会议链接" :disabled="type === 'info'"></el-input>
      </el-form-item>
      <el-form-item label="面试官" prop="interviewer">
        <el-input v-model="dataForm.interviewer" placeholder="面试官姓名" :disabled="type === 'info'"></el-input>
      </el-form-item>
      <el-form-item label="联系电话" prop="contactPhone">
        <el-input v-model="dataForm.contactPhone" placeholder="联系电话" :disabled="type === 'info'"></el-input>
      </el-form-item>
      <el-form-item label="面试状态" prop="status">
        <el-select v-model="dataForm.status" placeholder="请选择面试状态" :disabled="type === 'info'">
          <el-option label="待面试" value="待面试"></el-option>
          <el-option label="已完成" value="已完成"></el-option>
          <el-option label="已取消" value="已取消"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="面试结果" prop="result" v-if="type === 'info' || dataForm.status === '已完成'">
        <el-select v-model="dataForm.result" placeholder="请选择面试结果" :disabled="type === 'info'">
          <el-option label="通过" value="通过"></el-option>
          <el-option label="未通过" value="未通过"></el-option>
          <el-option label="待定" value="待定"></el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="面试备注" prop="interviewNotes">
        <el-input
          v-model="dataForm.interviewNotes"
          type="textarea"
          :rows="3"
          placeholder="面试相关备注信息"
          :disabled="type === 'info'">
        </el-input>
      </el-form-item>
      <el-form-item label="面试反馈" prop="feedback" v-if="type === 'info' || dataForm.status === '已完成'">
        <el-input
          v-model="dataForm.feedback"
          type="textarea"
          :rows="3"
          placeholder="面试反馈信息"
          :disabled="type === 'info'">
        </el-input>
      </el-form-item>
    </el-form>
    <span slot="footer" class="dialog-footer">
      <el-button @click="visible = false">{{ type === 'info' ? '关闭' : '取消' }}</el-button>
      <el-button v-if="type !== 'info'" type="primary" @click="dataFormSubmit()">确定</el-button>
    </span>
  </el-dialog>
</template>

<script>
export default {
  data () {
    return {
      visible: false,
      type: '',
      dataForm: {
        id: 0,
        yonghuming: '',
        xingming: '',
        qiyebianhao: '',
        jobTitle: '',
        interviewType: '',
        interviewDate: '',
        interviewLocation: '',
        interviewer: '',
        contactPhone: '',
        interviewNotes: '',
        status: '待面试',
        result: '',
        feedback: ''
      },
      dataRule: {
        xingming: [
          { required: true, message: '求职者姓名不能为空', trigger: 'blur' }
        ],
        jobTitle: [
          { required: true, message: '职位名称不能为空', trigger: 'blur' }
        ],
        interviewType: [
          { required: true, message: '面试类型不能为空', trigger: 'change' }
        ],
        interviewDate: [
          { required: true, message: '面试时间不能为空', trigger: 'change' }
        ],
        interviewLocation: [
          { required: true, message: '面试地点不能为空', trigger: 'blur' }
        ],
        interviewer: [
          { required: true, message: '面试官不能为空', trigger: 'blur' }
        ]
      }
    }
  },
  methods: {
    init (id, type) {
      this.dataForm.id = id || 0
      this.type = type || ''
      this.visible = true
      this.$nextTick(() => {
        this.$refs['dataForm'].resetFields()
        
        // 设置当前企业编号
        this.dataForm.qiyebianhao = this.$storage.get('adminName') || ''
        
        if (this.dataForm.id) {
          this.$http({
            url: `/interview_schedules/info/${this.dataForm.id}`,
            method: 'get'
          }).then(({data}) => {
            if (data && data.code === 0) {
              this.dataForm.yonghuming = data.data.yonghuming
              this.dataForm.xingming = data.data.xingming
              this.dataForm.qiyebianhao = data.data.qiyebianhao
              this.dataForm.jobTitle = data.data.jobTitle
              this.dataForm.interviewType = data.data.interviewType
              this.dataForm.interviewDate = data.data.interviewDate
              this.dataForm.interviewLocation = data.data.interviewLocation
              this.dataForm.interviewer = data.data.interviewer
              this.dataForm.contactPhone = data.data.contactPhone
              this.dataForm.interviewNotes = data.data.interviewNotes
              this.dataForm.status = data.data.status
              this.dataForm.result = data.data.result
              this.dataForm.feedback = data.data.feedback
            }
          })
        } else {
          // 新增时，检查是否有从前台传来的求职者信息
          const inviteSeekerInfo = localStorage.getItem('inviteSeekerInfo')
          if (inviteSeekerInfo) {
            try {
              const seekerInfo = JSON.parse(inviteSeekerInfo)
              this.dataForm.yonghuming = seekerInfo.yonghuming || ''
              this.dataForm.xingming = seekerInfo.xingming || ''
              this.dataForm.contactPhone = seekerInfo.dianhua || ''
              this.dataForm.jobTitle = seekerInfo.gangweileibie || ''
              
              // 清除已使用的信息
              localStorage.removeItem('inviteSeekerInfo')
              
              this.$message.success(`已自动填充求职者信息：${seekerInfo.xingming}`)
            } catch (e) {
              console.error('解析求职者信息失败:', e)
            }
          }
        }
      })
    },
    // 弹窗关闭时的处理
    handleClose() {
      this.visible = false
      this.$emit('refreshDataList')
    },
    // 表单提交
    dataFormSubmit () {
      this.$refs['dataForm'].validate((valid) => {
        if (valid) {
          this.$http({
            url: `/interview_schedules/${!this.dataForm.id ? 'save' : 'update'}`,
            method: 'post',
            data: {
              'id': this.dataForm.id || undefined,
              'yonghuming': this.dataForm.yonghuming,
              'xingming': this.dataForm.xingming,
              'qiyebianhao': this.dataForm.qiyebianhao,
              'jobTitle': this.dataForm.jobTitle,
              'interviewType': this.dataForm.interviewType,
              'interviewDate': this.dataForm.interviewDate,
              'interviewLocation': this.dataForm.interviewLocation,
              'interviewer': this.dataForm.interviewer,
              'contactPhone': this.dataForm.contactPhone,
              'interviewNotes': this.dataForm.interviewNotes,
              'status': this.dataForm.status,
              'result': this.dataForm.result,
              'feedback': this.dataForm.feedback
            }
          }).then(({data}) => {
            if (data && data.code === 0) {
              this.$message({
                message: '操作成功',
                type: 'success',
                duration: 1500,
                onClose: () => {
                  this.visible = false
                  this.$emit('refreshDataList')
                }
              })
            } else {
              this.$message.error(data.msg)
            }
          })
        }
      })
    }
  }
}
</script>



