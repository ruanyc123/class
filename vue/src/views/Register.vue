
<template>
  <div class="login-container">
    <div class="login-background"></div>

    <div class="login-card">
      <div class="login-header">
        <h2>系统注册</h2>
        <p>欢迎光临，请注册您的账户</p>

        <el-form
            :model="formData"
            :rules="formRules"
            ref="loginFormRef"
            class="login-form"
            @submit.prevent="handleRegister"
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

          <el-form-item prop="password1">
            <el-input
                v-model="formData.password1"
                type="password"
                placeholder="请确认密码"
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
              <el-option label="组织者" value="ORGANIZER" />
              <el-option label="志愿者" value="VOLUNTEER" />
            </el-select>
          </el-form-item>

          <el-form-item>
            <el-button
                type="primary"
                size="large"
                @click="handleRegister"
                :loading="loading"
                class="login-button"
            >
              {{ loading ? '注册中...' : '注册' }}
            </el-button>
          </el-form-item>

          <div class="register-link">
            已有账户？
            <el-link type="primary" @click="goToLogin">立即登录</el-link>
          </div>
        </el-form>
      </div>
    </div>
  </div>
</template>

<script setup>
 import { ref, reactive } from 'vue'
 import { ElMessage } from 'element-plus'
 import request from "@/utils/request.js";
 import { useRouter } from 'vue-router'
 import router from "@/router/index.js";
 const  formData=reactive({
  username: '',
  password: '',
   password1: '',
  role: 'ORGANIZER'
})
//登录状态
 const loading = ref(false)
 // 登录表单组件
 const loginFormRef = ref()


 // 表单验证规则
 const formRules = {
   username: [
     { required: true, message: '请输入账号', trigger: 'blur' },
     { min: 1, max: 16, message: '账号长度在 1 到 16 个字符', trigger: 'blur' }
   ],
   password: [
     { required: true, message: '请输入密码', trigger: 'blur' },
   ],
   password1: [
     { required: true, message: '请确认密码', trigger: 'blur' },
     { validator: (rule,value, callback)=> {
       if(!value){
         callback(new Error('请确认密码'))
       }else{
         if(value !== formData.password){
           callback(new Error('两次输入密码不一致'))
         }
       }
         callback()
     },
       trigger: 'blur'}
   ]
 }
 const handleRegister = async () => {
   if(!loginFormRef.value) return
   try {
     // 验证表单
     await loginFormRef.value.validate()

     //设置加载状态
     loading.value = true
     // 模拟登录API调用
      request.post('/register', formData).then(res=>{
        console.log(res)
        if(res.code==='200'){
          ElMessage.success('注册成功')
          router.push('/login')
        }else{
          ElMessage.error(res.msg)
        }
      })
     loading.value = false
   }catch (error) {
     console.log('表单验证失败:', error)
      ElMessage.warning('请完善注册信息')
   }
 }

 const goToLogin = () => {
   router.push('/login')
 }
</script>

<style scoped>
.login-container {
  height: 100vh;
  display: flex;
  justify-content: flex-end;/* 居右 */
  align-items: center;
  position: relative;
  overflow: hidden;
  padding-right: 250px;/* 注册页面距离右边的间距 */
}

.login-background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-image: url('@/assets/imgs/注册图片.jpeg');
  background-size: cover;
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
  background: linear-gradient(135deg, #e60c0c, #f40f0f);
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

