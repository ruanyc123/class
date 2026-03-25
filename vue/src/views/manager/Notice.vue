<template>
  <div class="card">
    <el-input v-model="data.title" style="width: 240px;margin-left: 10px" prefix-icon="Search" placeholder="请输入公告标题查询" clearable></el-input>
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
      <el-table-column type="selection" width="55"></el-table-column>
      <el-table-column prop="title" label="公告标题" show-overflow-tooltip/>
      <el-table-column prop="content" label="公告内容" show-overflow-tooltip/>
      <el-table-column prop="time" label="发布时间" />
      <el-table-column label="操作" width="200px" v-if="data.user.role==='ADMIN'">
        <template v-slot="scope">
          <el-button type="primary" text :icon="Edit" @click="handleEdit(scope.row)" >编辑</el-button>
          <el-button type="danger" text :icon="Delete" @click="handleDelete(scope.row)" >删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>

  <div class="card" >
    <el-pagination background layout="prev, pager, next,total"
                   :total=data.total
                   @current-change="handleCurrentChange"
                   :page-size="data.pageSize"
                    @size-change="handleSizeChange"
                   :current-page="data.pageNum"
                    />
  </div>

  <el-dialog title="公告信息" v-model="data.formVisible" width="50%">
    <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px">
      <el-form-item label="公告标题" prop="title">
        <el-input v-model="data.form.title" placeholder="请输入公告标题"></el-input>
      </el-form-item>
      <el-form-item label="公告内容" prop="content">
        <el-input v-model="data.form.content" type="textarea" :rows="4" placeholder="请输入内容"></el-input>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="data.formVisible=false">取 消</el-button>
      <el-button type="primary" @click="save">确 定</el-button>
    </template>
  </el-dialog>
</template>


<script setup>

import {onMounted, reactive, ref} from "vue";
import axios from "axios";
import request from "@/utils/request.js";
import {ElMessage, ElMessageBox} from "element-plus";
import {Delete, Edit} from "@element-plus/icons-vue";

const data = reactive({
  title: '',
  form:{},
  tableData:[],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  ids:[],
  formVisible: false,
  user:JSON.parse(sessionStorage.getItem('user')||'{}'),
  rules: {
    title: [
      { required: true, message: '请输入标题', trigger: 'blur' },
      { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
    ],
    content: [
      { required: true, message: '请输入内容', trigger: 'blur' }
    ]
  }
})

const formRef = ref()

onMounted(() => {
  load()
})

const load = () => {
  request.get('/notice/selectPage', {
    params: {
      title: data.title,
      pageNum: data.pageNum,
      pageSize: data.pageSize
    }
  }).then(res => {
    if(res.code==='200'){
      data.tableData=res.data.list
      data.total=res.data.total
      data.pageNum=res.data.pageNum
      data.pageSize=res.data.pageSize
      console.log(res.data)
    }
  })
}

const clean = () => {
  data.title = ''
  load()
}

const handleSelectionChange=(val) => {
  data.ids = val.map(item => item.id)
}

const deleteBatch=()=>{
  if (data.ids.length === 0) {
    ElMessage.warning("请选择要删除的记录")
    return
  }
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete("/notice/deleteBatch", {
      data: data.ids
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success("删除成功")
        load()
      }
    })
  }).catch(err => {
    console.error(err)
  })
}

const handleDelete=(row)=>{
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete("/notice/delete/" + row.id).then(res => {
      if (res.code === '200') {
        ElMessage.success("删除成功")
        load()
      }
    })
  }).catch(err => {
    console.error(err)
  })
}

const handleCurrentChange=(pageNum) => {
  data.pageNum = pageNum
  load()
}

const handleSizeChange=(pageSize)=>{
  data.pageSize=pageSize
  load()
}

const openDialog=() => {
  data.form={}
  data.formVisible=true
}

const save=async () => {
  if(!formRef.value){
    ElMessage.error("表单引用未找到！")
     return
  }

  try{
    await formRef.value.validate()
    if(data.form.id){
     await update()
    }else{
     await add()
    }
  }catch(error){
    ElMessage.error("请完善表单信息")
  }


}

const add=() => {
  request.post('/notice/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success("保存成功")
      load()
    }else{
      ElMessage.error(res.msg)
    }
  })
  data.formVisible=false
}

const update=() => {
  request.put('/notice/update', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success("保存成功")
      load()
    }else{
      ElMessage.error(res.msg)
    }
  })
  data.formVisible=false
}

const handleEdit=(row) => {
  data.form=JSON.parse(JSON.stringify(row))
  data.formVisible=true
}
</script>


<style scoped>

</style>
