<template>
  <div>
    <el-form
      class="detail-form-content"
      ref="ruleForm"
      :model="ruleForm"
      :rules="rules"
      label-width="120px"
    >
      <el-row>
        <el-col :span="12">
          <el-form-item v-if="type!='info'" label="用户名" prop="yonghuming">
            <el-input v-model="ruleForm.yonghuming" 
                placeholder="用户名" clearable></el-input>
          </el-form-item>
          <div v-else>
            <el-form-item v-if="ruleForm.yonghuming" label="用户名" prop="yonghuming">
                <el-input v-model="ruleForm.yonghuming" 
                  placeholder="用户名" readonly></el-input>
            </el-form-item>
          </div>
        </el-col>
        <el-col :span="12">
          <el-form-item v-if="type!='info'" label="期望职位" prop="desiredPositions">
            <el-input v-model="ruleForm.desiredPositions" 
                placeholder="期望职位" clearable></el-input>
          </el-form-item>
          <div v-else>
            <el-form-item v-if="ruleForm.desiredPositions" label="期望职位" prop="desiredPositions">
                <el-input v-model="ruleForm.desiredPositions" 
                  placeholder="期望职位" readonly></el-input>
            </el-form-item>
          </div>
        </el-col>
        <el-col :span="12">
          <el-form-item v-if="type!='info'" label="期望薪资最低" prop="salaryMin">
            <el-input v-model="ruleForm.salaryMin" 
                placeholder="期望薪资最低" clearable></el-input>
          </el-form-item>
          <div v-else>
            <el-form-item v-if="ruleForm.salaryMin" label="期望薪资最低" prop="salaryMin">
                <el-input v-model="ruleForm.salaryMin" 
                  placeholder="期望薪资最低" readonly></el-input>
            </el-form-item>
          </div>
        </el-col>
        <el-col :span="12">
          <el-form-item v-if="type!='info'" label="期望薪资最高" prop="salaryMax">
            <el-input v-model="ruleForm.salaryMax" 
                placeholder="期望薪资最高" clearable></el-input>
          </el-form-item>
          <div v-else>
            <el-form-item v-if="ruleForm.salaryMax" label="期望薪资最高" prop="salaryMax">
                <el-input v-model="ruleForm.salaryMax" 
                  placeholder="期望薪资最高" readonly></el-input>
            </el-form-item>
          </div>
        </el-col>
        <el-col :span="12">
          <el-form-item v-if="type!='info'" label="期望地点" prop="desiredLocation">
            <el-input v-model="ruleForm.desiredLocation" 
                placeholder="期望地点" clearable></el-input>
          </el-form-item>
          <div v-else>
            <el-form-item v-if="ruleForm.desiredLocation" label="期望地点" prop="desiredLocation">
                <el-input v-model="ruleForm.desiredLocation" 
                  placeholder="期望地点" readonly></el-input>
            </el-form-item>
          </div>
        </el-col>
        <el-col :span="12">
          <el-form-item v-if="type!='info'" label="工作类型" prop="workType">
            <el-select v-model="ruleForm.workType" placeholder="请选择工作类型">
              <el-option label="全职" value="全职"></el-option>
              <el-option label="兼职" value="兼职"></el-option>
              <el-option label="实习" value="实习"></el-option>
            </el-select>
          </el-form-item>
          <div v-else>
            <el-form-item v-if="ruleForm.workType" label="工作类型" prop="workType">
                <el-input v-model="ruleForm.workType" 
                  placeholder="工作类型" readonly></el-input>
            </el-form-item>
          </div>
        </el-col>
      </el-row>
    </el-form>
    <div v-if="type!='info'" class="btn-content">
      <el-button @click="goBack()">返回</el-button>
      <el-button type="primary" @click="save()">保存</el-button>
    </div>
    <div v-else class="btn-content">
      <el-button @click="goBack()">返回</el-button>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      type: '',
      ruleForm: {
        yonghuming: '',
        qiwangzhiwei: '',
        qiwangxinzi: '',
        qiwangdidian: '',
        gongzuojingyan: '',
        jinengqiuqiu: ''
      },
      rules: {
        yonghuming: [
          { required: true, message: '请输入用户名', trigger: 'blur' }
        ],
        qiwangzhiwei: [
          { required: true, message: '请输入期望职位', trigger: 'blur' }
        ]
      }
    };
  },
  methods: {
    init(id, type) {
      this.type = type || '';
      if (id) {
        this.getInfo(id);
      } else {
        this.ruleForm = {
          yonghuming: '',
          qiwangzhiwei: '',
          qiwangxinzi: '',
          qiwangdidian: '',
          gongzuojingyan: '',
          jinengqiuqiu: ''
        };
      }
    },
    getInfo(id) {
      this.$http({
        url: `job-optimization/job-intentions/info/${id}`,
        method: 'get'
      }).then(({ data }) => {
        if (data && data.code === 0) {
          this.ruleForm = data.data;
        }
      });
    },
    // 保存
    save() {
      this.$refs['ruleForm'].validate((valid) => {
        if (valid) {
          this.$http({
            url: `job-optimization/job-intentions/${!this.ruleForm.id ? 'save' : 'update'}`,
            method: 'post',
            data: this.ruleForm
          }).then(({ data }) => {
            if (data && data.code === 0) {
              this.$message({
                message: '操作成功',
                type: 'success',
                duration: 1500,
                onClose: () => {
                  this.goBack();
                }
              });
            } else {
              this.$message.error(data.msg);
            }
          });
        }
      });
    },
    goBack() {
      this.$emit('refreshDataList');
      this.$parent.showFlag = true;
      this.$parent.addOrUpdateFlag = false;
    }
  }
};
</script>



