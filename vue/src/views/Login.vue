<template>
  <div class="login-container">
    <div class="login-background"></div>

    <div class="login-card">
      <div class="login-header">
        <h2>欢迎登录</h2>
        <p>欢迎回来，请登录您的账户</p>
      </div>

      <el-form
          :model="formData"
          :rules="formRules"
          ref="loginFormRef"
          class="login-form"
          @submit.prevent="handleLogin"
      >
        <el-form-item prop="username">
          <el-input
              v-model="formData.username"
              placeholder="请输入账号"
              size="large"
              prefix-icon="User"
              clearable
          />
        </el-form-item>

        <el-form-item prop="password">
          <el-input
              v-model="formData.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              prefix-icon="Lock"
              show-password
              clearable
          />
        </el-form-item>

        <el-form-item prop="role">
          <el-select
              v-model="formData.role"
              placeholder="请选择身份"
              size="large"
              style="width: 100%"
          >
            <el-option label="管理员" value="ADMIN" />
            <el-option label="组织者" value="ORGANIZER" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button
              type="primary"
              size="large"
              @click="handleLogin"
              :loading="loading"
              class="login-button"
          >
            {{ loading ? '登录中...' : '登录' }}
          </el-button>
        </el-form-item>

        <div class="register-link">
          还没有账户？
          <el-link type="primary" @click="goToRegister">立即注册</el-link>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from "@/utils/request.js";

const router = useRouter()
const loginFormRef = ref()
const loading = ref(false)

// 表单数据
const formData = reactive({
  username: '',
  password: '',
  role: 'ADMIN'
})

// 表单验证规则
const formRules = {
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 1, max: 16, message: '账号长度在 1 到 16 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
  ],
  role: [
    { required: true, message: '请选择身份', trigger: 'change' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  try {
    // 验证表单
    await loginFormRef.value.validate()

    // 设置加载状态
    loading.value = true

    // 模拟登录API调用
    request.post('/login', formData).then(res=>{
      console.log(res)
      if(res.code==='200'){
        // 登录成功
        ElMessage.success('登录成功')
        sessionStorage.setItem('user', JSON.stringify(res.data))
        // 根据角色跳转到不同页面
        switch(formData.role) {
          case 'ADMIN':
            router.push('/manager/adminHome')
            break
          case 'ORGANIZER':
            router.push('/manager/home')
            break
          default:
            router.push('/manager/home')
        }
      }else{
        ElMessage.error(res.msg)
      }
    })
      loading.value = false
  } catch (error) {
    console.log('表单验证失败:', error)
    ElMessage.warning('请完善登录信息')
  }
}

// 处理登录
// const handleLogin = async () => {
//
//   loginFormRef.value.validate(valid => {
//       if (valid) { // 表示表单校验通过
//         request.post('/login', formData).then(res => {
//           if (res.code === '200') {
//             ElMessage.success('登录成功')
//             // 存储用户信息到浏览器的缓存
//             localStorage.setItem('user', JSON.stringify(res.data))
//             setInterval(() => {
//               if (res.data.role === 'USER') {
//                 location.href = '/front/home'
//               }
//               if (res.data.role === 'CINEMA') {
//                 location.href = '/manager/home'
//               }
//               if (res.data.role === 'ADMIN') {
//                 location.href = '/manager/adminHome'
//               }
//             }, 500)
//           } else {
//             ElMessage.error(res.msg)
//           }
//         })
//       }
//     })
// }

// 跳转到注册页面
const goToRegister = () => {
  router.push('/register')
}
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  position: relative;
  overflow: hidden;
  padding-right: 10%;
}

.login-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: url('@/assets/imgs/登录图片.jpeg');
  background-size: 100% 100%;
  background-position: center;
  background-repeat: no-repeat;
  filter: brightness(0.7);
  z-index: -1;
}

.login-card {
  width: 420px;
  padding: 40px 30px;
  background-color: rgba(255, 255, 255, 0.55);
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
  backdrop-filter: blur(10px);
  animation: fadeIn 0.5s ease-out;
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.login-header h2 {
  margin: 0 0 10px;
  color: #000000;
  font-size: 24px;
  font-weight: 600;
}

.login-header p {
  margin: 0;
  color: #000000;
  font-size: 14px;
}

.login-form {
  width: 100%;
}

.login-button {
  width: 100%;
  margin-top: 10px;
  background: linear-gradient(135deg, #ff4040, #f30d0d);
  border: none;
  height: 44px;
  font-size: 16px;
  border-radius: 6px;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.3);
  transition: all 0.3s;
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.4);
}

.register-link {
  text-align: center;
  margin-top: 20px;
  color: #000000;
  font-size: 14px;
}


@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 响应式设计 */
@media (max-width: 480px) {
  .login-card {
    width: 90%;
    padding: 30px 20px;
  }
}
</style>
