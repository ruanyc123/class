<template>
  <div >
    <div class="card">
      <div class="page-header">
        <h2>发布新活动</h2>
        <p>填写活动信息，创建新的志愿活动</p>
      </div>

      <el-form
          :model="form"
          :rules="rules"
          ref="formRef"
          label-width="120px"
          class="activity-form"
      >
        <!-- 基础信息 -->
        <div class="form-section">
          <div class="section-header">
            <el-icon><Document /></el-icon>
            <span>基础信息</span>
          </div>

          <div class="form-row">
            <el-form-item label="活动名称" prop="name" class="form-item">
              <el-input
                  v-model="form.name"
                  placeholder="请输入活动名称"
                  size="large"
                  clearable
              />
            </el-form-item>

            <el-form-item label="活动分类" prop="activityTypeId" class="form-item">
              <el-select
                  v-model="form.activityTypeId"
                  placeholder="请选择活动分类"
                  style="width: 100%"
                  size="large"
              >
                <el-option
                    v-for="item in activityTypeList"
                    :key="item.id"
                    :label="item.name"
                    :value="item.id"
                />
              </el-select>
            </el-form-item>
          </div>

          <el-form-item label="活动图片：" >
            <el-upload
                v-model:file-list="fileIdentityFrontList"
                class="upload-demo"
                action="http://localhost:9091/files/upload"
                :on-preview="handlePreview"
                :on-remove="handleImgRemove"
                :before-upload="beforeUpload"
                :on-success="handleImgSuccess"
                :on-error="handleError"
                list-type="picture"
                :limit="1"
                accept=".jpg,.jpeg,.png"
            >
              <el-button type="primary">点击上传</el-button>
              <template #tip>
                <div class="el-upload__tip">
                  支持 jpg、png 格式，大小不超过 2MB
                </div>
              </template>
            </el-upload>
            <!-- 图片预览组件 -->
            <el-image-viewer
                v-if="showPreview"
                :url-list="[previewImageUrl]"
                @close="closePreview"
            />
          </el-form-item>

          <el-form-item label="活动简介" prop="intro">
            <el-input
                v-model="form.intro"
                type="textarea"
                :rows="3"
                placeholder="请简要描述活动内容、目的和意义"
                maxlength="200"
                show-word-limit
            />
          </el-form-item>
        </div>

        <!-- 时间地点 -->
        <div class="form-section">
          <div class="section-header">
            <el-icon><Clock /></el-icon>
            <span>时间地点</span>
          </div>



          <div class="form-row">
            <el-form-item label="报名开始时间" prop="applyTime" class="form-item">
              <el-date-picker
                  v-model="form.applyTime"
                  type="datetime"
                  placeholder="选择报名开始时间"
                  format="YYYY-MM-DD HH:mm:ss"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  style="width: 100%"
                  size="large"
                  :disabled-date="applyDateDisabled"
              />
            </el-form-item>

            <el-form-item label="开始时间" prop="startTime" class="form-item">
              <el-date-picker
                  v-model="form.startTime"
                  type="datetime"
                  placeholder="选择开始时间"
                  format="YYYY-MM-DD HH:mm:ss"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  style="width: 100%"
                  size="large"
                  :disabled="!form.applyTime"
                  :disabled-date="startDateDisabled"
              />
            </el-form-item>

            <el-form-item label="结束时间" prop="endTime" class="form-item">
              <el-date-picker
                  v-model="form.endTime"
                  type="datetime"
                  placeholder="选择结束时间"
                  format="YYYY-MM-DD HH:mm:ss"
                  value-format="YYYY-MM-DD HH:mm:ss"
                  style="width: 100%"
                  size="large"
                  :disabled="!form.startTime"
                  :disabled-date="endDateDisabled"
              />
            </el-form-item>
          </div>

          <el-form-item label="活动地点" prop="address">
            <el-input
                v-model="form.address"
                placeholder="请输入详细的活动地址"
                size="large"
                clearable
            >
              <template #prefix>
                <el-icon><Location /></el-icon>
              </template>
            </el-input>
          </el-form-item>
        </div>

        <!-- 活动详情 -->
        <div class="form-section">
          <div class="section-header">
            <el-icon><InfoFilled /></el-icon>
            <span>活动详情</span>
          </div>

          <div class="form-row">
            <el-form-item label="活动积分" prop="points" class="form-item">
              <el-input-number
                  v-model="form.points"
                  :min="1"
                  :max="1000"
                  placeholder="积分"
                  size="large"
                  controls-position="right"
                  style="width: 100%"
              />
            </el-form-item>

            <el-form-item label="预计参与人数" prop="maxNum" class="form-item">
              <el-input-number
                  v-model="form.maxNum"
                  :min="1"
                  :max="1000"
                  placeholder="人数"
                  size="large"
                  controls-position="right"
                  style="width: 100%"
              />
            </el-form-item>

          </div>

          <el-form-item label="内容详情" prop="content">
            <div class="editor-container">
              <div id="editor" class="rich-editor"></div>
              <div class="editor-tips">
                <el-icon><InfoFilled /></el-icon>
                详细描述活动流程、注意事项、报名要求等信息
              </div>
            </div>
          </el-form-item>
        </div>

        <!-- 操作按钮 -->
        <div class="form-actions">
          <el-button
              type="primary"
              @click="handleSubmit"
              :loading="loading"
              size="large"
              class="submit-btn"
          >
            <el-icon><Check /></el-icon>
            {{ loading ? '提交中...' : '提交活动申请' }}
          </el-button>
          <el-button
              @click="handleReset"
              size="large"
              class="reset-btn"
          >
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, onBeforeUnmount, nextTick } from "vue"
import { ElMessage } from "element-plus"
import {
  Document,
  Clock,
  Location,
  InfoFilled,
  Plus,
  Delete,
  Check,
  Refresh
} from "@element-plus/icons-vue"
import request from "@/utils/request.js"
import E from "wangeditor"

// 响应式数据
const formRef = ref()
const loading = ref(false)
const editor = ref(null)
const fileIdentityFrontList = ref([])
// 表单数据
const form = reactive({
  name: '',
  img: '',
  activityTypeId: null,
  intro: '',
  startTime: '',
  endTime: '',
  applyTime: '',
  points: 10,
  address: '',
  maxNum: 50,
  status: '审核中',
  content: ''
})

// 验证规则
const rules = reactive({
  name: [
    { required: true, message: '请输入活动名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
  ],
  activityTypeId: [
    { required: true, message: '请选择活动分类', trigger: 'change' }
  ],
  intro: [
    { required: true, message: '请输入活动简介', trigger: 'blur' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ],
  applyTime: [
    { required: true, message: '请选择报名时间', trigger: 'change' }
  ],
  points: [
    { required: true, message: '请输入活动积分', trigger: 'blur' }
  ],
  address: [
    { required: true, message: '请输入活动地址', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入活动详情', trigger: 'blur' }
  ],
  maxNum: [
    { required: true, message: '请输入最大参加人数', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择活动状态', trigger: 'change' }
  ]
})

// 活动分类列表
const activityTypeList = ref([])
// 图片预览
const showPreview = ref(false);
const previewImageUrl = ref('');
// 方法定义
const beforeUpload = (file) => {
  const isJPGOrPNG = file.type === 'image/jpeg' || file.type === 'image/png'
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPGOrPNG) {
    ElMessage.error('图片只能是 JPG/PNG 格式!')
    return false
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return false
  }
  return true
}

const handleImgSuccess = (response) => {
  console.log('上传成功:', response)
  if (response.code === "200") {
    form.img=response.data
    console.log('上传成功:', form.img)
    ElMessage.success('图片上传成功')
  }
}

const handleError = () => {
  ElMessage.error('图片上传失败')
}

const handleImgRemove = () => {
  form.img = ''
  ElMessage.success('图片已删除')
}

const applyDateDisabled= (time) => {
  return time.getTime() < new Date().getTime()- 24 * 60 * 60 * 1000
}

const startDateDisabled= (time) => {
  if (!form.applyTime) return true
  return time.getTime() <= new Date(form.applyTime).getTime()
}

const endDateDisabled = (time) => {
  if (!form.startTime) return true
  return time.getTime() <= new Date(form.startTime).getTime()
}

// 初始化富文本编辑器
const initEditor = () => {
  if (editor.value) {
    editor.value.destroy()
  }

  editor.value = new E('#editor')
  editor.value.config.placeholder = '请输入活动详情内容...'
  editor.value.config.zIndex = 100
  editor.value.config.onchange = (newHtml) => {
    form.content = newHtml
  }
  editor.value.create()

  if (form.content) {
    editor.value.txt.html(form.content)
  }
}

// 加载活动分类
const loadActivityType = async () => {
  try {
    const res = await request.get("/activityType/selectAll")
    if (res.code === '200') {
      activityTypeList.value = res.data
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('加载活动分类失败')
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()

    if (!form.img) {
      ElMessage.error('请上传活动图片')
      return
    }

    loading.value = true

    const res = await request.post("/activity/add", form)

    if (res.code === '200') {
      ElMessage.success('活动发布申请成功')
      handleReset()
    } else {
      ElMessage.error(res.msg)
    }
  } catch (error) {
    ElMessage.error('表单验证失败，请检查输入')
  } finally {
    loading.value = false
  }
}

// 重置表单
const handleReset = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
  Object.assign(form, {
    name: '',
    activityTypeId: null,
    intro: '',
    startTime: '',
    endTime: '',
    applyTime: '',
    points: 10,
    address: '',
    maxNum: 50,
    status: '报名中',
    content: '',
    img: ''
  })
  fileIdentityFrontList.value=[]
  if (editor.value) {
    editor.value.txt.clear()
  }

  ElMessage.success('表单已重置')
}

// 生命周期
onMounted(() => {
  loadActivityType()
  nextTick(() => {
    initEditor()
  })
})

onBeforeUnmount(() => {
  if (editor.value) {
    editor.value.destroy()
  }
})

//预览
const handlePreview = (file) => {
  console.log('预览文件:', file)
  previewImageUrl.value = file.url || file.response?.data
  showPreview.value = true
}
//关闭预览
const closePreview = () => {
  showPreview.value = false;
  previewImageUrl.value = '';
};
</script>

<style scoped>
.page-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid #e8e8e8;
}

.page-header h2 {
  margin: 0 0 8px 0;
  font-size: 20px;
  color: #1a1a1a;
  font-weight: 600;
}

.page-header p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.activity-form {
  max-width: 100%;
}

.form-section {
  margin-bottom: 32px;
  padding: 24px;
  background: #ffffff;
  border-radius: 8px;
  border: 1px solid #e8e8e8;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.04);
}

.section-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 2px solid #ff0000;
  font-size: 16px;
  font-weight: 600;
  color: #1a1a1a;
}

.section-header .el-icon {
  margin-right: 8px;
  color: #ff0000;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

.form-item {
  margin-bottom: 0;
}

/* 上传区域样式 */
.avatar-uploader {
  width: 100%;
}

.upload-area {
  width: 100%;
  height: 120px;
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
  background: #fafafa;
}

.upload-area:hover {
  border-color: #ff0000;
  background: #f5f5f5;
}

.upload-icon {
  font-size: 28px;
  color: #8c939d;
  margin-bottom: 8px;
}

.upload-text {
  font-size: 14px;
  color: #666;
  margin-bottom: 4px;
}

.upload-tip {
  font-size: 12px;
  color: #999;
}

/* 图片预览 */
.image-preview {
  position: relative;
  width: 200px;
  border-radius: 6px;
  overflow: hidden;
}

.preview-image {
  width: 100%;
  height: 120px;
  border: 1px solid #e5e5e5;
}

.preview-actions {
  position: absolute;
  top: 8px;
  right: 8px;
}

.remove-btn {
  color: #ff4d4f;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 4px;
  padding: 4px 8px;
  font-size: 12px;
}

/* 富文本编辑器 */
.editor-container {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  overflow: hidden;
}

.rich-editor {
  min-height: 300px;
}

.editor-tips {
  padding: 12px;
  background: #f5f7fa;
  border-top: 1px solid #e4e7ed;
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 6px;
}

/* 操作按钮 */
.form-actions {
  text-align: center;
  padding: 24px;
  background: #ffffff;
  border-radius: 8px;
  border: 1px solid #e8e8e8;
  margin-top: 24px;
}

.submit-btn {
  min-width: 120px;
  background: #ff0000;
  border-color: #ff0000;
  padding: 0 24px;
}

.submit-btn:hover {
  background: #e60000;
  border-color: #e60000;
}

.reset-btn {
  min-width: 120px;
  padding: 0 24px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .form-row {
    grid-template-columns: 1fr;
  }

  .form-section {
    padding: 16px;
  }

  .form-actions {
    padding: 16px;
  }
}


</style>
