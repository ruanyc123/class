<template>
    <div class="card">
      <el-input v-model="data.name" style="width: 240px;margin-left: 10px;" prefix-icon="Search" placeholder="请输入活动名称查询" clearable/>
      <el-button type="primary" plain style="margin-left: 10px" @click="load">查 询</el-button>
      <el-button type="warning" plain style="margin-left: 10px" @click="clean">重 置</el-button>
    </div>

    <div class="card">
      <!--    <el-button type="success" plain style="margin-left: 10px" @click="openDialog">新 增</el-button>-->
      <el-button type="danger" plain style="margin-left: 20px" @click="deleteBatch">批量删除</el-button>
    </div>

    <div class="card">
      <el-table :data="data.tableData" style="width: 100%"
                border stripe row-key="id"
                @selection-change="handleSelectionChange">
        <el-table-column type="selection" width="55" />
        <el-table-column prop="name" label="活动名称" show-overflow-tooltip></el-table-column>
        <el-table-column label="活动图片" width="100px">
          <template v-slot="scope">
            <el-image
                v-if="scope.row.img"
                :src="scope.row.img"
                :preview-src-list="[scope.row.img]"
                style="width: 70px; height: 50px"
                preview-teleported
            ></el-image>
          </template>
        </el-table-column>
        <el-table-column property="activityTypeName" label="活动分类" />
        <el-table-column property="intro" label="活动简介" show-overflow-tooltip/>
        <el-table-column property="startTime" label="开始时间"  />
        <el-table-column property="endTime" label="结束时间"  />
        <el-table-column property="points" label="活动积分"  />
        <el-table-column property="address" label="活动地址"  show-overflow-tooltip/>
        <el-table-column property="content" label="活动详情"  >
          <template v-slot="scope">
            <el-button
                type="primary"
                text
                bg
                @click="handleClick(scope.row.content)"
            >查看内容
            </el-button>
          </template>
        </el-table-column>
        <el-table-column property="organizerName" label="发布者"  />
        <el-table-column property="maxNum" label="目标人数"  />
        <el-table-column property="currentNum" label="报名人数"  />
        <el-table-column property="status" label="活动状态"  >
          <template v-slot="scope">
            <el-tag v-if="scope.row.status === '审核中'" type="primary">审核中</el-tag>
            <el-tag v-if="scope.row.status === '审核驳回'" type="danger">审核驳回</el-tag>
            <el-tag v-if="scope.row.status === '筹备中'" type="info">筹备中</el-tag>
            <el-tag v-if="scope.row.status === '报名中'" type="primary">报名中</el-tag>
            <el-tag v-if="scope.row.status === '进行中'" type="success">进行中</el-tag>
            <el-tag v-if="scope.row.status === '已结束'" type="danger">已结束</el-tag>
          </template>
        </el-table-column>
        <el-table-column  label="操 作" width="150px" v-if="data.user.role==='ADMIN'">
          <template #default="scope" >
            <el-button type="primary" link  :icon="Edit"
                       @click="headupdate(scope.row)"
            >编辑</el-button>
            <el-button type="danger" link :icon="Delete"
                       @click="del(scope.row.id)"
            >删除</el-button>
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


  <el-dialog v-model="dialogFormVisible" title="活动信息" width="50%" destroy-on-close>
    <el-form :model="data.form" :rules="data.rules" ref="formRef" label-width="130px" style="padding: 20px">
      <el-form-item label="活动名称：" prop="name">
        <el-input v-model="data.form.name" autocomplete="off" placeholder="请输入活动名称"/>
      </el-form-item>
      <el-form-item label="活动分类：" prop="activityTypeId">
        <el-select v-model="data.form.activityTypeId"  style="width: 240px">
          <el-option
              v-for="item in data.activityTypeList"
              :key="item.id"
              :label="item.name"
              :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item label="活动图片：" >
        <el-upload
            v-model:file-list="fileIdentityFrontList"
            class="upload-demo"
            action="http://localhost:9091/files/upload"
            :on-preview="handlePreview"
            :on-remove="handleImgRemove"
            :before-upload="beforeUpload"
            :on-success="handleImgSuccess"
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
      <el-form-item label="活动简介：" prop="intro">
        <el-input v-model="data.form.intro"
                  autocomplete="off"
                  type="textarea" rows="4"
                  placeholder="请输入活动简介"/>
      </el-form-item>
      <el-form-item label="开始时间">
        <el-date-picker
            v-model="data.form.startTime"
            type="datetime"
            placeholder="选择开始时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
        />
      </el-form-item>

      <el-form-item label="结束时间">
        <el-date-picker
            v-model="data.form.endTime"
            type="datetime"
            placeholder="选择结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
            :disabled="!data.form.startTime"
            :disabled-date="endDateDisabled"
        />
      </el-form-item>
      <el-form-item label="活动积分：" prop="points">
        <el-input-number min="1" max="1000" v-model="data.form.points" autocomplete="off" placeholder="请输入积分"/>
      </el-form-item>
      <el-form-item label="活动地址：" prop="address">
        <el-input v-model="data.form.address" autocomplete="off" type="textarea" rows="3" placeholder="请输入活动地址"/>
      </el-form-item>
      <el-form-item label="最大参加人数：" prop="maxNum" >
        <el-input-number min="1" max="1000"  v-model="data.form.maxNum" autocomplete="off" placeholder="请输入最大参加人数"/>
      </el-form-item>
      <el-form-item label="活动状态：" prop="status">
        <el-radio-group v-model="data.form.status">
          <el-radio label="审核中">审核中</el-radio>
          <el-radio label="审核驳回">审核驳回</el-radio>
          <el-radio label="筹备中">筹备中</el-radio>
          <el-radio label="报名中">报名中</el-radio>
          <el-radio label="进行中">进行中</el-radio>
          <el-radio label="已结束">已结束</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="内容详情：" prop="content">
        <div id="editor">

        </div>
      </el-form-item>

    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="sava">确 认</el-button>
      </div>
    </template>
  </el-dialog>

  <el-dialog v-model="data.fromVisibleContent" title="活动详情" width="50%" destroy-on-close>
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
  activityTypeList:[],
  fromVisibleContent: false,//详情内容对话框显示
  user:JSON.parse(sessionStorage.getItem("user")||"{}"),
  rules: {
    name: [
      { required: true, message: '请输入活动名称', trigger: 'blur' },
    ],
    activityTypeId: [
      { required: true, message: '请选择活动分类', trigger: 'blur' },
    ],
    img: [
      { required: true, message: '请上传活动图片', trigger: 'blur' },
    ],
    intro: [
      { required: true, message: '请输入活动简介', trigger: 'blur' },
    ],
    startTime: [
      { required: true, message: '请选择开始时间', trigger: 'blur' },
    ],
    endTime: [
      { required: true, message: '请选择结束时间', trigger: 'blur' },
    ],
    points: [
      { required: true, message: '请输入活动积分', trigger: 'blur' },
    ],
    address: [
      { required: true, message: '请输入活动地址', trigger: 'blur' },
    ],
    content: [
      { required: true, message: '请输入活动详情', trigger: 'blur' },
    ],
    maxNum: [
      { required: true, message: '请输入最大参加人数', trigger: 'blur' },
    ],
    status: [
      { required: true, message: '请选择活动状态', trigger: 'blur' },
    ],
  },
})

const formRef=ref()
const fileIdentityFrontList = ref([])
const showPreview = ref(false);
const previewImageUrl = ref('');

//预览
const handlePreview = (file) => {
  console.log('预览文件:', file)
  previewImageUrl.value = file.url || file.response?.data
  showPreview.value = true
}
//关闭预览
const closePreview = () => {
  showPreview.value = false;
  previewImageUrl.value = '';
};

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
  data.form = {};
  fileIdentityFrontList.value=[]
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
  request.get("/activity/selectPage",{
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

const loadActivityType=()=>{
  request.get("/activityType/selectAll").then(res=>{
    if(res.code==='200') {
      data.activityTypeList = res.data
    }else{
      ElMessage.error(res.message)
    }
    console.log(res)
  })
}


onMounted(()=>{
  load()
  loadActivityType()
})

const clean=()=>{
  data.name=''
  load()
}

const del=(id)=>{
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete("/activity/delete/" + id).then(res => {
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

const deleteBatch=()=>{
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete("/activity/deleteBatch", {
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
//查看活动详情
const handleClick=(content)=>{
    data.content=content
    data.fromVisibleContent = true
}

// 结束时间不能早于开始时间
const endDateDisabled = (time) => {
  if (data.form.startTime) {
    const startTime = new Date(data.form.startTime)
    return time.getTime() < startTime.getTime()
  }
  return false
}

const headupdate=(row)=>{
  data.form=JSON.parse(JSON.stringify(row))
  console.log(data.form)
  if (row.img) {
    fileIdentityFrontList.value = [{
      name: '活动图片',
      url: row.img,
      response: {
        data: row.img
      }
    }];
  } else {
    fileIdentityFrontList.value = [];
  }
  dialogFormVisible.value = true;
  // 编辑时也需要初始化编辑器
  nextTick(() => {
    initEditor()
  })
}

const update=()=>{
  request.put("/activity/update",data.form).then(res=>{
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


const sava = async() => {
  if(!formRef.value){
    ElMessage.error('表单引用未找到')
    return
  }

  try {
    if(!data.form.img){
      ElMessage.error('请上传活动图片')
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
  request.post("/activity/add",data.form).then(res=>{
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
