<template>
  <div class="card">
    <el-input v-model="data.volunteerName" style="width: 240px;margin-left: 10px;" prefix-icon="Search" placeholder="请输入志愿者名称查询" clearable/>
    <el-select
        v-model="data.status"
        style="width: 200px; margin-left: 10px"
        placeholder="请选择处理状态"
        clearable
    >
      <el-option label="待处理" value="待处理" />
      <el-option label="已处理" value="已处理" />
      <el-option label="已拒绝" value="已拒绝" />
    </el-select>
    <el-button type="primary" plain style="margin-left: 10px" @click="load">查 询</el-button>
    <el-button type="warning" plain style="margin-left: 10px" @click="clean">重 置</el-button>
  </div>

  <div class="card">
    <el-button type="danger" plain style="margin-left: 20px" @click="deleteBatch">批量删除</el-button>
  </div>

  <el-table
    :data="data.tableData"
    stripe border
    row-key="id"
    style="width: 100%"
    @selection-change="handleSelectionChange"
  >
    <el-table-column type="selection" width="55" />
    <el-table-column prop="activityName" label="活动名称" show-overflow-tooltip></el-table-column>
    <el-table-column prop="volunteerName" label="志愿者姓名" show-overflow-tooltip></el-table-column>
    <el-table-column prop="oldHours" label="调整前工时" show-overflow-tooltip></el-table-column>
    <el-table-column prop="newHours" label="调整后工时" show-overflow-tooltip></el-table-column>
    <el-table-column prop="applyReason" label="申请理由" show-overflow-tooltip></el-table-column>
    <el-table-column prop="material" label="佐证材料" show-overflow-tooltip>
      <template v-slot="scope">
        <el-image
            v-if="scope.row.material"
            :src="scope.row.material"
            :preview-src-list="[scope.row.material]"
            style="width: 70px; height: 50px"
            preview-teleported
        ></el-image>
      </template>
    </el-table-column>
    <el-table-column prop="refuseReason" label="拒绝理由" show-overflow-tooltip></el-table-column>
    <el-table-column property="status" label="认证状态"  align="center">
      <template v-slot="scope">
        <el-tag v-if="scope.row.status==='待处理'" type="info">{{ scope.row.status }}</el-tag>
        <el-tag v-if="scope.row.status==='已处理'" type="success">{{ scope.row.status }}</el-tag>
        <el-tag v-if="scope.row.status==='已拒绝'" type="danger">{{ scope.row.status}}</el-tag>
      </template>
    </el-table-column>
    <el-table-column  label="操 作" width="200px" align="center">
      <template #default="scope" >
        <el-button type="primary" plain
                   @click="headupdate(scope.row)"
                   :disabled="scope.row.status==='已处理'||scope.row.status==='已拒绝'"
        >处理申请</el-button>
        <el-button type="danger" link :icon="Delete"
                   @click="del(scope.row.id)"
        >删除</el-button>
      </template>
    </el-table-column>

  </el-table>

  <el-dialog v-model="data.actVisible" title="活动详情" width="50%" destroy-on-close>
    <div style="padding: 15px">
      <div v-html="data.content"></div>
    </div>
    <div class="dialog-footer" style="display: flex;justify-content: flex-end">
      <el-button @click="data.actVisible = false">关 闭</el-button>
    </div>
  </el-dialog>

  <el-dialog v-model="data.formVisible" title="记录详情" width="50%" destroy-on-close>
    <el-form :model="data.form" :rules="data.rules" ref="formRef" label-width="130px" style="padding: 20px">
      <el-form-item label="活动名称：" prop="activityName">
        <el-input v-model="data.form.activityName" autocomplete="off" placeholder="请输入活动名称" :disabled="true"/>
      </el-form-item>
      <el-form-item label="活动详情：" prop="activityDetail">
        <el-button
            type="primary"
            text
            bg
            @click="data.actVisible=true"
        >查看内容
        </el-button>
      </el-form-item>
      <el-form-item label="志愿者姓名：" prop="volunteerName">
        <el-input v-model="data.form.volunteerName" autocomplete="off" placeholder="请输入志愿者姓名" :disabled="true"/>
      </el-form-item>
      <el-form-item label="初始工时：" prop="oldHours">
        <el-input-number v-model="data.form.oldHours" autocomplete="off"  :precision="1" :step="0.5" :disabled="true"/>
      </el-form-item>
      <el-form-item label="申请理由：" prop="applyReason">
        <el-input v-model="data.form.applyReason" autocomplete="off" placeholder="无" :disabled="true"/>
      </el-form-item>
      <el-form-item label="佐证材料：" prop="material">
        <img
            v-if="data.form.material"
            :src="data.form.material"
            style="max-width: 100%; max-height: 300px;"
        />
        <span v-else>无</span>
      </el-form-item>
      <el-form-item label="处 理：" prop="status">
        <el-radio-group v-model="data.form.status">
          <el-radio value="已处理"  border>调整并认证</el-radio>
          <el-radio value="已拒绝"  border>驳回申请</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="签到时间：" v-if="data.form.status === '已处理'" prop="signInTime">
        <el-date-picker
            v-model="data.form.signInTime"
            type="datetime"
            placeholder="选择开始时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
        />
      </el-form-item>

      <el-form-item label="签退时间：" v-if="data.form.status === '已处理'" prop="signOutTime">
        <el-date-picker
            v-model="data.form.signOutTime"
            type="datetime"
            placeholder="选择结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
            :disabled="!data.form.signInTime"
        />
      </el-form-item>
      <el-form-item label="调整工时：" prop="newHours" v-if="data.form.status === '已处理'">
        <el-input-number v-model="data.form.newHours" autocomplete="off" placeholder="请输入调整后工时" :precision="1" :step="0.5"/>
      </el-form-item>
      <el-form-item label="驳回理由：" prop="reason" v-if="data.form.status === '已拒绝'">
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
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="sava">确 认</el-button>
      </div>
    </template>
  </el-dialog>




</template>

<script setup>
import request from "@/utils/request.js";
import {onMounted, reactive, ref} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";
import {Delete, Edit} from "@element-plus/icons-vue";

const data = reactive({
  pageNum:1,
  pageSize:10,
  volunteerName:"",
  formVisible: false,  // 编辑新增控制对话框显示
  form: {}, // 表单数据
  tableData:[],//表格数据
  actVisible: false,
  status:"待处理",
  ids:[],
  content: "",
  total:0,

  rules: {
    status: [
      { required: true, message: '请选择调整状态', trigger: 'blur' },
    ],
    reason: [
      { required: true, message: '请选择拒绝理由', trigger: 'blur' },
    ],
    newHours: [
      { required: true, message: '请输入调整工时', trigger: 'blur' },
    ],
    signInTime: [
        { required: true, message: '请选择签到时间', trigger: 'blur' },
    ],
    signOutTime: [
        { required: true, message: '请选择签退时间', trigger: 'blur' },
    ],
  },
})

const formRef=ref();

const load=()=>{
  request.get("/hoursChange/selectPage",{
    params:{
      pageNum:data.pageNum,
      pageSize:data.pageSize,
      volunteerName:data.volunteerName,
      status:data.status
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



onMounted(()=>{
  load()
})

const clean=()=>{
  data.volunteerName=''
  data.status='待处理'
  load()
}

const deleteBatch=()=>{
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete("/hoursChange/deleteBatch",{
      params:{
        ids:data.ids
      }
    }).then(res=>{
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

const handleSelectionChange=(val)=> {
  data.ids=val.map(v=>v.id)//map遍历
}

const headupdate=(row)=>{
  data.form=JSON.parse(JSON.stringify(row))
  request.get("/checkIn/selectById/"+row.checkInId).then(res=>{
    if(res.code==='200'){
      data.form.signInTime=res.data.signInTime
      data.form.signOutTime=res.data.signOutTime
      console.log(data.form)
    }else{
      ElMessage.error(res.msg)
    }
  })

  request.get("/activity/selectById/"+row.activityId).then(res=>{
    if(res.code==='200'){
      data.content=res.data.content
    }else{
      ElMessage.error(res.msg)
    }
  })
  data.formVisible=true
}

const sava = async() => {
  if(!formRef.value){
    ElMessage.error('表单引用未找到')
    return
  }



  try {
    request.put("/hoursChange/update",data.form).then(res=>{
      if(res.code==='200') {
        ElMessage.success("修改成功")
        load()
        data.formVisible=false
      }else{
        ElMessage.error(res.msg)
      }
    })

  }catch (error) {
    ElMessage.error('请完善表单信息')
  }
}

// 结束时间不能早于开始时间
const endDateDisabled = (time) => {
  if (data.form.signInTime) {
    const signInTime = new Date(data.form.signInTime)
    return time.getTime() <= signInTime.getTime()
  }
  return false
}


</script>


<style scoped>

</style>
