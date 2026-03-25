<template>
  <div class="card">
    <el-input v-model="data.name" style="width: 240px;margin-left: 10px;" prefix-icon="Search" placeholder="请输入活动名称查询" clearable/>
    <el-select v-model="data.status" style="width: 240px;margin-left: 10px;" prefix-icon="Search" placeholder="请选择审核状态查询" clearable>
      <el-option label="审核中" value="审核中"></el-option>
      <el-option label="筹备中" value="筹备中"></el-option>
      <el-option label="审核驳回" value="审核驳回"></el-option>
      <el-option label="报名中" value="报名中"></el-option>
      <el-option label="进行中" value="进行中"></el-option>
      <el-option label="已结束" value="已结束"></el-option>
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
      <el-table-column prop="name" label="活动名称" show-overflow-tooltip></el-table-column>
      <el-table-column prop="organizerName" label="组织者姓名" show-overflow-tooltip></el-table-column>
      <el-table-column prop="activityTypeName" label="活动类型" align="center" />
      <el-table-column prop="intro" label="活动简介" show-overflow-tooltip></el-table-column>
      <el-table-column property="startTime" label="开始时间" align="center"/>
      <el-table-column property="endTime" label="结束时间" align="center" />
      <el-table-column property="applyTime" label="报名时间" align="center" />
      <el-table-column property="address" label="活动地点" show-overflow-tooltip/>
      <el-table-column property="maxNum" label="最大人数" align="center" />
      <el-table-column property="points" label="活动积分" align="center" />
      <el-table-column prop="status" label="审核状态" align="center">
        <template v-slot="scope">
          <el-tag v-if="scope.row.status==='审核中'" type="warning">{{ scope.row.status }}</el-tag>
          <el-tag v-if="scope.row.status==='筹备中'" type="success">{{ scope.row.status }}</el-tag>
          <el-tag v-if="scope.row.status==='审核驳回'" type="danger">{{ scope.row.status }}</el-tag>
          <el-tag v-if="scope.row.status==='报名中'" type="primary">{{ scope.row.status }}</el-tag>
          <el-tag v-if="scope.row.status==='进行中'" type="">{{ scope.row.status }}</el-tag>
          <el-tag v-if="scope.row.status==='已结束'" type="info">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="refuseReason" label="驳回原因" show-overflow-tooltip align="center" />
      <el-table-column property="time" label="创建时间" align="center"/>
      <el-table-column label="操 作" width="300px" align="center">
        <template #default="scope">
          <el-button type="primary" plain :disabled="scope.row.status!=='审核中'" @click="audit(scope.row)">审 核</el-button>
          <el-button type="success" plain @click="viewDetail(scope.row)">查 看</el-button>
          <el-button type="danger" link :icon="Delete" @click="del(scope.row.id)">删 除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>

  <div class="card" v-if="data.total">
    <el-pagination background layout="total,prev, pager, next"
                   :total="data.total"
                   :page-size="data.pageSize"
                   @size-change="handleSizeChange"
                   @current-change="handleCurrentChange"
                   :current-page="data.pageNum"
    />
  </div>

  <!-- 审核对话框 -->
  <el-dialog
      v-model="data.formVisible"
      title="活动发布申请审核"
      width="40%"
      close-on-click-modal
      destroy-on-close
  >
    <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="120px">
      <div style="margin: 20px;">
        <el-form-item label="活动名称：">
          <span style="font-size: 16px;">{{ data.form.name }}</span>
        </el-form-item>
        <el-form-item label="组织者：">
          <span style="font-size: 16px;">{{ data.form.organizerName }}</span>
        </el-form-item>
        <el-form-item label="活动简介：">
          <span style="font-size: 16px;">{{ data.form.intro }}</span>
        </el-form-item>
        <el-form-item prop="status">
          <template #label>
            <span style="font-size: 16px;">审核结果：</span>
          </template>
          <el-radio-group v-model="data.form.status">
            <el-radio value="筹备中" border>通 过</el-radio>
            <el-radio value="审核驳回" border>驳 回</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item prop="refuseReason" v-if="data.form.status==='审核驳回'">
          <template #label>
            <span style="font-size: 16px;">驳回原因：</span>
          </template>
          <el-input
              v-model="data.form.refuseReason"
              placeholder="请输入驳回原因"
              :autosize="{ minRows: 4, maxRows: 10 }"
              type="textarea"
              maxlength="200"
              show-word-limit
          />
        </el-form-item>
      </div>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="update">
          保 存
        </el-button>
      </div>
    </template>
  </el-dialog>

  <!-- 查看详情对话框 -->
  <el-dialog
      v-model="data.detailVisible"
      title="活动详情"
      width="60%"
      destroy-on-close
  >
    <div style="padding: 15px;">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="活动名称">{{ data.currentRow.name }}</el-descriptions-item>
        <el-descriptions-item label="组织者">{{ data.currentRow.organizerName }}</el-descriptions-item>
        <el-descriptions-item label="活动类型">{{ data.currentRow.activityTypeName }}</el-descriptions-item>
        <el-descriptions-item label="活动积分">{{ data.currentRow.points }} 分</el-descriptions-item>
        <el-descriptions-item label="活动时间">
          {{ data.currentRow.startTime }} 至 {{ data.currentRow.endTime }}
        </el-descriptions-item>
        <el-descriptions-item label="报名时间">{{ data.currentRow.applyTime }}</el-descriptions-item>
        <el-descriptions-item label="活动地点" :span="2">{{ data.currentRow.address }}</el-descriptions-item>
        <el-descriptions-item label="最大人数">{{ data.currentRow.maxNum }} 人</el-descriptions-item>
        <el-descriptions-item label="当前人数">{{ data.currentRow.currentNum || 0 }} 人</el-descriptions-item>
        <el-descriptions-item label="审核状态" :span="2">
          <el-tag :type="getStatusType(data.currentRow.status)">{{ data.currentRow.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item
            v-if="data.currentRow.refuseReason"
            label="驳回原因"
            :span="2"
        >
          {{ data.currentRow.refuseReason }}
        </el-descriptions-item>
        <el-descriptions-item label="活动简介" :span="2">
          {{ data.currentRow.intro }}
        </el-descriptions-item>
        <el-descriptions-item label="活动内容" :span="2">
          <div v-html="data.currentRow.content" style="max-height: 400px; overflow-y: auto;"></div>
        </el-descriptions-item>
        <el-descriptions-item label="活动图片" :span="2">
          <el-image
              v-if="data.currentRow.img"
              :src="data.currentRow.img"
              :preview-src-list="[data.currentRow.img]"
              style="width: 200px; height: 150px"
              fit="cover"
          ></el-image>
        </el-descriptions-item>
      </el-descriptions>
    </div>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="data.detailVisible = false">关 闭</el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import {onMounted, reactive, ref} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";
import request from "@/utils/request.js";
import {Delete} from "@element-plus/icons-vue";

const data = reactive({
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  name: '',
  status: '',
  ids: [],
  formVisible: false,
  detailVisible: false,
  form: {},
  currentRow: {},
  rules: {
    refuseReason: [
      {required: true, message: '请输入驳回原因', trigger: 'blur'},
    ],
    status: [
      {required: true, message: '请选择审核结果', trigger: 'change'},
    ],
  },
})

const formRef = ref()

// 加载数据
const load = () => {
  request.get("/activity/selectPage", {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name,
      status: '审核中'
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data.list
      data.total = res.data.total
      data.pageNum = res.data.pageNum
      data.pageSize = res.data.pageSize
    }
  })
}

onMounted(() => {
  load()
})

// 重置查询
const clean = () => {
  data.name = ''
  data.status = ''
  load()
}

// 删除
const del = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗？', '删除确认', {type: 'warning'}).then(res => {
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

// 批量删除
const deleteBatch = () => {
  if (data.ids.length === 0) {
    ElMessage.warning("请至少选择一条数据")
    return
  }

  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗？', '删除确认', {type: 'warning'}).then(res => {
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

// 审核
const audit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.form.status = '' // 清空状态，让用户重新选择
  data.form.refuseReason = ''
  data.formVisible = true
}

// 查看详情
const viewDetail = (row) => {
  data.currentRow = JSON.parse(JSON.stringify(row))
  data.detailVisible = true
}

// 更新审核状态
const update = () => {
  if (!formRef.value) {
    ElMessage.error('表单引用未找到')
    return
  }

  formRef.value.validate().then(() => {
    // 如果是审核通过，不需要驳回原因
    if (data.form.status === '筹备中') {
      data.form.refuseReason = null
    }

    request.put("/activity/update", data.form).then(res => {
      if (res.code === '200') {
        ElMessage.success("审核成功")
        data.formVisible = false
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(error => {
    console.error(error)
  })
}

// 每页条数改变
const handleSizeChange = (pageSize) => {
  data.pageSize = pageSize
  load()
}

// 当前页码改变
const handleCurrentChange = (pageNum) => {
  data.pageNum = pageNum
  load()
}

// 选择改变
const handleSelectionChange = (val) => {
  data.ids = val.map(v => v.id)
}

// 获取状态标签类型
const getStatusType = (status) => {
  const typeMap = {
    '审核中': 'warning',
    '筹备中': 'success',
    '审核驳回': 'danger',
    '报名中': 'primary',
    '进行中': '',
    '已结束': 'info'
  }
  return typeMap[status] || 'info'
}
</script>

<style scoped>
.card {
  margin-bottom: 15px;
}
</style>
