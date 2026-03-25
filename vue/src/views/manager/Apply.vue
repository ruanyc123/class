<template>
  <div class="card">
    <el-input v-model="data.activityName" style="width: 240px;margin-left: 10px;" prefix-icon="Search" placeholder="请输入活动名称查询" clearable/>
    <el-select v-model="data.status" style="width: 240px;margin-left: 10px;" prefix-icon="Search" placeholder="请选择报名状态查询" clearable>
      <el-option label="待审核" value="待审核"></el-option>
      <el-option label="已拒绝" value="已拒绝"></el-option>
      <el-option label="已取消" value="已取消"></el-option>
      <el-option label="待签到" value="待签到"></el-option>
      <el-option label="待签退" value="待签退"></el-option>
      <el-option label="待评价" value="待评价"></el-option>
      <el-option label="已完成" value="已完成"></el-option>
    </el-select>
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
      <el-table-column prop="activityName" label="活动名称" show-overflow-tooltip ></el-table-column>
      <el-table-column property="startTime" label="开始时间"  align="center"/>
      <el-table-column property="endTime" label="结束时间" align="center" />
      <el-table-column property="volunteerName" label="志愿者姓名" align="center" />
      <el-table-column property="reason" label="报名理由"  show-overflow-tooltip/>
      <el-table-column property="status" label="报名状态"  align="center">
        <template v-slot="scope">
          <el-tag v-if="scope.row.status==='待审核'" type="warning">{{ scope.row.status }}</el-tag>
          <el-tag v-if="scope.row.status==='已拒绝'" type="danger">{{ scope.row.status }}</el-tag>
          <el-tag v-if="scope.row.status==='已取消'" type="danger">{{ scope.row.status }}</el-tag>
          <el-tag v-if="scope.row.status==='待签到'" type="primary">{{ scope.row.status }}</el-tag>
          <el-tag v-if="scope.row.status==='待签退'"  effect="plain"  type="primary">{{ scope.row.status }}</el-tag>
          <el-tag v-if="scope.row.status==='待评价'" type="info">{{ scope.row.status }}</el-tag>
          <el-tag v-if="scope.row.status==='已完成'" type="success">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column property="refuseReason" label="拒绝理由"  align="center"/>
      <el-table-column property="time" label="申请时间"  align="center"/>
      <el-table-column  label="操 作" width="200px" align="center">
        <template #default="scope" >
          <el-button type="primary" plain  :disabled="scope.row.status!=='待审核'" @click="headupdate(scope.row)">审核</el-button>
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
  <el-dialog
      v-model="data.formVisible"
      title="活动报名申请审核"
      width="40%"
      close-on-click-modal
      destroy-on-close
  >
    <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="150px" :ref="formRef">
      <div style="margin: 20px;" >
        <el-form-item  prop="status">
          <template #label>
            <span style="font-size: 16px; ">审核状态：</span>
          </template>
          <el-radio-group v-model="data.form.status">
            <el-radio value="待签到" border>通 过</el-radio>
            <el-radio value="已拒绝" border>拒 绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item  prop="refuseReason" v-if="data.form.status==='已拒绝'">
          <template #label>
            <span style="font-size: 16px; ">拒绝理由：</span>
          </template>
          <el-input v-model="data.form.refuseReason" placeholder="请输入拒绝理由" :autosize="{ minRows: 4, maxRows: 10 }"
                    type="textarea"/>
        </el-form-item>
      </div>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="update ">
          保 存
        </el-button>
      </div>
    </template>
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
  activityName:'',
  status: '',
  ids:[],
  formVisible: false,  // 对话框显示
  form: {}, // 表单数据
  rules: {
    refuseReason: [
      { required: true, message: '请输入拒绝理由', trigger: 'blur' },
    ],
    status: [
      { required: true, message: '请选择活动状态', trigger: 'blur' },
    ],
  },
})

const formRef=ref()
const fileIdentityFrontList = ref([])
const dialogFormVisible = ref(false)


const load=()=>{
  request.get("/apply/selectPage",{
    params:{
      pageNum:data.pageNum,
      pageSize:data.pageSize,
      activityName:data.activityName
      ,status:data.status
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
  data.activityName=''
  data.status=''
  load()
}

const del=(id)=>{
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete("/apply/delete/" + id).then(res => {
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
    request.delete("/apply/deleteBatch",{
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
  data.formVisible = true;
}

const update=()=>{
  request.put("/apply/update",data.form).then(res=>{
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
