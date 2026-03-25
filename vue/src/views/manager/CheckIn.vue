<template>
  <div class="card">
    <el-input v-model="data.activityName" style="width: 240px;margin-left: 10px;" prefix-icon="Search" placeholder="请输入活动名称查询" clearable/>
    <el-button type="primary" plain style="margin-left: 10px" @click="load">查 询</el-button>
    <el-button type="warning" plain style="margin-left: 10px" @click="clean">重 置</el-button>
  </div>


  <div class="card">
    <el-table :data="data.tableData" style="width: 100%"
              border stripe row-key="id"
              size="large"
              @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" />
      <el-table-column prop="activityName" label="活动名称" show-overflow-tooltip ></el-table-column>
      <el-table-column property="volunteerName" label="志愿者姓名" align="center" />
      <el-table-column property="signInTime" label="签到时间"  align="center"/>
      <el-table-column property="signOutTime" label="签退时间" align="center" />
      <el-table-column property="hours" label="工 时" align="center" />
      <el-table-column property="checkInStatus" label="打卡状态"  align="center">
        <template v-slot="scope">
          <el-tag v-if="scope.row.checkInStatus==='已签到'" type="primary">{{ scope.row.checkInStatus }}</el-tag>
          <el-tag v-if="scope.row.checkInStatus==='已签退'" type="success">{{ scope.row.checkInStatus }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column property="status" label="认证状态"  align="center">
        <template v-slot="scope">
          <el-tag v-if="scope.row.status==='待认证'" type="info">{{ scope.row.status }}</el-tag>
          <el-tag v-if="scope.row.status==='已认证'" type="success">{{ scope.row.status }}</el-tag>
          <el-tag v-if="scope.row.status==='待签退'" type="warning">{{ scope.row.status}}</el-tag>
          <el-tag v-if="scope.row.status==='已拒绝'" type="danger">{{ scope.row.status }}</el-tag>
          <el-tag v-if="scope.row.status==='异常'" type="danger">{{ scope.row.status}}</el-tag>
        </template>
      </el-table-column>
      <el-table-column property="reason" label="未通过认证原因"  align="center" >
        <template v-slot="scope">
          <el-tag v-if="scope.row.reason" type="danger">{{ scope.row.reason }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column  label="操 作" width="200px" align="center">
        <template #default="scope"  >
          <el-button type="warning" plain  @click="headupdate(scope.row)" :disabled="scope.row.status!=='待认证'">认 证</el-button>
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

  <el-dialog v-model="dialogFormVisible" title="记录信息" width="50%" destroy-on-close>
    <el-form :model="data.form" :rules="data.rules" ref="formRef" label-width="130px" style="padding: 20px">
      <el-form-item label="活动名称：" prop="activityName">
        <el-input v-model="data.form.activityName" autocomplete="off" placeholder="请输入活动名称" :disabled="true"/>
      </el-form-item>
      <el-form-item label="志愿者姓名：" prop="volunteerName">
        <el-input v-model="data.form.volunteerName" autocomplete="off" placeholder="请输入志愿者姓名" :disabled="true"/>
      </el-form-item>
      <el-form-item label="签到时间：" prop="signInTime">
        <el-input v-model="data.form.signInTime" autocomplete="off" placeholder="请输入签到时间" :disabled="true"/>
      </el-form-item>
      <el-form-item label="签退时间：" prop="signOutTime">
        <el-input v-model="data.form.signOutTime" autocomplete="off" placeholder="请输入签退时间" :disabled="true"/>
      </el-form-item>
      <el-form-item label="工 时：" prop="hours">
        <el-input-number v-model="data.form.hours" autocomplete="off" :precision="1" :step="0.5"/>
      </el-form-item>
      <el-form-item label="认 证：" prop="status">
        <el-radio-group v-model="data.form.status">
          <el-radio value="已认证"  border>通过认证</el-radio>
          <el-radio value="已拒绝"  border>拒绝认证</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="拒绝理由：" prop="reason" v-if="data.form.status === '已拒绝'">
        <el-input
            v-model="data.form.reason"
            type="textarea"
            :rows="3"
            placeholder="请输入拒绝理由"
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
  ids:[],
  formVisible: false,  // 对话框显示
  form: {}, // 表单数据
  rules: {
    status: [
      { required: true, message: '请选择认证状态', trigger: 'blur' },
    ],
    reason: [
      { required: true, message: '请选择拒绝理由', trigger: 'blur' },
    ],
  },
})

const formRef=ref()
const dialogFormVisible = ref(false)


const load=()=>{
  request.get("/checkIn/selectPage",{
    params:{
      pageNum:data.pageNum,
      pageSize:data.pageSize,
      activityName:data.activityName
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
  load()
}


const deleteBatch=()=>{
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete("/checkIn/deleteBatch",{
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


const headupdate=(row)=>{
  data.form=JSON.parse(JSON.stringify(row))
  console.log(data.form)
  data.form.status='已认证'
  dialogFormVisible.value = true;
}

const sava = async() => {
  if(!formRef.value){
    ElMessage.error('表单引用未找到')
    return
  }

  try {
    request.put("/checkIn/update",data.form).then(res=>{
      if(res.code==='200') {
        ElMessage.success("修改成功")
        load()
      }else{
        ElMessage.error(res.msg)
      }
      dialogFormVisible.value = false
    })
  }catch (error) {
    ElMessage.error('请完善表单信息')
  }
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
</style>
