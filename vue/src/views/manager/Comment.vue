<template>
  <div class="card">
    <el-input v-model="data.details" style="width: 240px;margin-left: 10px;" prefix-icon="Search" placeholder="请输入评论内容查询" clearable/>
    <el-button type="primary" plain style="margin-left: 10px" @click="load">查 询</el-button>
    <el-button type="warning" plain style="margin-left: 10px" @click="clean">重 置</el-button>
  </div>

  <div class="card">
    <el-button type="danger" plain style="margin-left: 20px" @click="deleteBatch">批量删除</el-button>
  </div>

  <div class="card">
    <el-table :data="data.tableData" style="width: 100%"
              border stripe row-key="id"
              size="large"
              @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" />
      <el-table-column prop="relName" label="关联信息" show-overflow-tooltip></el-table-column>
      <el-table-column prop="volunteerName" label="评论者" ></el-table-column>
      <el-table-column property="details" label="评论内容" show-overflow-tooltip/>
      <el-table-column property="module" label="所属模块"  >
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


import { onMounted, reactive} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import request from "@/utils/request.js";
import {Delete} from "@element-plus/icons-vue";

const data = reactive({
  tableData: [],
  pageNum:1,
  pageSize:10,
  total:0,
  details:'',
  ids:[],
  content:'',
  editor: null,//富文本编辑器对象
  commentTypeList:[],
  fromVisibleContent: false,//详情内容对话框显示
})


const load=()=>{
  request.get("/comment/selectPage",{
    params:{
      pageNum:data.pageNum,
      pageSize:data.pageSize,
      details:data.details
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
  data.details=''
  load()
}

const del=(id)=>{
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete("/comment/delete/"+id).then(res=>{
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
    request.delete("/comment/deleteBatch",{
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
