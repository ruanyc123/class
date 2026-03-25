<template>
  <div class="profile-container">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span class="header-title">个人资料管理</span>
        </div>
      </template>

      <div class="profile-content">
        <!-- 左侧头像区域 -->
        <div class="left-section">
          <div class="avatar-container">
            <el-upload
                class="avatar-uploader"
                action="http://localhost:9091/files/upload"
                :show-file-list="false"
                :on-success="handleAvatarSuccess"
                :before-upload="beforeAvatarUpload"
                :disabled="!isEditing"
            >
              <img v-if="formData.avatar" :src="formData.avatar" class="avatar" />
              <div v-else class="avatar-placeholder">
                <el-icon class="avatar-icon"><User /></el-icon>
                <span class="avatar-text">点击上传头像</span>
              </div>
            </el-upload>
            <p class="avatar-tip">支持 JPG、PNG 格式，大小不超过 2MB</p>
          </div>
        </div>

        <!-- 右侧表单区域 -->
        <div class="right-section">
          <div class="form-grid">
            <!-- 基础信息列 -->
            <div class="form-column">
              <h3 class="form-section-title">基础信息</h3>

              <el-form
                  :model="formData"
                  :rules="formRules"
                  ref="formRef"
                  label-width="100px"
                  class="compact-form"
              >
                <el-form-item label="账 号：" prop="username">
                  <el-input
                      v-model="formData.username"
                      placeholder="请输入账号"
                      :disabled="!isEditing"
                      size="large"
                  ></el-input>
                </el-form-item>

                <el-form-item label="姓 名：" prop="name">
                  <el-input
                      v-model="formData.name"
                      placeholder="请输入姓名"
                      :disabled="!isEditing"
                      size="large"
                  ></el-input>
                </el-form-item>

                <el-form-item label="电 话：" prop="phone">
                  <el-input
                      v-model="formData.phone"
                      placeholder="请输入电话"
                      :disabled="!isEditing"
                      size="large"
                  ></el-input>
                </el-form-item>

                <el-form-item label="邮 箱：" prop="email">
                  <el-input
                      v-model="formData.email"
                      placeholder="请输入邮箱"
                      :disabled="!isEditing"
                      size="large"
                  ></el-input>
                </el-form-item>
              </el-form>
            </div>

            <!-- 密码修改列 -->
            <div class="form-column">
              <h3 class="form-section-title">密码修改</h3>

              <el-form
                  :model="passwordForm"
                  :rules="passwordRules"
                  ref="passwordFormRef"
                  label-width="100px"
                  class="compact-form"
              >
                <el-form-item label="原密码：" prop="oldPassword">
                  <el-input
                      v-model="passwordForm.oldPassword"
                      type="password"
                      placeholder="请输入原密码"
                      :disabled="!isEditing"
                      show-password
                      size="large"
                  ></el-input>
                </el-form-item>

                <el-form-item label="新密码：" prop="newPassword">
                  <el-input
                      v-model="passwordForm.newPassword"
                      type="password"
                      placeholder="请输入新密码"
                      :disabled="!isEditing"
                      show-password
                      size="large"
                  ></el-input>
                </el-form-item>

                <el-form-item label="确认密码：" prop="confirmPassword">
                  <el-input
                      v-model="passwordForm.confirmPassword"
                      type="password"
                      placeholder="请确认新密码"
                      :disabled="!isEditing"
                      show-password
                      size="large"
                  ></el-input>
                </el-form-item>
              </el-form>
            </div>
          </div>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="action-buttons">
        <el-button
            v-if="!isEditing"
            type="primary"
            @click="startEdit"
            class="action-btn"
            size="large"
        >
          <el-icon><Edit /></el-icon>
          编辑资料
        </el-button>

        <div v-if="isEditing" class="edit-actions">
          <el-button
              @click="cancelEdit"
              class="action-btn cancel-btn"
              size="large"
          >
            <el-icon><Close /></el-icon>
            取消
          </el-button>

          <el-button
              type="primary"
              @click="saveProfile"
              class="action-btn save-btn"
              size="large"
              :loading="loading"
          >
            <el-icon><Check /></el-icon>
            保存更改
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import { User, Edit, Close, Check } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import router from "@/router/index.js";

// 响应式数据
const formRef = ref();
const passwordFormRef = ref();
const isEditing = ref(false);
const loading = ref(false);

// 用户数据
const userData = reactive({
  original: JSON.parse(sessionStorage.getItem("user") || "{}")
});

// 表单数据
const formData = reactive({
  username: '',
  name: '',
  phone: '',
  email: '',
  avatar: '',
  password: ''
});

// 密码表单数据
const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
});

// 表单验证规则
const formRules = {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 1, max: 16, message: '账号长度在 1 到 16 个字符', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
};

// 密码验证规则
const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (!value) {
          callback(new Error('请确认密码'));
        } else if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入密码不一致'));
        } else {
          callback();
        }
      },
      trigger: 'blur'
    }
  ]
};

// 初始化数据
const loadUserData = () => {
  const user = JSON.parse(sessionStorage.getItem("user") || "{}");
  Object.assign(formData, user);
  userData.original = { ...user };
};

// 开始编辑
const startEdit = () => {
  isEditing.value = true;
};

// 取消编辑
const cancelEdit = () => {
  Object.assign(formData, userData.original);
  passwordForm.oldPassword = '';
  passwordForm.newPassword = '';
  passwordForm.confirmPassword = '';
  isEditing.value = false;
};

// 头像上传前验证
const beforeAvatarUpload = (file) => {
  const isImage = ['image/jpeg', 'image/png', 'image/jpg'].includes(file.type);
  const isLt2M = file.size / 1024 / 1024 < 2;

  if (!isImage) {
    ElMessage.error('头像必须是 JPG/PNG 格式图片');
    return false;
  }
  if (!isLt2M) {
    ElMessage.error('头像大小不能超过 2MB');
    return false;
  }
  return true;
};

// 头像上传成功
const handleAvatarSuccess = (res) => {
  formData.avatar = res.data;
  ElMessage.success('头像上传成功');
};

// 保存资料
const saveProfile = async () => {
  try {
    loading.value = true;

    // 验证基础信息表单
    await formRef.value.validate();

    // 如果有修改密码，验证密码表单
    if (passwordForm.oldPassword || passwordForm.newPassword || passwordForm.confirmPassword) {
      await passwordFormRef.value.validate();

      // 验证原密码是否正确
      if (userData.original.password !== passwordForm.oldPassword) {
        ElMessage.error('原密码错误');
        return;
      }


      // 更新密码
      formData.password = passwordForm.newPassword;
    }

    // 调用API更新数据
    const res = await request.put('/admin/update', formData);

    if (res.code === '200') {
      const isPassword=passwordForm.oldPassword && passwordForm.newPassword && passwordForm.confirmPassword
      // 更新sessionStorage
      sessionStorage.setItem("user", JSON.stringify(formData));
      userData.original = { ...formData };

      // 重置密码表单
      passwordForm.oldPassword = '';
      passwordForm.newPassword = '';
      passwordForm.confirmPassword = '';

      isEditing.value = false;
      ElMessage.success('资料更新成功');
      if(isPassword){
        ElMessage.success('密码已修改，请重新登录');
        await router.push('/login');
      }
    } else {
      ElMessage.error(res.msg);
    }
  } catch (error) {
    if (error.fields) {
      ElMessage.error('请检查表单输入');
    } else {
      ElMessage.error(error.message || '保存失败');
    }
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  loadUserData();
});
</script>

<style scoped>
.profile-container {
  padding: 30px;
  min-height: calc(100vh - 60px);
  background-color: #f8f9fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.profile-card {
  width: 1500px;
  min-height: 700px;
  margin: 0 auto;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border: 1px solid #e4e7ed;
}

.card-header {
  text-align: center;
  padding: 24px 0;
  border-bottom: 1px solid #e4e7ed;
}

.header-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
}

.profile-content {
  display: flex;
  gap: 60px;
  padding: 40px 50px;
  min-height: 500px;
}

.left-section {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: flex-start;
  padding-top: 20px;
}

.avatar-container {
  text-align: center;
}

.avatar-uploader {
  margin-bottom: 20px;
}

.avatar {
  width: 180px;
  height: 180px;
  border-radius: 8px;
  object-fit: cover;
  border: 1px solid #e4e7ed;
}

.avatar-placeholder {
  width: 180px;
  height: 180px;
  border: 1px dashed #dcdfe6;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  cursor: pointer;
  background-color: #fafafa;
}

.avatar-placeholder:hover {
  border-color: #409eff;
}

.avatar-icon {
  font-size: 40px;
  color: #8c939d;
  margin-bottom: 12px;
}

.avatar-text {
  font-size: 14px;
  color: #606266;
}

.avatar-tip {
  font-size: 13px;
  color: #909399;
  margin: 0;
}

.right-section {
  flex: 2;
  display: flex;
  align-items: center;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 50px;
  width: 100%;
}

.form-column {
  display: flex;
  flex-direction: column;
}

.form-section-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 25px;
  padding-bottom: 8px;
  border-bottom: 1px solid #e4e7ed;
}

.compact-form {
  :deep(.el-form-item) {
    margin-bottom: 25px;
  }

  :deep(.el-form-item__label) {
    font-size: 14px;
    color: #606266;
    font-weight: 500;
  }

  :deep(.el-input) {
    font-size: 14px;
  }

  :deep(.el-input__inner) {
    height: 44px;
    border-radius: 6px;
  }
}

.action-buttons {
  display: flex;
  justify-content: center;
  padding: 30px 0;
  border-top: 1px solid #e4e7ed;
  margin-top: 20px;
}

.edit-actions {
  display: flex;
  gap: 20px;
}

.action-btn {
  width: 140px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-weight: 500;
  font-size: 14px;
  border-radius: 6px;
}

.cancel-btn {
  background-color: #ffffff;
  border-color: #dcdfe6;
  color: #606266;
}

.cancel-btn:hover {
  background-color: #f5f7fa;
  border-color: #c0c4cc;
}

.save-btn {
  background-color: #409eff;
  border-color: #409eff;
  color: white;
}

.save-btn:hover {
  background-color: #66b1ff;
  border-color: #66b1ff;
}

/* 响应式设计 */
@media (max-width: 1600px) {
  .profile-card {
    width: 95%;
    max-width: 1500px;
  }
}

@media (max-width: 1200px) {
  .profile-content {
    gap: 40px;
    padding: 30px 40px;
  }

  .form-grid {
    gap: 40px;
  }
}

@media (max-width: 768px) {
  .profile-container {
    padding: 20px;
  }

  .profile-content {
    flex-direction: column;
    gap: 40px;
    padding: 30px;
  }

  .form-grid {
    grid-template-columns: 1fr;
    gap: 40px;
  }

  .action-buttons {
    flex-direction: column;
    gap: 16px;
  }

  .edit-actions {
    width: 100%;
    justify-content: center;
  }

  .action-btn {
    width: 120px;
  }
}
</style>

<style>
.avatar-uploader .el-upload {
  border-radius: 8px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.avatar-uploader .el-upload:hover {
  border-color: #409eff;
}
</style>
