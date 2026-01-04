<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts'
import axios from 'axios'

const chartRef = ref(null)
const roleStats = ref([])
const totals = ref({ totalUsers: 0, managers: 0, workers: 0, shifts: 0 })

const loadData = async () => {
  // 1) 角色饼图数据
  const pie = await axios.get('http://localhost:8080/stats/pie', { withCredentials: true })
  roleStats.value = pie.data || []

  const m = roleStats.value.find(x => x.name === 'MANAGER')?.value || 0
  const w = roleStats.value.find(x => x.name === 'WORKER')?.value || 0
  totals.value.totalUsers = m + w
  totals.value.managers = m
  totals.value.workers = w

  // 2) 班次数量（管理员端返回全店）
  const shifts = await axios.get('http://localhost:8080/shift/list', { withCredentials: true })
  totals.value.shifts = Array.isArray(shifts.data) ? shifts.data.length : 0
}

const renderChart = () => {
  const chart = echarts.init(chartRef.value)
  chart.setOption({
    title: { text: '职位分布', left: 'center' },
    tooltip: { trigger: 'item', appendToBody: true, confine: false, enterable: true },
    legend: { bottom: 0 },
    series: [
      {
        name: '职位人数',
        type: 'pie',
        radius: ['40%', '70%'],
        itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        emphasis: { label: { show: true, fontSize: 16, fontWeight: 'bold' } },
        data: roleStats.value
      }
    ]
  })
}

onMounted(async () => {
  await loadData()
  renderChart()
})
</script>

<template>
  <div class="stats-grid">
    <div class="left">
      <div ref="chartRef" class="chart"></div>
    </div>
    <div class="right">
      <el-card class="stat-card">
        <div class="kpi">
          <div class="label">总用户</div>
          <div class="value">{{ totals.totalUsers }}</div>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="kpi">
          <div class="label">店长</div>
          <div class="value">{{ totals.managers }}</div>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="kpi">
          <div class="label">员工</div>
          <div class="value">{{ totals.workers }}</div>
        </div>
      </el-card>
      <el-card class="stat-card">
        <div class="kpi">
          <div class="label">当前班次</div>
          <div class="value">{{ totals.shifts }}</div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<style scoped>
.stats-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 16px;
  align-items: start;
}
.chart {
  width: 100%;
  height: 480px;
}
.stat-card { margin-bottom: 12px; }
.kpi { display: flex; justify-content: space-between; align-items: baseline; }
.kpi .label { color: #666; font-size: 14px; }
.kpi .value { font-size: 28px; font-weight: 600; }
</style>
