<template>
  <div class="card">
    <el-input v-model="data.name" style="width: 240px;margin-left: 10px;" prefix-icon="Search" placeholder="请输入活动名称查询" clearable/>
    <el-select v-model="data.status" style="width: 240px;margin-left: 10px;" placeholder="请选择活动状态" clearable>
      <el-option label="筹备中" value="筹备中"></el-option>
      <el-option label="报名中" value="报名中"></el-option>
      <el-option label="进行中" value="进行中"></el-option>
    </el-select>
    <el-button type="primary" plain style="margin-left: 10px" @click="load">查 询</el-button>
    <el-button type="warning" plain style="margin-left: 10px" @click="clean">重 置</el-button>
  </div>

  <div class="card">
    <el-table :data="data.tableData" style="width: 100%"
              border stripe
              size="large">
      <el-table-column prop="name" label="活动名称" show-overflow-tooltip></el-table-column>
      <el-table-column prop="activityTypeName" label="活动类型" align="center" />
      <el-table-column prop="address" label="活动地点" show-overflow-tooltip></el-table-column>
      <el-table-column property="startTime" label="开始时间" align="center"/>
      <el-table-column property="endTime" label="结束时间" align="center" />
      <el-table-column prop="status" label="活动状态" align="center">
        <template v-slot="scope">
          <el-tag v-if="scope.row.status==='筹备中'" type="success">{{ scope.row.status }}</el-tag>
          <el-tag v-if="scope.row.status==='报名中'" type="primary">{{ scope.row.status }}</el-tag>
          <el-tag v-if="scope.row.status==='进行中'" type="warning">{{ scope.row.status }}</el-tag>
          <el-tag v-if="scope.row.status==='已结束'" type="info">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操 作" width="300px" align="center">
        <template #default="scope">
          <el-button type="primary" plain
                     :disabled="!['进行中'].includes(scope.row.status)"
                     @click="showQRCode(scope.row, 'signIn')">
            签到码
          </el-button>
          <el-button type="success" plain
                     :disabled="!['进行中'].includes(scope.row.status)"
                     @click="showQRCode(scope.row, 'signOut')">
            签退码
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>

  <div class="card" v-if="data.total">
    <el-pagination background layout="total,prev, pager, next"
                   :total="data.total"
                   :page-size="data.pageSize"
                   @size-change="handleSizeChange"
                   @current-change="handleCurrentChange"
                   :current-page="data.pageNum"
    />
  </div>

  <!-- 二维码对话框 -->
  <el-dialog
      v-model="data.qrVisible"
      :title="data.qrTitle"
      width="450px"
      destroy-on-close
      :before-close="closeQRDialog"
  >
    <div style="text-align: center; padding: 20px;">
      <div v-if="data.loading" style="padding: 100px 0;">
        <el-loading-spinner :size="50"></el-loading-spinner>
        <p style="margin-top: 20px;">正在生成二维码...</p>
      </div>
      <div v-else>
        <!-- 倒计时提示 -->
        <div style="background: #f0f9ff; padding: 10px; border-radius: 5px; margin-bottom: 15px;">
          <el-icon><Clock /></el-icon>
          <span style="margin-left: 8px; color: #409EFF; font-weight: bold;">
            二维码将在 {{ data.countdown }} 秒后刷新
          </span>
        </div>

        <!-- 二维码图片 -->
        <img :src="data.qrCodeImage" alt="二维码"
             style="width: 300px; height: 300px; border: 2px solid #e0e0e0; border-radius: 8px;">

        <!-- 提示信息 -->
        <p style="margin-top: 20px; color: #666; font-size: 14px;">
          <el-icon><InfoFilled /></el-icon>
          {{ data.qrTip }}
        </p>

        <!-- 活动信息 -->
        <p style="margin-top: 10px; color: #999; font-size: 12px;">
          活动：{{ data.currentActivity?.name }}
        </p>
        <p style="margin-top: 5px; color: #999; font-size: 12px;">
          地点：{{ data.currentActivity?.address }}
        </p>

        <!-- 警告提示 -->
        <el-alert
            title="安全提示"
            type="warning"
            description="二维码每分钟自动刷新，截图无效，请勿截屏分享"
            show-icon
            style="margin-top: 15px;"
            :closable="false"
        />
      </div>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="refreshQRCode" :loading="data.loading">
          <el-icon><Refresh /></el-icon>
          立即刷新
        </el-button>
        <el-button type="primary" @click="data.qrVisible = false">关 闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import {onMounted, onUnmounted, reactive, ref} from "vue";
import {ElMessage} from "element-plus";
import {Clock, InfoFilled, Refresh} from "@element-plus/icons-vue";
import request from "@/utils/request.js";

const data = reactive({
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  name: '',
  status: '',
  qrVisible: false,
  qrTitle: '',
  qrCodeImage: '',
  qrTip: '',
  loading: false,
  currentActivity: null,
  user: JSON.parse(sessionStorage.getItem("user") || "{}"),
  countdown: 60, // 倒计时（秒）
  timer: null, // 定时器
  expireTimer: null // 过期定时器
})

const formRef = ref()

// 加载数据 - 只展示当前组织者的活动
const load = () => {
  request.get("/activity/selectPage", {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name,
      status: data.status,
      organizerId: data.user.id
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data.list
      data.total = res.data.total
      data.pageNum = res.data.pageNum
      data.pageSize = res.data.pageSize
    }
  })
}

onMounted(() => {
  load()
})

// 组件卸载时清理定时器
onUnmounted(() => {
  if (data.timer) clearInterval(data.timer)
  if (data.expireTimer) clearTimeout(data.expireTimer)
})

// 重置查询
const clean = () => {
  data.name = ''
  data.status = ''
  load()
}

// 显示二维码
const showQRCode = (row, type) => {
  data.currentActivity = row
  data.qrTitle = type === 'signIn' ? '活动签到码' : '活动签退码'
  data.qrTip = type === 'signIn' ?
    '请志愿者使用手机扫描二维码进行签到' :
    '请志愿者使用手机扫描二维码进行签退'
  data.qrVisible = true

  generateQRCode(type)

  // 启动倒计时
  startCountdown(type)
}

// 生成二维码
const generateQRCode = (type) => {
  data.loading = true
  data.qrCodeImage = ''

  request.post("/qrCode/generate", {
    activityId: data.currentActivity.id,
    type: type
  }).then(res => {
    if (res.code === '200') {
      data.qrCodeImage = res.data.qrCode

      // 设置过期时间（提前 5 秒刷新）
      const refreshTime = (res.data.expireTime - res.data.currentTime - 5000)
      if (refreshTime > 0) {
        data.expireTimer = setTimeout(() => {
          ElMessage.warning('二维码即将过期，正在自动刷新...')
          generateQRCode(type)
        }, refreshTime)
      }
    } else {
      ElMessage.error(res.msg || '二维码生成失败')
    }
  }).catch(err => {
    console.error(err)
    ElMessage.error('二维码生成失败')
  }).finally(() => {
    data.loading = false
  })
}

// 启动倒计时
const startCountdown = (type) => {
  // 清除之前的定时器
  if (data.timer) clearInterval(data.timer)
  if (data.expireTimer) clearTimeout(data.expireTimer)

  data.countdown = 60

  data.timer = setInterval(() => {
    data.countdown--

    if (data.countdown <= 0) {
      // 倒计时结束，自动刷新
      generateQRCode(type)
      data.countdown = 60
    }
  }, 1000)
}

// 手动刷新二维码
const refreshQRCode = () => {
  if (data.currentActivity) {
    const type = data.qrTitle.includes('签到') ? 'signIn' : 'signOut'
    generateQRCode(type)
    data.countdown = 60
    ElMessage.success('二维码已刷新')
  }
}

// 关闭二维码对话框
const closeQRDialog = () => {
  // 清除定时器
  if (data.timer) clearInterval(data.timer)
  if (data.expireTimer) clearTimeout(data.expireTimer)
  data.qrVisible = false
}

// 每页条数改变
const handleSizeChange = (pageSize) => {
  data.pageSize = pageSize
  load()
}

// 当前页码改变
const handleCurrentChange = (pageNum) => {
  data.pageNum = pageNum
  load()
}
</script>

<style scoped>
.card {
  margin-bottom: 15px;
}
</style>
