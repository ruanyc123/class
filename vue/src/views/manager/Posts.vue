<template>
  <div class="card">
    <el-input v-model="data.name" style="width: 240px;margin-left: 10px;" prefix-icon="Search" placeholder="请输入活动名称查询" clearable/>
    <el-button type="primary" plain style="margin-left: 10px" @click="load">查 询</el-button>
    <el-button type="warning" plain style="margin-left: 10px" @click="clean">重 置</el-button>
  </div>

  <div class="card">
    <el-button type="danger" plain style="margin-left: 20px" @click="deleteBatch">批量删除</el-button>
  </div>

  <div class="card">
    <el-table :data="data.tableData" style="width: 100%"
              border stripe row-key="id"
              @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" />
      <el-table-column prop="name" label="帖子标题" show-overflow-tooltip></el-table-column>
      <el-table-column prop="volunteerName" label="帖子作者" ></el-table-column>
      <el-table-column label="封面图片" width="100px">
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
      <el-table-column property="postTypeName" label="分类名称" />
      <el-table-column property="intro" label="帖子简介" show-overflow-tooltip/>
      <el-table-column property="content" label="内容详情"  >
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
      <el-table-column property="status" label="审核状态"  >
        <template v-slot="scope">
          <el-tag size="large"   v-if="scope.row.status === '待审核'" type="primary">待审核</el-tag>
          <el-tag size="large"   v-if="scope.row.status === '审核通过'" type="success">审核通过</el-tag>
        </template>
      </el-table-column>
      <el-table-column property="time" label="创建时间"  />
      <el-table-column  label="操 作" width="150px">
        <template #default="scope" >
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
  content:'',
  editor: null,//富文本编辑器对象
  postTypeList:[],
  fromVisibleContent: false,//详情内容对话框显示
})

const formRef=ref()
const fileIdentityFrontList = ref([])
const showPreview = ref(false);
const previewImageUrl = ref('');



const load=()=>{
  request.get("/posts/selectPage",{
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

const loadPostType=()=>{
  request.get("/postType/selectAll").then(res=>{
    if(res.code==='200') {
      data.postTypeList = res.data
    }else{
      ElMessage.error(res.message)
    }
    console.log(res)
  })
}


onMounted(()=>{
  load()
  loadPostType()
})

const clean=()=>{
  data.name=''
  load()
}

const del=(id)=>{
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete("/posts/delete/"+id).then(res=>{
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
    request.delete("/posts/deleteBatch",{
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
//查看活动详情
const handleClick=(content)=>{
    data.content=content
    data.fromVisibleContent = true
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
