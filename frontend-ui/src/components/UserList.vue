<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus' // 引入消息提示

const tableData = ref([])

// 加载员工数据
const loadUsers = async () => {
  try {
    const res = await axios.get('http://localhost:8080/user/list')
    tableData.value = res.data
    ElMessage.success('数据已刷新')
  } catch (error) {
    ElMessage.error('无法连接后端')
  }
}

// 【新增】下载 Excel 的方法
const downloadExcel = () => {
  // 直接让浏览器访问这个下载链接，浏览器会自动开始下载文件
  window.location.href = 'http://localhost:8080/excel/export'
  ElMessage.success('正在下载排班表...')
}

onMounted(() => {
  loadUsers()
})
</script>

<template>
  <el-card class="box-card">
    <template #header>
      <div class="card-header">
        <span>👥 员工花名册</span>
        <div>
          <el-button type="primary" size="small" @click="loadUsers">刷新</el-button>

          <el-button type="success" size="small" @click="downloadExcel">
            📤 导出 Excel
          </el-button>
        </div>
      </div>
    </template>

    <el-table :data="tableData" stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="realName" label="姓名" width="120">
        <template #default="scope">
          <el-tag>{{ scope.row.realName || scope.row.username }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="role" label="职位" width="120" />
      <el-table-column prop="hourlyRate" label="时薪 (元)" />
    </el-table>
  </el-card>
</template>

<style scoped>
.box-card { margin-bottom: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>