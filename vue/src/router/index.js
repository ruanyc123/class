import { createRouter, createWebHistory } from 'vue-router'


const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
        {path: '/',redirect: '/manager/adminHome'},
        {path: '/manager', component: () => import('@/views/Manager.vue'),
            children:[
                {path: 'adminHome',meta: {title: '系统首页'}, component: () => import('@/views/manager/AdminHome.vue')},
                {path: 'notice',meta: {title: '系统公告'}, component: () => import('@/views/manager/Notice.vue')},
                {path: 'admin',meta: {title: '管理员信息'}, component: () => import('@/views/manager/Admin.vue')},
                {path: 'volunteer',meta: {title: '志愿者信息'}, component: () => import('@/views/manager/Volunteer.vue')},
                {path: 'organizer',meta: {title: '组织者信息'}, component: () => import('@/views/manager/Organizer.vue')},
                {path: 'adminPerson',meta: {title: '个人资料'}, component: () => import('@/views/manager/adminPerson.vue')},
                {path: 'activityType',meta: {title: '活动分类信息'}, component: () => import('@/views/manager/ActivityType.vue')},
                {path: 'activity',meta: {title: '活动信息'}, component: () => import('@/views/manager/Activity.vue')},
                {path: 'checkIn',meta: {title: '活动打卡记录'}, component: () => import('@/views/manager/CheckIn.vue')},
                {path: 'apply',meta: {title: '活动申请信息'}, component: () => import('@/views/manager/Apply.vue')},
                {path: 'news',meta: {title: '信息动态'}, component: () => import('@/views/manager/News.vue')},
                {path: 'postType',meta: {title: '帖子分类信息'}, component: () => import('@/views/manager/PostType.vue')},
                {path: 'posts',meta: {title: '论坛帖子'}, component: () => import('@/views/manager/Posts.vue')},
                {path: 'comment',meta: {title: '评论信息'}, component: () => import('@/views/manager/Comment.vue')},
                {path: 'goods',meta: {title: '积分商品'}, component: () => import('@/views/manager/Goods.vue')},
                {path: 'orders',meta: {title: '兑换订单'}, component: () => import('@/views/manager/Orders.vue')},
                {path: 'slideshow',meta: {title: '轮播图信息'}, component: () => import('@/views/manager/Slideshow.vue')},
                {path: 'home',meta: {title: '系统首页'}, component: () => import('@/views/manager/Home.vue')},
                {path: 'person',meta: {title: '个人信息'}, component: () => import('@/views/manager/Person.vue')},
                {path: 'myActivity',meta: {title: '我的活动'}, component: () => import('@/views/manager/MyActivity.vue')},
                {path: 'addActivity',meta: {title: '发布活动'}, component: () => import('@/views/manager/AddActivity.vue')},
                {path: 'signIn',meta: {title: '签到管理'}, component: () => import('@/views/manager/SignIn.vue')},
                {path: 'activityApply',meta: {title: '活动发布申请'}, component: () => import('@/views/manager/ActivityApply.vue')},
            ]},

        {path:'/login',meta: {title: '登录页面'},component: () => import('@/views/Login.vue')},
        {path:'/register',meta: {title: '注册页面'},component: () => import('@/views/Register.vue')},
        {path:'/404',meta: {title: '404找不到页面'},component: () => import('@/views/404.vue')},
        {path:'/:pathMatch(.*)*',name:'all',redirect:'/404'}
    ],
})

export default router
