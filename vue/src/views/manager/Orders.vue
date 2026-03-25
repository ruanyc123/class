<template>
  <div class="card">
    <el-input v-model="data.orderNo" style="width: 240px;margin-left: 10px;" prefix-icon="Search" placeholder="请输入评论内容查询" clearable/>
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
      <el-table-column prop="orderNo" label="订单号" show-overflow-tooltip></el-table-column>
      <el-table-column prop="goodsName" label="商品名称" show-overflow-tooltip></el-table-column>
      <el-table-column property="volunteerName" label="志愿者名称" show-overflow-tooltip/>
      <el-table-column property="num" label="兑换数量"  />
      <el-table-column property="points" label="消耗积分"  />
      <el-table-column property="consigneeName" label="收货人名称"  />
      <el-table-column property="consigneePhone" label="收货人电话"  />
      <el-table-column property="consigneeAddress" label="收货人地址"  show-overflow-tooltip/>
      <el-table-column property="status" label="订单状态"  />
      <el-table-column property="time" label="创建时间"  />
      <el-table-column  label="操 作" width="200px">
        <template #default="scope" >
          <el-button type="success"   @click="changeStatus(scope.row)" :disabled="scope.row.status!=='待发货'">发 货</el-button>
          <el-button type="danger" link :icon="Delete" @click="del(scope.row.id)">删 除</el-button>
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



</template>

<script setup>


import { onMounted, reactive} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import request from "@/utils/request.js";
import {Check, Delete} from "@element-plus/icons-vue";

const data = reactive({
  tableData: [],
  pageNum:1,
  pageSize:10,
  total:0,
  orderNo:'',
  ids:[],
  form:{}
})


const load=()=>{
  request.get("/orders/selectPage",{
    params:{
      pageNum:data.pageNum,
      pageSize:data.pageSize,
      orderNo:data.orderNo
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
  data.orderNo=''
  load()
}

const del=(id)=>{
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete("/orders/delete/"+id).then(res=>{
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
    request.delete("/orders/deleteBatch",{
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


const changeStatus=(row)=>{
  data.form = JSON.parse(JSON.stringify(row));
  data.form.status='待签收'
  request.put("/orders/update",data.form).then(res=>{
    if(res.code==='200'){
      ElMessage.success("修改成功")
      load()
    }else{
      ElMessage.error(res.msg)
    }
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




/* 添加编辑器容器样式 */
#editor {
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  min-height: 400px;
}
</style>
