import axios from "axios";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";



const request =axios.create({
    baseURL:'http://localhost:9091',
    timeout: 30000
})
//request拦截器
//可以自发送请求前对请求做一些处理
request.interceptors.request.use(config => {
    config.headers['Content-Type'] = 'application/json;charset=utf-8';
    let user = JSON.parse(window.sessionStorage.getItem('user')||'{}');
    if(user&&user.token){
        config.headers['token']=user.token;
    }
    return config
},  error => {
    return Promise.reject(error)

} )

//response拦截器
//可以在收到响应后对响应做一些处理
request.interceptors.response.use(
    response => {
        let res=response.data;
        //权限验证不通过，重新登录
        if(res.code==='401'){
            ElMessage.error(res.msg)
            router.push('/login')
        }
        // 如果是返回的文件
        if (response.config.responseType === 'blob') {
            return res
        }
        //兼容服务端返回的字符串数据
        if(typeof res==='string'){
            res=res?JSON.parse(res):res;
        }
        return res;
    },
    error=>{
        if(error.response.status==='404'){
            ElMessage.error('未找到请求接口')
        }else if(error.response.status==='500'){
            ElMessage.error('系统异常，请查看后端控制台报错')
        }else{
            console.error(error.message)
        }
        return Promise.reject(error)
    })
export default request
