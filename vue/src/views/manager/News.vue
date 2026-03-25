<template>
  <div class="card">
    <el-input v-model="data.name" style="width: 240px;margin-left: 10px;" prefix-icon="Search" placeholder="请输入信息标题查询" clearable/>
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
      <el-table-column prop="name" label="信息标题" show-overflow-tooltip></el-table-column>
      <el-table-column prop="source" label="信息来源" />
      <el-table-column prop="content" label="查看内容" show-overflow-tooltip align="center">
        <template #default="scope" >
          <el-button type="primary" plain @click="handleClick(scope.row)">查看内容</el-button>
        </template>
      </el-table-column>
      <el-table-column prop="viewCount" label="浏览量"  align="center"/>
      <el-table-column prop="time" label="创建时间"  />
      <el-table-column  label="操 作" width="150px" v-if="data.user.role==='ADMIN'">
        <template #default="scope" >
          <el-button type="primary" link  :icon="Edit" @click="headupdate(scope.row)" :disabled="data.user.role==='ORGANIZER'">编辑</el-button>
          <el-button type="danger" link :icon="Delete" @click="del(scope.row.id)" :disabled="data.user.role==='ORGANIZER'">删除</el-button>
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

  <el-dialog v-model="dialogFormVisible" title="活动信息" width="60%" style="height: 90vh;" destroy-on-close>
    <el-form :model="data.form" :rules="data.rules" ref="formRef" label-width="130px" style="padding: 20px">
      <el-form-item label="信息标题：" prop="name">
        <el-input v-model="data.form.name" autocomplete="off" placeholder="请输入信息标题"/>
      </el-form-item>
      <el-form-item label="信息来源：" prop="source">
        <el-input v-model="data.form.source" autocomplete="off" placeholder="请输入信息来源"/>
      </el-form-item>
      <el-form-item label="内容详情：" prop="content">
        <div id="editor" style="height: 600px;"></div>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="sava">确 认</el-button>
      </div>
    </template>
  </el-dialog>

  <el-dialog v-model="data.fromVisibleContent" title="内容详情" width="60%" destroy-on-close>
      <div style="padding: 15px">
        <div v-html="data.content"></div>
      </div>
    <div class="dialog-footer" style="display: flex;justify-content: flex-end">
      <el-button @click="data.fromVisibleContent = false">关 闭</el-button>
    </div>
  </el-dialog>
</template>

<script setup>


import {onBeforeUnmount, shallowRef, onMounted, reactive, ref, nextTick} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import request from "@/utils/request.js";
import {Delete, Edit} from "@element-plus/icons-vue";
import E from "wangeditor"

const data = reactive({
  tableData: [],
  pageNum:1,
  pageSize:10,
  total:0,
  name:'',
  ids:[],
  formVisible: false,  // 编辑新增控制对话框显示
  form: {}, // 表单数据
  content:'',
  editor: null,//富文本编辑器对象
  fromVisibleContent: false,//详情内容对话框显示
  user: JSON.parse(sessionStorage.getItem('user')||'{}'),
  rules: {
    name: [
      { required: true, message: '请输入活动名称', trigger: 'blur' },
    ],
    source: [
      { required: true, message: '请输入活动名称', trigger: 'blur' },
    ],
    content: [
      { required: true, message: '请输入活动详情', trigger: 'blur' },
    ],
  },
})

const formRef=ref()
const fileIdentityFrontList = ref([])
const showPreview = ref(false);
const previewImageUrl = ref('');


//图片上传成功
const handleImgSuccess = (res) => {
  console.log(res.data)
  data.form.img = res.data;
}
//图片上传失败
const handleError=()=>{
  ElMessage.error('上传失败')
}

// 删除
const handleImgRemove = () => {
  data.form.img = ''
  ElMessage.success('图片已删除')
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

const dialogFormVisible = ref(false)



const openDialog = () => {
  dialogFormVisible.value = true;
  // 重置表单数据
  data.form = {
    name: '',
    context: '',
    source: '',
    viewCount: '',
    time: ''
  };
  nextTick(() => {
    initEditor()
  })
};

// 初始化编辑器
const initEditor = () => {
  // 如果编辑器已存在，先销毁
  if (data.editor) {
    data.editor.destroy()
  }

  // 创建新编辑器
  data.editor = new E('#editor')

  // 配置编辑器
  data.editor.config.placeholder = '请输入内容详情...'
  data.editor.config.zIndex = 100
  data.editor.config.height = 500

  // 配置图片上传
  data.editor.config.uploadImgServer = 'http://localhost:9091/files/upload' // 你的图片上传接口
  data.editor.config.uploadFileName = 'file' // 上传文件的参数名
  data.editor.config.uploadImgMaxSize = 2 * 1024 * 1024 // 2M
  data.editor.config.uploadImgAccept = ['jpg', 'jpeg', 'png', 'gif', 'bmp']

  // 处理上传响应
  data.editor.config.uploadImgHooks = {
    // 上传成功回调
    success: function (xhr, editor, result) {
      console.log('上传成功', result)
    },
    // 上传失败回调
    fail: function (xhr, editor, result) {
      console.log('上传失败', result)
      ElMessage.error('图片上传失败')
    },
    // 上传错误回调
    error: function (xhr, editor) {
      console.log('上传错误')
      ElMessage.error('图片上传错误')
    },
    // 超时回调
    timeout: function (xhr, editor) {
      console.log('上传超时')
      ElMessage.error('图片上传超时')
    },
    // 自定义插入图片
    customInsert: function (insertImgFn, result) {
      console.log('自定义插入', result)
      // 根据你的后端返回格式调整
      if (result.code === '200') {
        insertImgFn(result.data)
        ElMessage.success('图片插入成功')
      }
    }
  }

  // 监听内容变化，更新到 form.content
  data.editor.config.onchange = (newHtml) => {
    data.form.content = newHtml
  }

  // 创建编辑器
  data.editor.create()

  // 如果有现有内容，设置到编辑器
  if (data.form.content) {
    data.editor.txt.html(data.form.content)
  }
}

const load=()=>{
  request.get("/news/selectPage",{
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



onMounted(()=>{
  load()
})

const clean=()=>{
  data.name=''
  load()
}

const del=(id)=>{
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete("/news/delete/"+id).then(res=>{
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
    request.delete("/news/deleteBatch",{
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
//查看内容
const handleClick=(row)=>{
    data.content=row.content
    data.fromVisibleContent = true
}


const headupdate=(row)=>{
  data.form=JSON.parse(JSON.stringify(row))
  console.log(data.form)
  dialogFormVisible.value = true;
  // 编辑时也需要初始化编辑器
  nextTick(() => {
    initEditor()
  })
}

const update=()=>{
  request.put("/news/update",data.form).then(res=>{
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


//关闭表单弹窗
const closeFormDialog=()=>{
  data.formVisible=false
}



const sava=async()=>{
  if(!formRef.value){
    ElMessage.error('表单引用未找到')
    return
  }

  try {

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
  request.post("/news/add",data.form).then(res=>{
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


// 组件卸载时销毁编辑器
onBeforeUnmount(() => {
  if (data.editor) {
    data.editor.destroy()
  }
})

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




/* 添加编辑器容器样式 */
#editor {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  min-height: 400px;
}
</style>
