<template>
  <div class="profile-container">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span class="header-title">个人资料管理</span>
        </div>
      </template>

      <!-- 基础信息板块 -->
      <div class="section-card">
        <div class="section-header">
          <h3 class="section-title">基础信息</h3>
          <div class="section-actions">
            <el-button
                v-if="!baseInfoEditing"
                type="primary"
                @click="startBaseInfoEdit"
                size="large"
            >
              <el-icon><Edit /></el-icon>
              编辑基础信息
            </el-button>

            <div v-if="baseInfoEditing" class="edit-actions">
              <el-button
                  @click="cancelBaseInfoEdit"
                  class="cancel-btn"
                  size="large"
              >
                <el-icon><Close /></el-icon>
                取消
              </el-button>

              <el-button
                  type="primary"
                  @click="saveBaseInfo"
                  class="save-btn"
                  size="large"
                  :loading="baseInfoLoading"
              >
                <el-icon><Check /></el-icon>
                保存基础信息
              </el-button>
            </div>
          </div>
        </div>

        <div class="section-content">
          <el-form
              :model="formData"
              :rules="formRules"
              ref="baseInfoFormRef"
              label-width="100px"
              class="compact-form"
          >
            <div class="form-grid">
              <!-- 头像上传区域 -->
              <div class="avatar-column">
                <el-form-item label="头 像：">
                  <div class="avatar-upload-container">
                    <el-upload
                        v-model:file-list="avatarFileList"
                        class="avatar-uploader"
                        action="http://localhost:9091/files/upload"
                        :limit="1"
                        :on-preview="handleAvatarPreview"
                        :on-remove="handleAvatarRemove"
                        :on-success="handleAvatarSuccess"
                        :before-upload="beforeAvatarUpload"
                        :disabled="!baseInfoEditing"
                        list-type="picture"
                        :headers="headers"
                    >
                      <el-button type="primary" :disabled="!baseInfoEditing">
                        <el-icon><Plus /></el-icon>
                        上传头像
                      </el-button>
                      <template #tip>
                        <div class="el-upload__tip">
                          支持 JPG、PNG 格式，大小不超过 2MB
                        </div>
                      </template>
                    </el-upload>
                  </div>
                </el-form-item>
              </div>

              <div class="form-column">
                <el-form-item label="账 号：" prop="username">
                  <el-input
                      v-model="formData.username"
                      placeholder="请输入账号"
                      :disabled="!baseInfoEditing"
                      size="large"
                  ></el-input>
                </el-form-item>

                <el-form-item label="姓 名：" prop="name">
                  <el-input
                      v-model="formData.name"
                      placeholder="请输入姓名"
                      :disabled="!baseInfoEditing"
                      size="large"
                  ></el-input>
                </el-form-item>

                <el-form-item label="电 话：" prop="phone">
                  <el-input
                      v-model="formData.phone"
                      placeholder="请输入电话"
                      :disabled="!baseInfoEditing"
                      size="large"
                  ></el-input>
                </el-form-item>

                <el-form-item label="邮 箱：" prop="email">
                  <el-input
                      v-model="formData.email"
                      placeholder="请输入邮箱"
                      :disabled="!baseInfoEditing"
                      size="large"
                  ></el-input>
                </el-form-item>
              </div>

            </div>
          </el-form>
        </div>
      </div>

      <!-- 密码修改板块 -->
      <div class="section-card">
        <div class="section-header">
          <h3 class="section-title">密码修改</h3>
          <div class="section-actions">
            <el-button
                v-if="!passwordEditing"
                type="primary"
                @click="startPasswordEdit"
                size="large"
            >
              <el-icon><Edit /></el-icon>
              修改密码
            </el-button>

            <div v-if="passwordEditing" class="edit-actions">
              <el-button
                  @click="cancelPasswordEdit"
                  class="cancel-btn"
                  size="large"
              >
                <el-icon><Close /></el-icon>
                取消
              </el-button>

              <el-button
                  type="primary"
                  @click="savePassword"
                  class="save-btn"
                  size="large"
                  :loading="passwordLoading"
              >
                <el-icon><Check /></el-icon>
                保存密码
              </el-button>
            </div>
          </div>
        </div>

        <div class="section-content">
          <el-form
              :model="passwordForm"
              :rules="passwordRules"
              ref="passwordFormRef"
              label-width="100px"
              class="compact-form"
          >
            <div class="form-grid">
              <div class="form-column">
                <el-form-item label="原密码：" prop="oldPassword">
                  <el-input
                      v-model="passwordForm.oldPassword"
                      type="password"
                      placeholder="请输入原密码"
                      :disabled="!passwordEditing"
                      show-password
                      size="large"
                  ></el-input>
                </el-form-item>

                <el-form-item label="新密码：" prop="newPassword">
                  <el-input
                      v-model="passwordForm.newPassword"
                      type="password"
                      placeholder="请输入新密码"
                      :disabled="!passwordEditing"
                      show-password
                      size="large"
                  ></el-input>
                </el-form-item>

                <el-form-item label="确认密码：" prop="confirmPassword">
                  <el-input
                      v-model="passwordForm.confirmPassword"
                      type="password"
                      placeholder="请确认新密码"
                      :disabled="!passwordEditing"
                      show-password
                      size="large"
                  ></el-input>
                </el-form-item>
              </div>
            </div>
          </el-form>
        </div>
      </div>

      <!-- 身份认证板块 -->
      <div class="section-card">
        <div class="section-header">
          <h3 class="section-title">
            身份认证
            <el-tag
                type="warning"
                v-if="formData.status === '待审核'"
                size="small"
                style="margin-left: 8px;"
            >待审核</el-tag>
            <el-tag
                type="success"
                v-if="formData.status === '审核通过'"
                size="small"
                style="margin-left: 8px;"
            >审核通过</el-tag>
            <el-tag
                type="danger"
                v-if="formData.status === '审核拒绝'"
                size="small"
                style="margin-left: 8px;"
            >审核拒绝</el-tag>
          </h3>
          <div class="section-actions">
            <el-button
                type="primary"
                @click="startIdentityEdit"
                size="large"
            >
              <el-icon><Edit /></el-icon>
              编辑认证信息
            </el-button>

            <div v-if="identityEditing" class="edit-actions">
              <el-button
                  @click="cancelIdentityEdit"
                  class="cancel-btn"
                  size="large"
              >
                <el-icon><Close /></el-icon>
                取消
              </el-button>

              <el-button
                  type="primary"
                  @click="saveIdentity"
                  class="save-btn"
                  size="large"
                  :loading="identityLoading"
              >
                <el-icon><Check /></el-icon>
                保存认证信息
              </el-button>
            </div>
          </div>
        </div>

        <div class="section-content">
          <el-form
              :model="formData"
              :rules="formRules"
              ref="identityFormRef"
              label-width="120px"
              class="compact-form"
          >
            <div class="form-grid">
              <div class="form-column">
                <el-form-item label="真实姓名：" prop="identityName">
                  <el-input
                      v-model="formData.identityName"
                      placeholder="请输入真实姓名"
                      :disabled="!identityEditing || formData.status === '审核通过'"
                      size="large"
                  ></el-input>
                </el-form-item>

                <el-form-item label="身份证号：" prop="identityNo">
                  <el-input
                      v-model="formData.identityNo"
                      placeholder="请输入身份证号"
                      :disabled="!identityEditing || formData.status === '审核通过'"
                      size="large"
                      maxlength="18"
                  ></el-input>
                </el-form-item>
              </div>

              <div class="form-column">
                <el-form-item label="身份证国徽面：">
                  <div class="id-card-upload">
                    <el-upload
                        v-model:file-list="frontIdCardFileList"
                        class="id-card-uploader"
                        action="http://localhost:9091/files/upload"
                        :limit="1"
                        :on-preview="handleIdCardPreview"
                        :on-remove="handleIdCardRemove"
                        :on-success="(res) => handleIdCardSuccess(res, 'front')"
                        :before-upload="beforeIdCardUpload"
                        :disabled="!identityEditing || formData.status === '审核通过'"
                        list-type="picture"
                        :headers="headers"
                    >
                      <el-button type="primary" :disabled="!identityEditing || formData.status === '审核通过'">
                        <el-icon><Plus /></el-icon>
                        上传国徽面
                      </el-button>
                    </el-upload>
                  </div>
                </el-form-item>

                <el-form-item label="身份证人像面：">
                  <div class="id-card-upload">
                    <el-upload
                        v-model:file-list="backIdCardFileList"
                        class="id-card-uploader"
                        action="http://localhost:9091/files/upload"
                        :limit="1"
                        :on-preview="handleIdCardPreview"
                        :on-remove="handleIdCardRemove"
                        :on-success="(res) => handleIdCardSuccess(res, 'back')"
                        :before-upload="beforeIdCardUpload"
                        :disabled="!identityEditing || formData.status === '审核通过'"
                        list-type="picture"
                        :headers="headers"
                    >
                      <el-button type="primary" :disabled="!identityEditing || formData.status === '审核通过'">
                        <el-icon><Plus /></el-icon>
                        上传人像面
                      </el-button>
                    </el-upload>
                  </div>
                </el-form-item>
              </div>
            </div>

            <div class="id-card-tip">
              <p>• 请上传清晰的身份证正反面照片</p>
              <p>• 支持 JPG、PNG 格式，大小不超过 2MB</p>
              <p>• 认证通过后信息将不可修改</p>
            </div>
          </el-form>
        </div>
      </div>
    </el-card>

    <!-- 图片预览对话框 -->
    <el-dialog v-model="previewVisible"  width="600px" center>
      <img :src="previewImageUrl" alt="预览图片" style="width: 100%; max-height: 500px; object-fit: contain;" />
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from "vue";
import { ElMessage } from "element-plus";
import { User, Edit, Close, Check, Picture, Plus } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import router from "@/router/index.js";

// 响应式数据
const baseInfoFormRef = ref();
const passwordFormRef = ref();
const identityFormRef = ref();

// 编辑状态
const baseInfoEditing = ref(false);
const passwordEditing = ref(false);
const identityEditing = ref(false);

// 加载状态
const baseInfoLoading = ref(false);
const passwordLoading = ref(false);
const identityLoading = ref(false);

// 预览相关
const previewVisible = ref(false);
const previewImageUrl = ref('');

// 文件列表
const avatarFileList = ref([]);
const frontIdCardFileList = ref([]);
const backIdCardFileList = ref([]);

// 上传请求头
const headers = reactive({
  // 如果需要token等认证信息，可以在这里添加
});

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
  password: '',
  points: 0,
  hours: 0,
  identityNo: '',
  identityFrontImg: '',
  identityBackImg: '',
  identityName: '',
  status: '',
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
  ],
  identityName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 10, message: '姓名长度在 2 到 10 个字符', trigger: 'blur' }
  ],
  identityNo: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /^\d{17}[\dXx]$/, message: '请输入正确的身份证号码', trigger: 'blur' }
  ]
};

// 密码验证规则
const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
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

  // 初始化文件列表
  if (user.avatar) {
    avatarFileList.value = [{
      name: '头像',
      url: user.avatar
    }];
  }

  if (user.identityFrontImg) {
    frontIdCardFileList.value = [{
      name: '身份证国徽面',
      url: user.identityFrontImg
    }];
  }

  if (user.identityBackImg) {
    backIdCardFileList.value = [{
      name: '身份证人像面',
      url: user.identityBackImg
    }];
  }
};

// 基础信息编辑
const startBaseInfoEdit = () => {
  baseInfoEditing.value = true;
};

const cancelBaseInfoEdit = () => {
  // 恢复原始数据
  formData.username = userData.original.username;
  formData.name = userData.original.name;
  formData.phone = userData.original.phone;
  formData.email = userData.original.email;
  formData.avatar = userData.original.avatar;

  // 重置头像文件列表
  if (userData.original.avatar) {
    avatarFileList.value = [{
      name: 'avatar',
      url: userData.original.avatar
    }];
  } else {
    avatarFileList.value = [];
  }

  baseInfoEditing.value = false;
};

const saveBaseInfo = async () => {
  try {
    baseInfoLoading.value = true;

    // 验证基础信息表单
    await baseInfoFormRef.value.validate();

    // 准备提交的数据
    const submitData = {
      id: userData.original.id,
      username: formData.username,
      name: formData.name,
      phone: formData.phone,
      email: formData.email,
      avatar: formData.avatar
    };

    // 调用API更新数据
    const res = await request.put('/organizer/update', submitData);

    if (res.code === '200') {
      // 更新sessionStorage
      const updatedUser = { ...userData.original, ...submitData };
      sessionStorage.setItem("user", JSON.stringify(updatedUser));
      userData.original = { ...updatedUser };

      baseInfoEditing.value = false;
      ElMessage.success('基础信息更新成功');
      location.reload()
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
    baseInfoLoading.value = false;
  }
};

// 密码编辑
const startPasswordEdit = () => {
  passwordEditing.value = true;
};

const cancelPasswordEdit = () => {
  passwordForm.oldPassword = '';
  passwordForm.newPassword = '';
  passwordForm.confirmPassword = '';
  passwordEditing.value = false;
};

const savePassword = async () => {
  try {
    passwordLoading.value = true;

    // 验证密码表单
    await passwordFormRef.value.validate();

    // 验证原密码是否正确
    if (userData.original.password !== passwordForm.oldPassword) {
      ElMessage.error('原密码错误');
      return;
    }

    // 准备提交的数据
    const submitData = {
      id: userData.original.id,
      password: passwordForm.newPassword
    };

    // 调用API更新密码
    const res = await request.put('/organizer/update', submitData);

    if (res.code === '200') {
      // 更新sessionStorage中的密码
      const updatedUser = { ...userData.original, password: passwordForm.newPassword };
      sessionStorage.setItem("user", JSON.stringify(updatedUser));
      userData.original = { ...updatedUser };

      // 重置密码表单
      passwordForm.oldPassword = '';
      passwordForm.newPassword = '';
      passwordForm.confirmPassword = '';

      passwordEditing.value = false;
      ElMessage.success('密码修改成功，请重新登录');
      await router.push('/login');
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
    passwordLoading.value = false;
  }
};

// 身份认证编辑
const startIdentityEdit = () => {
  identityEditing.value = true;
};

const cancelIdentityEdit = () => {
  // 恢复原始数据
  formData.identityName = userData.original.identityName;
  formData.identityNo = userData.original.identityNo;
  formData.identityFrontImg = userData.original.identityFrontImg;
  formData.identityBackImg = userData.original.identityBackImg;

  // 重置身份证文件列表
  if (userData.original.identityFrontImg) {
    frontIdCardFileList.value = [{
      name: 'identityFront',
      url: userData.original.identityFrontImg
    }];
  } else {
    frontIdCardFileList.value = [];
  }

  if (userData.original.identityBackImg) {
    backIdCardFileList.value = [{
      name: 'identityBack',
      url: userData.original.identityBackImg
    }];
  } else {
    backIdCardFileList.value = [];
  }

  identityEditing.value = false;
};

// 保存身份认证
const saveIdentity = async () => {
  try {
    identityLoading.value = true;

    // 验证身份认证表单
    await identityFormRef.value.validate();

    // 准备提交的数据
    const submitData = {
      id: userData.original.id,
      identityName: formData.identityName,
      identityNo: formData.identityNo,
      identityFrontImg: formData.identityFrontImg,
      identityBackImg: formData.identityBackImg,
      status: '待审核' // 提交认证后状态变为待审核
    };

    // 调用API更新数据
    const res = await request.put('/organizer/update', submitData);

    if (res.code === '200') {
      // 更新sessionStorage
      const updatedUser = { ...userData.original, ...submitData };
      sessionStorage.setItem("user", JSON.stringify(updatedUser));
      userData.original = { ...updatedUser };
      formData.status = '待审核';

      identityEditing.value = false;
      ElMessage.success('身份认证信息已提交，等待审核');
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
    identityLoading.value = false;
  }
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

// 身份证上传前验证
const beforeIdCardUpload = (file) => {
  const isImage = ['image/jpeg', 'image/png', 'image/jpg'].includes(file.type);
  const isLt2M = file.size / 1024 / 1024 < 2;

  if (!isImage) {
    ElMessage.error('身份证图片必须是 JPG/PNG 格式');
    return false;
  }
  if (!isLt2M) {
    ElMessage.error('身份证图片大小不能超过 2MB');
    return false;
  }
  return true;
};

// 头像上传成功
const handleAvatarSuccess = (res) => {
  formData.avatar = res.data;
  ElMessage.success('头像上传成功');
};

// 头像预览
const handleAvatarPreview = (file) => {
  previewImageUrl.value = file.url;
  previewVisible.value = true;
};

// 头像移除
const handleAvatarRemove = () => {
  formData.avatar = '';
  ElMessage.success('头像已移除');
};

// 身份证图片上传成功
const handleIdCardSuccess = (res, type) => {
  if (type === 'front') {
    formData.identityFrontImg = res.data;
    ElMessage.success('身份证国徽面上传成功');
  } else {
    formData.identityBackImg = res.data;
    ElMessage.success('身份证人像面上传成功');
  }
};

// 身份证图片预览
const handleIdCardPreview = (file) => {
  previewImageUrl.value = file.url;
  previewVisible.value = true;
};

// 身份证图片移除
const handleIdCardRemove = (file, fileList) => {
  // 根据文件列表判断移除的是哪个图片
  if (fileList.length === 0) {
    if (file.url === formData.identityFrontImg) {
      formData.identityFrontImg = '';
      ElMessage.success('身份证国徽面已移除');
    } else if (file.url === formData.identityBackImg) {
      formData.identityBackImg = '';
      ElMessage.success('身份证人像面已移除');
    }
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
  width: 1400px;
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

/* 板块卡片样式 */
.section-card {
  margin-bottom: 24px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  background-color: #f8f9fa;
  border-bottom: 1px solid #e4e7ed;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin: 0;
  display: flex;
  align-items: center;
}

.section-actions {
  display: flex;
  align-items: center;
}

.section-content {
  padding: 24px;
}

/* 表单网格布局 */
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr 1fr;
  gap: 30px;
  width: 100%;
}

.form-column {
  display: flex;
  flex-direction: column;
}

.avatar-column {
  display: flex;
  flex-direction: column;
  align-items: center;
}



/* 头像上传容器 */
.avatar-upload-container {
  margin-bottom: 10px;
}

/* 身份证上传样式 */
.id-card-upload {
  display: flex;
  justify-content: flex-start;
}



.id-card-tip {
  font-size: 12px;
  color: #909399;
  line-height: 1.5;
  margin-top: 10px;
  padding: 10px;
  background-color: #f8f9fa;
  border-radius: 4px;
}

.id-card-tip p {
  margin: 4px 0;
}

/* 编辑操作按钮 */
.edit-actions {
  display: flex;
  gap: 12px;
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
    max-width: 1400px;
  }
}

@media (max-width: 1200px) {
  .section-content {
    padding: 20px;
  }

  .form-grid {
    grid-template-columns: 1fr 1fr;
    gap: 30px;
  }
}

@media (max-width: 768px) {
  .profile-container {
    padding: 20px;
  }

  .section-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .section-actions {
    width: 100%;
    justify-content: flex-end;
  }

  .form-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }

  .edit-actions {
    width: 100%;
    justify-content: flex-end;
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

.id-card-uploader .el-upload {
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
}

.id-card-uploader .el-upload:hover {
  border-color: #409eff;
}

.el-upload__tip {
  font-size: 12px;
  color: #909399;
  margin-top: 7px;
}
</style>
