<template>
  <div class="card">
    <el-input v-model="data.name" style="width: 240px;margin-left: 10px;" prefix-icon="Search" placeholder="请输入姓名查询" clearable/>
    <el-button type="primary" plain style="margin-left: 10px" @click="load">查 询</el-button>
    <el-button type="warning" plain style="margin-left: 10px" @click="clean">重 置</el-button>
  </div>

  <div class="card">
    <el-button type="success" plain style="margin-left: 10px" @click="openDialog">新 增</el-button>
    <el-button type="danger" plain style="margin-left: 20px" @click="deleteBatch">批量删除</el-button>
  </div>

  <div class="card">
    <el-table :data="data.tableData" style="width: 100%"
              border stripe row-key="id"
              @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" />
      <el-table-column prop="username" label="账 号" ></el-table-column>
      <el-table-column label="头 像"  >
        <template v-slot="scope">
          <img v-if="scope.row.avatar" :src="scope.row.avatar" style="width: 50px;height: 50px">
        </template>
      </el-table-column>
      <el-table-column property="name" label="姓 名" />
      <el-table-column property="role" label="角 色"  />
      <el-table-column property="phone" label="电 话" />
      <el-table-column property="email" label="邮 箱"  />
      <el-table-column  label="操 作" >
        <template #default="scope">
          <el-button type="primary" link  :icon="Edit" @click="headupdate(scope.row)">编辑</el-button>
          <el-button type="danger" link :icon="Delete" @click="del(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>

  <div class="card" v-if="data.total" >
    <el-pagination background layout="total,prev, pager, next"
                   :total="data.total"
                   :page-size="data.pageSize"
                   @size-change="handleSizeChange"
                   @current-change="handleCurrentChange"
                   :current-page="data.pageNum"
    />
  </div>

  <el-dialog v-model="dialogFormVisible" title="管理员信息" width="35%" destroy-on-close>
    <el-form :model="data.form" :rules="data.rule" ref="formRef" label-width="80px" style="padding: 20px">
      <el-form-item label="头 像：" >
        <el-upload
            class="avatar-uploader"
            action="http://localhost:9091/files/upload"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeAvatarUpload"
        >
          <img v-if="data.form.avatar" :src="data.form.avatar" class="avatar" />
          <el-icon v-else class="avatar-uploader-icon"><Plus /></el-icon>
        </el-upload>
      </el-form-item>
      <el-form-item label="账 号：" prop="username">
        <el-input v-model="data.form.username" autocomplete="off" placeholder="请输入账号"/>
      </el-form-item>
      <el-form-item label="姓 名：" prop="name">
        <el-input v-model="data.form.name" autocomplete="off" placeholder="请输入姓名"/>
      </el-form-item>
      <el-form-item label="电 话：" prop="phone">
        <el-input v-model="data.form.phone" autocomplete="off" placeholder="请输入电话"/>
      </el-form-item>
      <el-form-item label="邮 箱：" prop="email">
        <el-input v-model="data.form.email" autocomplete="off" placeholder="请输入邮箱"/>
      </el-form-item>

    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="sava">确 认</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import {reactive,ref} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import request from "@/utils/request.js";
import {Delete, Edit} from "@element-plus/icons-vue";

import { Plus } from '@element-plus/icons-vue'
const data = reactive({
  tableData: [],
  pageNum:1,
  pageSize:10,
  total:0,
  name:'',
  ids:[],
  formVisible: false,  // 控制对话框显示
  form: {}, // 表单数据
  rule:{
    username:[
      {required: true, message: '请输入账号', trigger: 'blur'},
      {min: 1, max: 10, message: '长度在 1 到 10 个字符', trigger: 'blur'}
    ],
    name:[
      {required: true, message: '请输入姓名', trigger: 'blur'},
      {min: 2, max: 10, message: '长度在 2 到 10 个字符', trigger: 'blur'}
    ],
    phone:[
      {required: true, message: '请输入手机号', trigger: 'blur'},
      {min: 11, max: 11, message: '长度为11个字符', trigger: 'blur'},
      {pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码格式', trigger: 'blur'}
    ],
    email:[
      {required: true, message: '请输入邮箱', trigger: 'blur'},
      {type:'email',message:'请输入正确的邮箱地址',trigger:['blur','change']}
    ]
  }
})

const formRef=ref()

const handleAvatarSuccess = (res) => {
  console.log(res.data)
  data.form.avatar = res.data; // 将上传的图片URL赋值给表单中的 avatar 字段
}

const beforeAvatarUpload = (file) => {
  const isJPG = file.type === 'image/jpeg'||file.type === 'image/png' || file.type === 'image/jpg';
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG) {
    ElMessage.error('头像必须是图片')
  }
  if (!isLt2M) {
     ElMessage.error('头像大小不能超过2MB!')
   }
  return isJPG && isLt2M
}

const dialogFormVisible = ref(false)
const formLabelWidth = '140px'


const openDialog = () => {
  dialogFormVisible.value = true;
  // 重置表单数据
  data.form = {
    username: '',
    name: '',
    phone: '',
    email: '',
    avatar: ''
  };

};
const load=()=>{
  request.get("/admin/selectPage",{
    params:{
      pageNum:data.pageNum,
      pageSize:data.pageSize,
      name:data.name
    }
    }).then(res=>{
      if(res.code==='200'){
        data.tableData=res.data.list
        data.total=res.data.total
        data.pageNum=res.data.pageNum
        data.pageSize=res.data.pageSize
        console.log(res.data)
      }
  })
}

load()

const clean=()=>{
  data.name=''
  load()
}

const del=(id)=>{
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete("/admin/delete/"+id).then(res=>{
      if(res.code==='200'){
        ElMessage.success("删除成功")
        load()
      }else{
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {
    console.error(err)
  })
}

const deleteBatch=()=>{
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete("/admin/deleteBatch",{
      data:data.ids
    }).then(res=>{
      if(res.code==='200'){
        ElMessage.success("删除成功")
        load()
      }else{
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {
    console.error(err)
  })
}


const headupdate=(row)=>{
  data.form=JSON.parse(JSON.stringify(row))
  console.log(data.form)
  dialogFormVisible.value = true;
}

const update=()=>{
  request.put("/admin/update",data.form).then(res=>{
    if(res.code==='200') {
      ElMessage.success("修改成功")
      closeFormDialog()
      load()
    }else{
      ElMessage.error(res.msg)
    }
    dialogFormVisible.value = false
  })
}

const handleSizeChange=(pageSize)=>{
  data.pageSize=pageSize
  load()
}

const handleCurrentChange=(pageNum)=>{
  data.pageNum=pageNum
  load()
}

const handleSelectionChange=(val)=> {
  data.ids=val.map(v=>v.id)//map遍历
}



const closeFormDialog=()=>{
  data.formVisible=false
}



const sava=async()=>{
  if(!formRef.value){
    ElMessage.error('表单引用未找到')
    return
  }

  try {

    if(!data.form.avatar){
      ElMessage.error('请上传头像！')
      return
    }

    await formRef.value.validate()
    // 校验通过，执行保存
    if(data.form.id){
      await update()
    }else{
      await add()
    }

  }catch (error) {
    ElMessage.error('请完善表单信息')
  }

}

const add=()=>{
  request.post("/admin/add",data.form).then(res=>{
    if(res.code==='200') {
      ElMessage.success("保存成功")
      closeFormDialog()
      load()
    }else {
      ElMessage.error(res.msg)
    }
    dialogFormVisible.value = false
  })
}

</script>

<style scoped>
.avatar-uploader .avatar {
  width: 178px;
  height: 178px;
  display: block;
}
</style>

<style>
.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 178px;
  height: 178px;
  text-align: center;
}
</style>
