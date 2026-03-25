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
      <el-table-column label="头 像"  width="80px">
        <template v-slot="scope">
          <img v-if="scope.row.avatar" :src="scope.row.avatar" style="width: 50px;height: 50px">
        </template>
      </el-table-column>
      <el-table-column property="name" label="姓 名" />
      <el-table-column property="phone" label="电 话" width="120px"/>
      <el-table-column property="email" label="邮 箱" width="120px" />
      <el-table-column property="points" label="积 分"  />
      <el-table-column property="hours" label="工 时"  />
      <el-table-column property="identityName" label="真实姓名"  />
      <el-table-column property="identityNo" label="身份证号"  show-overflow-tooltip/>
      <el-table-column label="身份证国徽面"  width="120px">
        <template v-slot="scope">
          <img v-if="scope.row.identityFrontImg" :src="scope.row.identityFrontImg" style="width: 50px;height: 50px">
        </template>
      </el-table-column>
      <el-table-column label="身份证人像面"  width="120px">
        <template v-slot="scope">
          <img v-if="scope.row.identityBackImg" :src="scope.row.identityBackImg" style="width: 50px;height: 50px">
        </template>
      </el-table-column>
      <el-table-column property="refuseReason" label="拒绝理由"></el-table-column>
      <el-table-column property="status" label="审核状态"  align="center">
        <template v-slot="scope">
          <el-tag v-if="scope.row.status === '待审核'" type="info">待审核</el-tag>
          <el-tag v-if="scope.row.status === '审核通过'" type="success">审核通过</el-tag>
          <el-tag v-if="scope.row.status === '审核拒绝'" type="danger">审核拒绝</el-tag>
        </template>
      </el-table-column>
      <el-table-column  label="操 作" width="230px" align="center">
        <template #default="scope" >
          <el-button type="primary" plain  @click="openStatus(scope.row)" :disabled="scope.row.status !== '待审核'">审核</el-button>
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

  <el-dialog v-model="dialogFormVisible" title="用户信息" width="35%" destroy-on-close>
    <el-form :model="data.form" :rules="data.rule" ref="formRef" label-width="120px" style="padding: 20px">
      <el-form-item label="头 像：" >
        <el-upload
            class="avatar-uploader"
            action="http://localhost:9091/files/upload"
            :show-file-list="false"
            :on-success="handleAvatarSuccess"
            :before-upload="beforeUpload"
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
      <el-form-item label="真实姓名：" prop="identityName">
        <el-input v-model="data.form.identityName" autocomplete="off" placeholder="请输入真实姓名"/>
      </el-form-item>
      <el-form-item label="身份证号：" prop="identityNo">
        <el-input v-model="data.form.identityNo" autocomplete="off" placeholder="请输入身份证号"/>
      </el-form-item>
      <el-form-item label="身份证国徽面：" >
        <el-upload
            v-model:file-list="fileIdentityFrontList"
            class="upload-demo"
            action="http://localhost:9091/files/upload"
            :on-preview="handlePreview"
            :on-remove="handleIdentityFrontRemove"
            :before-upload="beforeUpload"
            :on-success="handleIdentityFrontSuccess"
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
      <el-form-item label="身份证人像面：" >
        <el-upload
            v-model:file-list="fileIdentityBackList"
            class="upload-demo"
            action="http://localhost:9091/files/upload"
            :on-preview="handlePreview"
            :on-remove="handleIdentityBackRemove"
            :before-upload="beforeUpload"
            :on-success="handleIdentityBackSuccess"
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

    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="sava">确 认</el-button>
      </div>
    </template>
  </el-dialog>

  <el-dialog v-model="data.formVisible" title="审核信息" width="35%" destroy-on-close>
    <el-form :model="data.statusForm" :rules="data.rule" ref="statusFormRef" label-width="120px" style="padding: 20px">
      <el-form-item label="真实姓名：" prop="identityName">
        <el-input v-model="data.statusForm.identityName" autocomplete="off" placeholder="请输入真实姓名" disabled="true"/>
      </el-form-item>
      <el-form-item label="身份证号：" prop="identityNo">
        <el-input v-model="data.statusForm.identityNo" autocomplete="off" placeholder="请输入身份证号" disabled="true"/>
      </el-form-item>
      <el-form-item label="身份证国徽面" >
        <div class="id-card-img">
          <img v-if="data.statusForm.identityFrontImg" :src="data.statusForm.identityFrontImg" class="id-card-img"/>
        </div>
      </el-form-item>
      <el-form-item label="身份证人像面" >
        <div class="id-card-img">
          <img v-if="data.statusForm.identityBackImg" :src="data.statusForm.identityBackImg" class="id-card-img"/>
        </div>
      </el-form-item>
      <el-form-item label="审核结果：" prop="status" style="margin-top: 20px">
        <el-radio-group v-model="data.statusForm.status">
          <el-radio value="审核通过" size="large" border>审核通过</el-radio>
          <el-radio value="审核拒绝" size="large" border>审核拒绝</el-radio>
        </el-radio-group>
      </el-form-item>

      <el-form-item v-if="data.statusForm.status === '审核拒绝'" label="拒绝理由：" prop="refuseReason">
        <el-input
            v-model="data.statusForm.refuseReason"
            type="textarea"
            :rows="4"
            placeholder="请输入拒绝理由"
            maxlength="200"
            show-word-limit
        />
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="statusSave">确 认</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>


import {reactive,ref} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import request from "@/utils/request.js";
import {Delete, Edit, Search} from "@element-plus/icons-vue";

const data = reactive({
  tableData: [],
  pageNum:1,
  pageSize:10,
  total:0,
  name:'',
  ids:[],
  formVisible: false,  // 控制对话框显示
  statusForm:{},//审核表单数据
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
    ],
    identityName:[
      {required: true, message: '请输入真实姓名', trigger: 'blur'},
      {min: 2, max: 10, message: '长度在 2 到 10 个字符', trigger: 'blur'}
    ],
    identityNo:[
      {required: true, message: '请输入身份证号', trigger: 'blur'},
      {pattern: /^\d{17}[\dXx]$/, message: '身份证号格式不正确', trigger: 'blur'},
      {min: 18, max: 18, message: '身份证号必须为18位', trigger: 'blur'}
    ],
    status:[
      {required: true, message: '请选择审核结果', trigger: 'blur'}
    ],
    refuseReason:[
      {required: true, message: '请输入拒绝理由', trigger: 'blur'},
    ]
  }
})

const formRef=ref()
const statusFormRef=ref()
const fileIdentityFrontList = ref([])
const fileIdentityBackList = ref([])
const showPreview = ref(false);
const previewImageUrl = ref('');


const handlePreview = (file) => {
  // 获取图片 URL
  previewImageUrl.value = file.url || (file.response && file.response.data);
  showPreview.value = true;
};

const closePreview = () => {
  showPreview.value = false;
  previewImageUrl.value = '';
};

const handleAvatarSuccess = (res) => {
  console.log(res.data)
  data.form.avatar = res.data; // 将上传的图片URL赋值给表单中的 avatar 字段
}

const handleIdentityFrontSuccess = (res) => {
  console.log(res.data)
  data.form.identityFrontImg = res.data;
}

const handleIdentityBackSuccess = (res) => {
  console.log(res.data)
  data.form.identityBackImg = res.data;
}

const handleError=()=>{
  ElMessage.error('上传失败')
}

// 删除
const handleIdentityFrontRemove = () => {
  data.form.identityFrontImg = ''
  ElMessage.success('图片已删除')
}
const handleIdentityBackRemove = () => {
  data.form.identityBackImg = ''
  ElMessage.success('图片已删除')
}

const beforeUpload = (file) => {
  const isJPG = file.type === 'image/jpeg'||file.type === 'image/png' || file.type === 'image/jpg';
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isJPG) {
    ElMessage.error('必须是图片')
  }
  if (!isLt2M) {
    ElMessage.error('大小不能超过2MB!')
  }
  return isJPG && isLt2M
}

const dialogFormVisible = ref(false)
const formLabelWidth = '140px'


const openStatus=(row)=>{
  data.statusForm = JSON.parse(JSON.stringify(row))
  if (row.identityFrontImg) {  //  identityFront 是身份证国徽面的URL
    fileIdentityFrontList.value = [{
      name: '身份证国徽面',
      url: row.identityFrontImg,
      response: {
        data: row.identityFrontImg
      }
    }];
  } else {
    fileIdentityFrontList.value = [];
  }
  if (row.identityBackImg) {
    fileIdentityBackList.value = [{
      name: '身份证国徽面',
      url: row.identityBackImg,
      response: {
        data: row.identityBackImg
      }
    }];
  } else {
    fileIdentityBackList.value = [];
  }
  data.statusForm.status = "审核通过"
  data.formVisible = true
}

const openDialog = () => {
  dialogFormVisible.value = true;
  // 重置表单数据
  data.form = {
    username: '',
    name: '',
    phone: '',
    email: '',
    avatar: '',
    identityName: '',
    identityNo: '',
    identityFrontImg: '',
    identityBackImg: '',
    points: '',
    hours: ''
  };
  fileIdentityBackList.value =[];
  fileIdentityFrontList.value=[]
};
const load=()=>{
  request.get("/volunteer/selectPage",{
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
    request.delete("/volunteer/delete/"+id).then(res=>{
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
    request.delete("/volunteer/deleteBatch",{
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
  if (row.identityFrontImg) {  //  identityFront 是身份证国徽面的URL
    fileIdentityFrontList.value = [{
      name: '身份证国徽面',
      url: row.identityFrontImg,
      response: {
        data: row.identityFrontImg
      }
    }];
  } else {
    fileIdentityFrontList.value = [];
  }
  if (row.identityBackImg) {
    fileIdentityBackList.value = [{
      name: '身份证国徽面',
      url: row.identityBackImg,
      response: {
        data: row.identityBackImg
      }
    }];
  } else {
    fileIdentityBackList.value = [];
  }
  dialogFormVisible.value = true;
}

const update=()=>{
  request.put("/volunteer/update",data.form).then(res=>{
    if(res.code==='200') {
      ElMessage.success("修改成功")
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




const sava=async ()=> {
  if (!formRef.value) {
    ElMessage.error('表单引用未找到')
    return
  }

  try {

    if (!data.form.avatar) {
      ElMessage.error('请上传头像！')
      return
    }

    await formRef.value.validate()
    // 校验通过，执行保存
    if (data.form.id) {
      await update()
    } else {
      await add()
    }

  } catch (error) {
    ElMessage.error('请完善表单信息')
  }
}
//审核保存
  const statusSave=async () => {
    if(!statusFormRef.value){
      ElMessage.error('表单引用未找到')
      return
    }

    await statusFormRef.value.validate()

    request.put("/volunteer/update",data.statusForm).then(res=>{
      if(res.code==='200') {
        ElMessage.success("修改成功")
        load()
      }else{
        ElMessage.error(res.msg)
      }
      data.formVisible = false
    })
  };

const add=()=>{
  request.post("/volunteer/add",data.form).then(res=>{
    if(res.code==='200') {
      ElMessage.success("保存成功")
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

.id-card-img {
  width: 200px;
  height: 120px;
  border: 1px solid #ddd;
  border-radius: 4px;
  object-fit: cover;
}
</style>
