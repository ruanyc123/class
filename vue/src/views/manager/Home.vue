<template>
  <div class="home-container">
    <!-- 顶部欢迎横幅 -->
    <div class="welcome-banner">
      <div class="banner-content">
        <div class="avatar-wrapper">
          <el-avatar :size="80" :src="data.user.avatar || defaultAvatar" />
        </div>
        <div class="user-info">
          <h2 class="welcome-text">欢迎回来，{{ data.user.name || '组织者' }}！</h2>
          <p class="motto">{{ data.motto }}</p>
        </div>
      </div>
    </div>

    <!-- 统计卡片区域 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-1">
          <div class="stat-icon">
            <el-icon :size="32"><Calendar /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ data.stats.totalActivities }}</div>
            <div class="stat-label">管理活动</div>
          </div>
        </div>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-2">
          <div class="stat-icon">
            <el-icon :size="32"><User /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ data.stats.totalVolunteers }}</div>
            <div class="stat-label">参与志愿者</div>
          </div>
        </div>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-3">
          <div class="stat-icon">
            <el-icon :size="32"><Document /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ data.stats.pendingApplications }}</div>
            <div class="stat-label">待审核报名</div>
          </div>
        </div>
      </el-col>

      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card stat-card-4">
          <div class="stat-icon">
            <el-icon :size="32"><Flag /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-value">{{ data.stats.ongoingActivities }}</div>
            <div class="stat-label">进行中活动</div>
          </div>
        </div>
      </el-col>

    </el-row>

    <!-- 主要内容区域 -->
    <el-row :gutter="20" class="main-content">
      <!-- 左侧：报名趋势和活动列表 -->
      <el-col :xs="24" :lg="16">
        <!-- 报名趋势图表 -->
        <div class="card chart-card">
          <div class="card-header">
            <div class="header-title">
              <el-icon><TrendCharts /></el-icon>
              <span>近 7 天报名趋势</span>
            </div>
          </div>
          <div ref="chartRef" class="chart-container"></div>
        </div>

        <!-- 最近活动列表 -->
        <div class="card activity-card">
          <div class="card-header">
            <div class="header-title">
              <el-icon><List /></el-icon>
              <span>我的活动</span>
            </div>
            <el-link type="danger" :underline="false" @click="viewAllActivities">
              查看全部 <el-icon><ArrowRight /></el-icon>
            </el-link>
          </div>
          <div class="activity-list">
            <div v-if="data.recentActivities.length === 0" class="empty-state">
              <el-empty description="还没有创建任何活动" :image-size="80" />
            </div>
            <div v-else class="activity-items">
              <div
                v-for="activity in data.recentActivities"
                :key="activity.id"
                class="activity-item"
              >
                <div class="activity-left">
                  <div class="activity-icon">
                    <el-icon :size="24"><Flag /></el-icon>
                  </div>
                </div>
                <div class="activity-middle">
                  <div class="activity-name">{{ activity.name }}</div>
                  <div class="activity-info">
                    <span class="activity-time">
                      <el-icon><Clock /></el-icon>
                      {{ activity.startTime }}
                    </span>
                    <span class="activity-location">
                      <el-icon><Location /></el-icon>
                      {{ activity.address }}
                    </span>
                    <span class="activity-volunteers">
                      <el-icon><User /></el-icon>
                      {{ activity.volunteerCount || 0 }}人参加
                    </span>
                  </div>
                </div>
                <div class="activity-right">
                  <el-tag :type="getStatusType(activity.status)" size="small">
                    {{ activity.status }}
                  </el-tag>
                </div>
              </div>
            </div>
          </div>
        </div>
      </el-col>

      <!-- 右侧：个人信息和快捷操作 -->
      <el-col :xs="24" :lg="8">
        <!-- 个人信息卡片 -->
        <div class="card profile-card">
          <div class="profile-header">
            <div class="profile-avatar">
              <el-avatar :size="100" :src="data.user.avatar || defaultAvatar" />
            </div>
            <div class="profile-name">{{ data.user.name }}</div>
            <div class="profile-role">
              <el-tag type="danger" size="small">组织者</el-tag>
            </div>
          </div>

          <el-divider />

          <div class="profile-details">
            <div class="detail-item">
              <span class="detail-label"><el-icon><Phone /></el-icon> 手机号</span>
              <span class="detail-value">{{ data.user.phone || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label"><el-icon><Message /></el-icon> 邮箱</span>
              <span class="detail-value">{{ data.user.email || '-' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label"><el-icon><User /></el-icon> 身份</span>
              <span class="detail-value">{{ data.user.identityName || '未认证' }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label"><el-icon><Calendar /></el-icon> 注册时间</span>
              <span class="detail-value">{{ formatDate(data.user.createTime) }}</span>
            </div>
          </div>

          <el-button type="danger" plain style="width: 100%; margin-top: 15px;" @click="editProfile">
            <el-icon><Edit /></el-icon>
            编辑资料
          </el-button>
        </div>

        <!-- 快捷操作 -->
        <div class="card quick-actions">
          <div class="card-header">
            <div class="header-title">
              <el-icon><Grid /></el-icon>
              <span>快捷操作</span>
            </div>
          </div>
          <div class="action-grid">
            <div class="action-item" @click="goToCreateActivity">
              <div class="action-icon action-icon-1">
                <el-icon :size="28"><Plus /></el-icon>
              </div>
              <span class="action-label">发布活动</span>
            </div>
            <div class="action-item" @click="goToActivityManage">
              <div class="action-icon action-icon-2">
                <el-icon :size="28"><List /></el-icon>
              </div>
              <span class="action-label">管理活动</span>
            </div>
            <div class="action-item" @click="goToApplyAudit">
              <div class="action-icon action-icon-3">
                <el-icon :size="28"><Document /></el-icon>
              </div>
              <span class="action-label">审核报名</span>
            </div>
            <div class="action-item" @click="goToSignInManage">
              <div class="action-icon action-icon-4">
                <el-icon :size="28"><Camera /></el-icon>
              </div>
              <span class="action-label">签到管理</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, shallowRef } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import request from '@/utils/request.js'
import {
  Calendar, Clock, User, Document, Flag, TrendCharts, List, ArrowRight,
  Location, Phone, Message, Edit, Grid, Plus, Camera
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const chartRef = ref(null)
const myChart = shallowRef(null)

// 默认头像
const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

// 每日一句
const mottos = [
  '用爱心温暖社会，用行动传递正能量',
  '组织精彩活动，成就志愿梦想',
  '汇聚志愿力量，共创美好未来',
  '让公益成为习惯，让爱心传递四方',
  '每一次活动，都是一次爱的传递'
]

const data = reactive({
  user: JSON.parse(sessionStorage.getItem('user') || '{}'),
  motto: mottos[Math.floor(Math.random() * mottos.length)],
  stats: {
    totalActivities: 0,
    totalVolunteers: 0,
    pendingApplications: 0,
    ongoingActivities: 0
  },
  recentActivities: [],
  chartData: {
    x: [],
    y: []
  }
})

// 加载数据
onMounted(() => {
  loadStats()
  loadRecentActivities()
  loadChartData()

  window.addEventListener('resize', handleResize)
})

const handleResize = () => {
  if (myChart.value) {
    myChart.value.resize()
  }
}

// 加载统计数据
const loadStats = async () => {
  try {
    const res = await request.get('/activity/selectPage', {
      params: {
        pageNum: 1,
        pageSize: 100,
        organizerId: data.user.id
      }
    })

    if (res.code === '200') {
      const activities = res.data.list || []
      data.stats.totalActivities = activities.length
      data.stats.ongoingActivities = activities.filter(a => a.status === '进行中').length

      const volunteerIds = new Set()
      let pendingCount = 0

      for (const activity of activities) {
        const applyRes = await request.get('/apply/selectPage', {
          params: {
            pageNum: 1,
            pageSize: 100,
            activityId: activity.id
          }
        })

        if (applyRes.code === '200') {
          const applies = applyRes.data.list || []
          applies.forEach(apply => {
            if (apply.volunteerId) {
              volunteerIds.add(apply.volunteerId)
            }
            if (apply.status === '待审核') {
              pendingCount++
            }
          })
        }
      }

      data.stats.totalVolunteers = volunteerIds.size
      data.stats.pendingApplications = pendingCount
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 加载最近活动
const loadRecentActivities = async () => {
  try {
    const res = await request.get('/activity/selectPage', {
      params: {
        pageNum: 1,
        pageSize: 5,
        organizerId: data.user.id
      }
    })

    if (res.code === '200') {
      data.recentActivities = res.data.list || []

      for (const activity of data.recentActivities) {
        const applyRes = await request.get('/apply/selectPage', {
          params: {
            pageNum: 1,
            pageSize: 100,
            activityId: activity.id
          }
        })

        if (applyRes.code === '200') {
          activity.volunteerCount = applyRes.data.total || 0
        }
      }
    }
  } catch (error) {
    console.error('加载最近活动失败:', error)
  }
}

// 加载图表数据
const loadChartData = async () => {
  try {
    const res = await request.get(`/organizer/line/${data.user.id}`)

    if (res.code === '200') {
      initChart(res.data.x, res.data.y)
    }
  } catch (error) {
    console.error('加载图表数据失败:', error)
  }
}

// 初始化图表
const initChart = (xAxisData, seriesData) => {
  if (!chartRef.value) return

  if (myChart.value) {
    myChart.value.dispose()
  }

  myChart.value = echarts.init(chartRef.value)

  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.9)',
      borderColor: '#e0e0e0',
      textStyle: { color: '#333' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '10%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: xAxisData,
      axisLine: { lineStyle: { color: '#dcdfe6' } },
      axisLabel: { color: '#606266' }
    },
    yAxis: {
      type: 'value',
      name: '报名人数',
      axisLine: { lineStyle: { color: '#dcdfe6' } },
      axisLabel: { color: '#606266' },
      splitLine: { lineStyle: { color: '#f2f6fc', type: 'dashed' } }
    },
    series: [{
      name: '报名人数',
      type: 'line',
      smooth: true,
      symbol: 'circle',
      symbolSize: 8,
      itemStyle: {
        color: '#F56C6C',
        borderColor: '#fff',
        borderWidth: 2
      },
      lineStyle: {
        color: '#F56C6C',
        width: 3
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(245, 108, 108, 0.3)' },
          { offset: 1, color: 'rgba(245, 108, 108, 0.05)' }
        ])
      },
      data: seriesData
    }]
  }

  myChart.value.setOption(option)
}

const getStatusType = (status) => {
  const types = {
    '筹备中': 'success',
    '报名中': 'primary',
    '进行中': 'warning',
    '已结束': 'info',
    '审核中': '',
    '审核驳回': 'danger'
  }
  return types[status] || ''
}

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return dateStr.split(' ')[0]
}

const viewAllActivities = () => {
  router.push('/manager/myActivity')
}

const editProfile = () => {
  router.push('/manager/person')
}

const goToCreateActivity = () => {
  router.push('/manager/addActivity')
}

const goToActivityManage = () => {
  router.push('/manager/myActivity')
}

const goToApplyAudit = () => {
  router.push('/manager/apply')
}

const goToSignInManage = () => {
  router.push('/manager/signIn')
}
</script>

<style scoped>
.home-container {
  padding: 20px;
  background: #ffffff;
  min-height: calc(100vh - 84px);
}

.welcome-banner {
  background: linear-gradient(135deg, #F56C6C 0%, #FF8E53 100%);
  border-radius: 12px;
  padding: 30px;
  margin-bottom: 20px;
  box-shadow: 0 4px 20px rgba(245, 108, 108, 0.2);
  color: #fff;
}

.banner-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.avatar-wrapper {
  flex-shrink: 0;
}

.user-info {
  flex: 1;
}

.welcome-text {
  font-size: 24px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 8px 0;
}

.motto {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
  margin: 0;
  font-style: italic;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 20px;
  border-radius: 12px;
  background: #fff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
  cursor: pointer;
  border-left: 4px solid #F56C6C;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 20px rgba(245, 108, 108, 0.3);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-right: 15px;
  flex-shrink: 0;
}

.stat-card-1 .stat-icon {
  background: linear-gradient(135deg, #F56C6C 0%, #FF8E53 100%);
  box-shadow: 0 4px 12px rgba(245, 108, 108, 0.4);
}
.stat-card-2 .stat-icon {
  background: linear-gradient(135deg, #FF758C 0%, #FF7EB3 100%);
  box-shadow: 0 4px 12px rgba(255, 117, 140, 0.4);
}
.stat-card-3 .stat-icon {
  background: linear-gradient(135deg, #FF6B6B 0%, #FF8E53 100%);
  box-shadow: 0 4px 12px rgba(255, 107, 107, 0.4);
}
.stat-card-4 .stat-icon {
  background: linear-gradient(135deg, #FA709A 0%, #FEE140 100%);
  box-shadow: 0 4px 12px rgba(250, 112, 154, 0.4);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #F56C6C;
  line-height: 1;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 13px;
  color: #909399;
}

.main-content {
  margin-bottom: 20px;
}

.card {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  border-top: 2px solid #F56C6C;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #f0f0f0;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #F56C6C;
}

.chart-card {
  min-height: 400px;
}

.chart-container {
  width: 100%;
  height: 320px;
}

.activity-list {
  max-height: 400px;
  overflow-y: auto;
}

.activity-items {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.activity-item {
  display: flex;
  align-items: center;
  padding: 15px;
  background: linear-gradient(135deg, #FFF5F5 0%, #FFFFFF 100%);
  border-radius: 8px;
  transition: all 0.3s;
  border-left: 3px solid #F56C6C;
}

.activity-item:hover {
  background: linear-gradient(135deg, #FFECEC 0%, #FFF5F5 100%);
  transform: translateX(5px);
  box-shadow: 0 4px 12px rgba(245, 108, 108, 0.2);
}

.activity-left {
  margin-right: 15px;
}

.activity-icon {
  width: 45px;
  height: 45px;
  border-radius: 50%;
  background: linear-gradient(135deg, #F56C6C 0%, #FF8E53 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  box-shadow: 0 2px 8px rgba(245, 108, 108, 0.3);
}

.activity-middle {
  flex: 1;
  min-width: 0;
}

.activity-name {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.activity-info {
  display: flex;
  gap: 15px;
  font-size: 13px;
  color: #909399;
  flex-wrap: wrap;
}

.activity-time,
.activity-location,
.activity-volunteers {
  display: flex;
  align-items: center;
  gap: 4px;
}

.activity-right {
  margin-left: 15px;
}

.empty-state {
  text-align: center;
  padding: 40px 0;
}

.profile-card {
  text-align: center;
}

.profile-header {
  padding: 10px 0;
}

.profile-avatar {
  margin-bottom: 15px;
}

.profile-name {
  font-size: 20px;
  font-weight: 600;
  color: #F56C6C;
  margin-bottom: 5px;
}

.profile-role {
  font-size: 14px;
  color: #909399;
}

.profile-details {
  text-align: left;
  padding: 5px 0;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.detail-item:last-child {
  border-bottom: none;
}

.detail-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #606266;
}

.detail-value {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.quick-actions {
  margin-bottom: 0;
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 15px;
  background: linear-gradient(135deg, #FFF5F5 0%, #FFFFFF 100%);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #FFECEC;
}

.action-item:hover {
  background: linear-gradient(135deg, #FFECEC 0%, #FFF5F5 100%);
  transform: translateY(-3px);
  box-shadow: 0 5px 15px rgba(245, 108, 108, 0.3);
  border-color: #F56C6C;
}

.action-icon {
  width: 50px;
  height: 50px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-bottom: 10px;
}

.action-icon-1 {
  background: linear-gradient(135deg, #F56C6C 0%, #FF8E53 100%);
  box-shadow: 0 4px 12px rgba(245, 108, 108, 0.4);
}
.action-icon-2 {
  background: linear-gradient(135deg, #FF758C 0%, #FF7EB3 100%);
  box-shadow: 0 4px 12px rgba(255, 117, 140, 0.4);
}
.action-icon-3 {
  background: linear-gradient(135deg, #FF6B6B 0%, #FF8E53 100%);
  box-shadow: 0 4px 12px rgba(255, 107, 107, 0.4);
}
.action-icon-4 {
  background: linear-gradient(135deg, #FA709A 0%, #FEE140 100%);
  box-shadow: 0 4px 12px rgba(250, 112, 154, 0.4);
}

.action-label {
  font-size: 13px;
  color: #606266;
  font-weight: 500;
}

@media (max-width: 768px) {
  .home-container {
    padding: 10px;
  }

  .welcome-banner {
    padding: 20px;
  }

  .banner-content {
    flex-direction: column;
    text-align: center;
  }

  .welcome-text {
    font-size: 20px;
  }

  .stat-card {
    margin-bottom: 15px;
  }

  .action-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
