<template>
  <div class="card">
    <el-input v-model="data.name" placeholder="请输入商品名称" prefix-icon="Search" style="width: 240px;margin-left: 10px;" clearable></el-input>
    <el-button type="primary" plain style="margin-left: 10px" @click="load">查 询</el-button>
    <el-button type="warning" plain style="margin-left: 10px" @click="clean">重 置</el-button>
  </div>


  <div class="card">
    <el-button type="success" plain style="margin-left: 10px" @click="openDialog">新 增</el-button>
    <el-button type="danger" plain style="margin-left: 20px" @click="clean">批量删除</el-button>
  </div>

  <div class="card">
    <el-table :data="data.tableData"
              border  stripe style="width: 100%" row-key="id"
              @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column label="商品名称" prop="name"></el-table-column>
      <el-table-column label="商品图片">
        <template v-slot="scope">
          <el-image
              v-if="scope.row.img"
              :src="scope.row.img"
              :preview-src-list="[scope.row.img]"
              style="width: 70px; height: 50px;"
              preview-teleported
          ></el-image>
        </template>
      </el-table-column>
      <el-table-column label="商品简介" prop="intro" show-overflow-tooltip></el-table-column>
      <el-table-column label="商品积分" prop="points"></el-table-column>
      <el-table-column label="商品单位" prop="unit"></el-table-column>
      <el-table-column label="商品库存" prop="inventory"></el-table-column>
      <el-table-column label="操作" width="200" v-if="data.user.role==='ADMIN'">
        <template v-slot="scope" >
          <el-button type="primary" plain :icon="Edit" text @click="handleEdit(scope.row)" >编辑</el-button>
          <el-button type="danger" plain :icon="Delete" text @click="handleDelete(scope.row.id)" >删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>

  <div class="card">
    <el-pagination
        background
        @current-change="handleCurrentChange"
        @size-change="handleSizeChange"
        :current-page="data.pageNum"
        :page-size="data.pageSize"
        layout="total, prev, pager, next"
        :total="data.total">
    </el-pagination>
  </div>

  <el-dialog title="商品信息" v-model="data.formVisible" width="50%" destroy-on-close>
    <el-form  :model="data.form" :rules="data.rules" label-width="120px"  style="padding-right: 40px" ref="formRef">
      <el-form-item label="商品名称:" prop="name">
        <el-input v-model="data.form.name" placeholder="请输入商品名称" style="width: 400px"></el-input>
      </el-form-item>
      <el-form-item label="商品图片:" >
        <el-upload
            v-model:fileList="fileIdentityFrontList"
            :on-remove="handleImgRemove"
            :on-success="handleImgSuccess"
            :on-preview="handlePreview"
            :before-upload="beforeUpload"
            :on-error="handleError"
            action="http://localhost:9091/files/upload"
            list-type="picture"
            accept=".jpg,.jpeg,.png"
            :limit="1"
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
      <el-form-item label="商品简介:" prop="intro">
        <el-input v-model="data.form.intro" placeholder="请输入商品简介"  :rows="3" type="textarea"></el-input>
      </el-form-item>
      <el-form-item label="商品积分:" prop="points">
        <el-input-number min="0" v-model="data.form.points" placeholder="请输入商品积分"></el-input-number>
      </el-form-item>
      <el-form-item label="商品单位:" prop="unit">
        <el-input v-model="data.form.unit" placeholder="请输入商品单位"  style="width: 200px"></el-input>
      </el-form-item>
      <el-form-item label="商品库存:" prop="inventory">
        <el-input-number min="0" v-model="data.form.inventory" placeholder="请输入商品库存"></el-input-number>
      </el-form-item>
    </el-form>

    <template #footer>
      <el-button @click="closeFormDialog">取 消</el-button>
      <el-button type="primary" @click="save">确 定</el-button>
    </template>
  </el-dialog>


</template>

<script setup>

import {ref, reactive, onMounted} from 'vue'
import { useRouter } from 'vue-router'
import request from "@/utils/request.js";
import {ElMessage, ElMessageBox} from "element-plus";
import {Delete, Edit} from "@element-plus/icons-vue";


const data = reactive({
  name: '',
  tableData: [],
  pageNum:1,//当前页数
  pageSize:10,//每页显示数据条数
  total:0,
  ids:[],
  formVisible: false,
  deleteVisible: false,
  form: {},
  user:JSON.parse(sessionStorage.getItem('user')||'{}'),
  rules: {
    name: [
      { required: true, message: '请输入商品名称', trigger: 'blur' },
    ],
    img: [
      { required: true, message: '请上传商品图片', trigger: 'blur' },
    ],
    intro: [
      { required: true, message: '请输入商品简介', trigger: 'blur' },
    ],
    points: [
      { required: true, message: '请输入商品积分', trigger: 'blur' },
    ],
    unit: [
      { required: true, message: '请输入商品单位', trigger: 'blur' },
    ],
    inventory: [
      { required: true, message: '请输入商品库存', trigger: 'blur' },
    ]
  }
})

const fileIdentityFrontList = ref([])//文件上传列表
const showPreview = ref(false)//图片预览开关
const previewImageUrl = ref('');//预览图片路径
const formRef = ref()  // 添加表单引用


onMounted(()=>{
  load()
})

//加载数据
const load = () => {
  request.get("/goods/selectPage",{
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

//新增窗口打开
const openDialog=()=>{
  data.form={}
  data.formVisible=true
  fileIdentityFrontList.value=[]
}

//批量删除
const clean = () => {
  if(data.ids.length===0){
    ElMessage.warning("请选择要删除的记录")
    return
  }
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete("/goods/deleteBatch", {
      data: data.ids
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success("删除成功")
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {
    console.error(err)
  })
}

// 批量删除确定ids
const handleSelectionChange=(val) => {
  data.ids=val.map(v=>v.id)
}

//编辑回显
const handleEdit=(row)=> {
  data.form=JSON.parse(JSON.stringify(row))
  console.log(data.form)
  //编辑回显图片
  if(row.img){
    fileIdentityFrontList.value=[
      {
        name: '商品图片',
        url: row.img,//预览路径
        response: {
          data: row.img // 模拟服务器返回的路径，避免重复上传
        }
      }
    ];
  }
  data.formVisible=true
}

//删除
const handleDelete=(id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete("/goods/delete/" + id).then(res => {
      if (res.code === '200') {
        ElMessage.success("删除成功")
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {
    console.error(err)
  })
}

//每页条目数改变
const handleSizeChange=(pageSize)=>{
  data.pageSize=pageSize
  load()
}

//当前页数改变
const handleCurrentChange=(pageNum)=>{
  data.pageNum=pageNum
  load()
}

//图片删除
const handleImgRemove=() => {
  data.form.img=''
  ElMessage.success('图片已删除')
}

//图片上传成功
const handleImgSuccess=(res)=> {
  data.form.img=res.data
  console.log('上传成功:', res.data)
}

//图片预览
const handlePreview=(file)=> {
  showPreview.value = true
  previewImageUrl.value = file.url || file.response.data
  console.log('预览文件:', previewImageUrl.value)
}

//图片上传失败
const handleError=(err)=> {
  ElMessage.error('图片上传失败')
}

// 图片上传之前校验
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

// 图片预览关闭
const closePreview = () => {
  showPreview.value = false
  previewImageUrl.value = ''
}

//表单关闭
const closeFormDialog = () => {
  data.form = {}
  fileIdentityFrontList.value = []
  data.formVisible = false
}

//表单保存
const save = async() => {
  if(!formRef.value){
    ElMessage.error('表单引用未找到')
    return
  }

  try {
    if(!data.form.img){
      ElMessage.error('请上传商品图片')
      return
    }

    await formRef.value.validate()
    // 校验通过，执行保存
    if(data.form.id){
      await handleUpdate()
    }else{
      await handleSave()
    }

  }catch (error) {
    ElMessage.error('请完善表单信息')
  }
}

//编辑表单保存
const handleUpdate = () => {
  request.put("/goods/update",data.form).then(res=>{
    if(res.code==='200') {
      ElMessage.success("修改成功")
      closeFormDialog()
      load()
    }else {
      ElMessage.error(res.msg)
    }
  })
}

//新增表单保存
const handleSave = () => {
  request.post("/goods/add",data.form).then(res=>{
    if(res.code==='200') {
      ElMessage.success("保存成功")
      closeFormDialog()
      load()
    }else {
      ElMessage.error(res.msg)
    }
  })
}


</script>


<style scoped>

</style>
