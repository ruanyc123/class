<template>
  <div class="not-found-container">
    <!-- 背景装饰元素 -->
    <div class="background-elements">
      <div class="floating-element element-1"></div>
      <div class="floating-element element-2"></div>
      <div class="floating-element element-3"></div>
      <div class="floating-element element-4"></div>
    </div>

    <div class="not-found-content">
      <!-- 404图标 -->
      <div class="error-icon">
        <div class="error-number">4</div>
        <div class="error-icon-center">
          <div class="error-circle"></div>
        </div>
        <div class="error-number">4</div>
      </div>

      <!-- 错误信息 -->
      <div class="error-info">
        <h1 class="error-title">页面未找到</h1>
        <p class="error-description">
          抱歉，您访问的页面不存在或已被移动
        </p>
      </div>

      <!-- 操作按钮 -->
      <div class="action-buttons">
        <el-button
            type="primary"
            size="large"
            @click="handleRefresh"
            class="action-btn refresh-btn"
        >
          <el-icon><Refresh /></el-icon>
          刷新重试
        </el-button>

        <el-button
            type="danger"
            size="large"
            @click="handleGoHome"
            class="action-btn home-btn"
        >
          <el-icon><HomeFilled /></el-icon>
          返回首页
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Refresh, HomeFilled } from '@element-plus/icons-vue'

const router = useRouter()

// 刷新按钮处理
const handleRefresh = () => {
  // 尝试重新访问上一个页面
  if (window.history.length > 1) {
    router.go(-1) // 返回上一页
  } else {
    // 如果没有历史记录，则刷新当前页
    window.location.reload()
  }
  ElMessage.info('正在重新尝试访问...')
}
const user = sessionStorage.getItem("user")

// 返回首页处理
const handleGoHome = () => {
  if(user.role==="ADMIN"){
    router.push("/manager/adminHome")
  }
  else{
    router.push("/manager/home")
  }
  ElMessage.success('正在返回首页')
}
</script>

<style scoped>
.not-found-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #1a0a0a 0%, #2d0c0c 50%, #1a0a0a 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  font-family: 'Helvetica Neue', Arial, sans-serif;
  position: relative;
  overflow: hidden;
}

/* 背景装饰元素 */
.background-elements {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;
}

.floating-element {
  position: absolute;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 42, 42, 0.3) 0%, rgba(255, 42, 42, 0) 70%);
  animation: float 15s infinite linear;
}

.element-1 {
  width: 120px;
  height: 120px;
  top: 10%;
  left: 10%;
  animation-delay: 0s;
}

.element-2 {
  width: 80px;
  height: 80px;
  top: 60%;
  left: 80%;
  animation-delay: -5s;
}

.element-3 {
  width: 150px;
  height: 150px;
  top: 80%;
  left: 20%;
  animation-delay: -10s;
}

.element-4 {
  width: 100px;
  height: 100px;
  top: 20%;
  left: 70%;
  animation-delay: -7s;
}

.not-found-content {
  text-align: center;
  background: rgba(26, 10, 10, 0.9);
  padding: 60px 40px;
  border-radius: 20px;
  box-shadow:
      0 20px 40px rgba(0, 0, 0, 0.3),
      0 0 0 1px rgba(255, 42, 42, 0.1),
      0 0 50px rgba(255, 42, 42, 0.1);
  max-width: 600px;
  width: 100%;
  position: relative;
  z-index: 2;
  border: 1px solid rgba(255, 42, 42, 0.2);
}

/* 404图标样式 */
.error-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 40px;
  position: relative;
}

.error-number {
  font-size: 120px;
  font-weight: bold;
  color: #ff2a2a;
  text-shadow:
      0 0 30px rgba(255, 42, 42, 0.8),
      4px 4px 0 rgba(139, 0, 0, 0.3);
  line-height: 1;
  animation: glow 2s ease-in-out infinite alternate;
}

.error-icon-center {
  position: relative;
  width: 80px;
  height: 80px;
  margin: 0 20px;
}

.error-circle {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #ff2a2a, #ff6b6b);
  border-radius: 50%;
  position: relative;
  animation: float 3s ease-in-out infinite, pulse 2s infinite;
  box-shadow:
      0 0 30px rgba(255, 42, 42, 0.6),
      inset 0 0 20px rgba(255, 255, 255, 0.2);
}

.error-circle::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 50%;
  box-shadow: 0 0 15px rgba(255, 42, 42, 0.5);
}

/* 错误信息样式 */
.error-info {
  margin-bottom: 50px;
}

.error-title {
  font-size: 32px;
  font-weight: 600;
  color: #ff6b6b;
  margin-bottom: 16px;
  text-shadow: 0 0 10px rgba(255, 107, 107, 0.3);
}

.error-description {
  font-size: 18px;
  color: #ffa8a8;
  line-height: 1.6;
  margin: 0;
  text-shadow: 0 0 5px rgba(255, 168, 168, 0.2);
}

/* 操作按钮样式 */
.action-buttons {
  display: flex;
  gap: 20px;
  justify-content: center;
  align-items: center;
  flex-wrap: wrap;
}

.action-btn {
  min-width: 160px;
  height: 56px;
  font-size: 18px;
  font-weight: 500;
  border-radius: 12px;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border: none;
  position: relative;
  overflow: hidden;
}

.action-btn::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s;
}

.action-btn:hover::before {
  left: 100%;
}

.action-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 25px rgba(255, 42, 42, 0.4);
}

.refresh-btn {
  background: linear-gradient(135deg, #ff2a2a, #ff6b6b);
  color: white;
  box-shadow: 0 5px 15px rgba(255, 42, 42, 0.4);
}

.refresh-btn:hover {
  background: linear-gradient(135deg, #e60000, #ff5252);
}

.home-btn {
  background: linear-gradient(135deg, #dc2626, #b91c1c);
  color: white;
  box-shadow: 0 5px 15px rgba(220, 38, 38, 0.4);
}

.home-btn:hover {
  background: linear-gradient(135deg, #b91c1c, #991b1b);
}

/* 动画效果 */
@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-10px);
  }
}

@keyframes glow {
  0% {
    text-shadow:
        0 0 30px rgba(255, 42, 42, 0.8),
        4px 4px 0 rgba(139, 0, 0, 0.3);
  }
  100% {
    text-shadow:
        0 0 40px rgba(255, 42, 42, 1),
        4px 4px 0 rgba(139, 0, 0, 0.3),
        0 0 60px rgba(255, 42, 42, 0.6);
  }
}

@keyframes pulse {
  0%, 100% {
    box-shadow:
        0 0 30px rgba(255, 42, 42, 0.6),
        inset 0 0 20px rgba(255, 255, 255, 0.2);
  }
  50% {
    box-shadow:
        0 0 40px rgba(255, 42, 42, 0.8),
        inset 0 0 25px rgba(255, 255, 255, 0.3);
  }
}

/* 响应式设计 */
@media (max-width: 768px) {
  .not-found-content {
    padding: 40px 20px;
    margin: 20px;
  }

  .error-number {
    font-size: 80px;
  }

  .error-icon-center {
    width: 60px;
    height: 60px;
    margin: 0 15px;
  }

  .error-circle {
    width: 60px;
    height: 60px;
  }

  .error-circle::before {
    width: 30px;
    height: 30px;
  }

  .error-title {
    font-size: 24px;
  }

  .error-description {
    font-size: 16px;
  }

  .action-buttons {
    flex-direction: column;
    gap: 15px;
  }

  .action-btn {
    width: 100%;
    max-width: 280px;
  }

  .floating-element {
    display: none; /* 在移动端隐藏浮动元素以提升性能 */
  }
}

/* 深色模式支持 */
@media (prefers-color-scheme: dark) {
  .not-found-content {
    background: rgba(15, 5, 5, 0.95);
  }
}
</style>
