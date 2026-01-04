<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const marketList = ref([])
const myShifts = ref([])
const applyShiftId = ref(null)
const applyReason = ref('')

// 1. 加载市场里的单子
const loadMarket = async () => {
  try {
    const res = await axios.get('http://localhost:8080/market/list', { withCredentials: true })
    marketList.value = res.data
  } catch (error) {
    ElMessage.error('无法加载交易市场')
  }
}

const loadMyShifts = async () => {
  try {
    const res = await axios.get('http://localhost:8080/shift/my', { withCredentials: true })
    myShifts.value = res.data
  } catch {}
}

const submitApply = async () => {
  if (!applyShiftId.value) return ElMessage.warning('请选择要转让的班次')
  try {
    await axios.post('http://localhost:8080/market/apply', { shiftId: applyShiftId.value, reason: applyReason.value }, { withCredentials: true })
    ElMessage.success('已发起转让申请')
    applyShiftId.value = null
    applyReason.value = ''
    loadMarket()
    loadMyShifts()
    window.dispatchEvent(new Event('shift-updated'))
  } catch (e) {
    ElMessage.error(e?.response?.data?.message || '申请失败')
  }
}

// 2. 抢单逻辑
const handleAccept = async (row) => {
  try {
    await axios.post(`http://localhost:8080/market/accept?requestId=${row.id}`, null, { withCredentials: true })
    ElMessage.success('🎉 抢单成功！排班已转移到你名下。')
    loadMarket()
    loadMyShifts()
    window.dispatchEvent(new Event('shift-updated'))
  } catch (error) {
    ElMessage.error(error.response?.data?.message || '抢单失败')
  }
}

onMounted(() => {
  loadMarket()
  loadMyShifts()
})
</script>

<template>
  <el-card class="box-card" style="margin-top: 20px;">
    <template #header>
      <div class="card-header">
        <span>🏪 换班交易大厅 (Market)</span>
        <el-button type="primary" link @click="loadMarket">刷新</el-button>
      </div>
    </template>

    <el-card shadow="never" style="margin-bottom: 16px;">
      <div style="display:flex; gap:12px; align-items:center;">
        <el-select v-model="applyShiftId" placeholder="选择要转让的班次" style="width: 280px;">
          <el-option
            v-for="s in myShifts"
            :key="s.id"
            :label="`${s.workDate} ${s.startTime} - ${s.endTime}`"
            :value="s.id"
          />
        </el-select>
        <el-input v-model="applyReason" placeholder="转让理由" style="width: 280px;" />
        <el-button type="warning" @click="submitApply">发起转让</el-button>
      </div>
    </el-card>

    <el-empty v-if="marketList.length === 0" description="暂无转让申请" :image-size="60" />

    <el-table v-else :data="marketList" style="width: 100%">
      <el-table-column label="原班主" width="100">
        <template #default="scope">
          <el-tag type="info">{{ scope.row.ownerName }}</el-tag>
        </template>
      </el-table-column>

      <el-table-column label="排班时间" width="220">
        <template #default="scope">
          <div>📅 {{ scope.row.work_date }}</div>
          <div style="color: #666; font-size: 12px;">
            ⏰ {{ scope.row.start_time }} - {{ scope.row.end_time }}
          </div>
        </template>
      </el-table-column>

      <el-table-column prop="reason" label="转让理由" />

      <el-table-column label="操作" width="100">
        <template #default="scope">
          <el-button type="danger" size="small" @click="handleAccept(scope.row)">
            ⚡ 抢单
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<style scoped>
.card-header { display: flex; justify-content: space-between; align-items: center; }
</style>
