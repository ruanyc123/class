
<template>
  <div class="manager-container">
    <!-- 头部 -->
    <div class="manager-header">
      <div class="manager-header-left">
        <img src="@/assets/imgs/logo.png" alt="">
        <div class="title">志愿者服务平台</div>
      </div>
      <div class="manager-header-center">
        <el-breadcrumb separator=" / " router>
          <el-breadcrumb-item>
            <router-link :to="homePath" style="text-decoration: none; color: inherit;">首 页</router-link>
          </el-breadcrumb-item>
          <el-breadcrumb-item>{{ router.currentRoute.value.meta.title }}</el-breadcrumb-item>
        </el-breadcrumb>
      </div>
      <div class="manager-header-right">
        <el-dropdown>
          <div style="padding-right: 20px; display: flex; align-items: center">
            <img style="width: 40px; height: 40px; border-radius: 50%;"
                 :src="data.user.avatar" alt="">
            <span style="margin-left: 10px; color: white;font-size: 20px;">{{ data.user.name}}

            <el-icon class="el-icon--right">
              <arrow-down />
            </el-icon>
          </span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item v-if="data.user.role==='ADMIN'" @click="router.push('/manager/adminPerson')">个人资料</el-dropdown-item>
              <el-dropdown-item v-else @click="router.push('/manager/person')">个人资料</el-dropdown-item>
              <el-dropdown-item @click="router.push('/manager/myActivity')" v-if="data.user.role ==='ORGANIZER'">我的活动</el-dropdown-item>
              <el-dropdown-item @click="router.push('/manager/addActivity')" v-if="data.user.role ==='ORGANIZER'">发布活动</el-dropdown-item>
              <el-dropdown-item @click="getout ">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>

    <!-- 主体 -->
    <div class="manager-main" style="display: flex;">
      <div class="manager-main-left">
        <el-menu
            :default-active="router.currentRoute.value.path"
            :default-openeds="['1', '2']"
            router
        >
          <el-menu-item  :index="homePath">
            <el-icon><HomeFilled /></el-icon>
            <span>系统首页</span>
          </el-menu-item>
          <el-sub-menu index="1">
            <template #title>
              <el-icon><Grid /></el-icon>
              <span>信息管理</span>
            </template>
            <el-menu-item index="/manager/activityType">活动分类</el-menu-item>
            <el-menu-item index="/manager/activity">所有活动</el-menu-item>
            <el-menu-item index="/manager/apply" v-if="data.user.role ==='ORGANIZER'">活动报名申请</el-menu-item>
            <el-menu-item index="/manager/ActivityApply" v-if="data.user.role ==='ADMIN'">活动发布申请</el-menu-item>
            <el-menu-item index="/manager/checkIn">活动打卡记录</el-menu-item>
            <el-menu-item index="/manager/news">信息动态</el-menu-item>
            <el-menu-item index="/manager/postType" v-if="data.user.role ==='ADMIN'">帖子分类</el-menu-item>
            <el-menu-item index="/manager/posts" v-if="data.user.role ==='ADMIN'">论坛帖子</el-menu-item>
            <el-menu-item index="/manager/comment" v-if="data.user.role ==='ADMIN'">评论信息</el-menu-item>
            <el-menu-item index="/manager/goods" >商品信息</el-menu-item>
            <el-menu-item index="/manager/orders" v-if="data.user.role ==='ADMIN'">兑换订单 </el-menu-item>
            <el-menu-item index="/manager/slideshow" v-if="data.user.role ==='ADMIN'">轮播图信息</el-menu-item>
            <el-menu-item index="/manager/signIn" v-if="data.user.role ==='ORGANIZER'">签到管理</el-menu-item>
            <el-menu-item index="/manager/notice">系统公告</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="3" v-if="data.user.role ==='ADMIN'">
            <template #title>
              <el-icon><UserFilled /></el-icon>
              <span>用户管理</span>
            </template>
            <el-menu-item index="/manager/admin">管理员信息</el-menu-item>
            <el-menu-item index="/manager/volunteer">志愿者信息</el-menu-item>
            <el-menu-item index="/manager/organizer">组织者信息</el-menu-item>
          </el-sub-menu>
        </el-menu>

      </div>
      <div class="manager-main-right">
        <!-- 页面内容 -->
        <RouterView  @updateUser="updateUser"/>
      </div>
    </div>
  </div>
</template>

<script setup>
import router from "@/router/index.js";
import {ElMessage} from "element-plus";
import {computed, reactive} from "vue";
import {Document, Location, Setting} from "@element-plus/icons-vue";


const data=reactive({
  user:JSON.parse(sessionStorage.getItem("user")||"{}")
})

const homePath=computed(()=>{
  if(data.user.role==="ADMIN"){
    return "/manager/adminHome"
  }
  if(data.user.role==="ORGANIZER"){
    return "/manager/home"
  }

})

const getout=()=>{
  sessionStorage.removeItem("user")
  ElMessage.success("退出成功")
  router.push("/login")
}

const updateUser=()=>{
  data.user=JSON.parse(sessionStorage.getItem("user")||"{}")
  console.log(data.user)
}
console.log(data.user)
if(!data.user.id){
  ElMessage.error("请先登录")
  router.push("/login")
}

</script>



<style scoped>
@import "@/assets/css/manager.css";
.el-dropdown-link {
  cursor: pointer;
  color: var(--el-color-primary);
  display: flex;
  align-items: center;
}


</style>
