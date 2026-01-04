<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import axios from 'axios'
import FullCalendar from '@fullcalendar/vue3'
import dayGridPlugin from '@fullcalendar/daygrid'
import interactionPlugin from '@fullcalendar/interaction'
import { ElMessage } from 'element-plus'

const props = defineProps({
  isManager: { type: Boolean, default: false },
  currentUser: { type: Object, default: null }
})

// --- 日历配置 ---
const calendarOptions = ref({
  plugins: [ dayGridPlugin, interactionPlugin ],
  initialView: 'dayGridMonth',
  locale: 'zh-cn',
  events: [],
  headerToolbar: { left: 'prev,next today', center: 'title', right: 'dayGridMonth' }
})

// --- 状态变量 ---
const dialogVisible = ref(false)
const step = ref(1) // 1=输入条件, 2=微调确认
const previewList = ref([]) // 推荐名单
const allWorkers = ref([])  // 【新增】所有员工列表（为了让你能换人）

const autoForm = ref({
  targetDate: '',
  startTime: '09:00',
  endTime: '18:00',
  needCount: 3
})

// 1. 加载排班日历
const loadShifts = async () => {
  try {
    const res = await axios.get('http://localhost:8080/shift/list', { withCredentials: true })
    calendarOptions.value.events = res.data.map(s => ({
      title: `${s.realName} (${s.startTime}-${s.endTime})`,
      start: s.workDate,
      color: (props.currentUser && s.userId === props.currentUser.id) ? '#F56C6C' : '#409EFF'
    }))
  } catch (error) { console.error(error) }
}

// 2. 【新增】加载所有员工 (为了填充下拉框)
const loadAllWorkers = async () => {
  try {
    const res = await axios.get('http://localhost:8080/user/list', { withCredentials: true })
    // 过滤掉经理，只留员工
    allWorkers.value = res.data.filter(u => u.role === 'WORKER')
  } catch (error) { console.error(error) }
}

// 3. 第一步：获取算法推荐
const handlePreview = async () => {
  if (!autoForm.value.targetDate) return ElMessage.warning('请选择日期')
  if (!autoForm.value.startTime || !autoForm.value.endTime || autoForm.value.startTime >= autoForm.value.endTime) {
    return ElMessage.error('开始时间必须早于结束时间')
  }

  try {
    const payload = {
      targetDate: autoForm.value.targetDate,
      startTime: autoForm.value.startTime + ":00",
      endTime: autoForm.value.endTime + ":00",
      needCount: autoForm.value.needCount
    }
    const res = await axios.post('http://localhost:8080/schedule/preview', payload, { withCredentials: true })

    // 给每一行加上起止时间，方便你在表格里修改
    // 后端预览只返回了人，时间我们默认用表单里填的，但允许你改
    previewList.value = res.data.map(item => ({
      ...item,
      startTime: autoForm.value.startTime, // 默认跟大部队一样
      endTime: autoForm.value.endTime      // 默认跟大部队一样
    }))

    if (previewList.value.length === 0) {
      ElMessage.warning('没找到合适的人')
    } else {
      step.value = 2 // 进下一页
    }
  } catch (error) {
    ElMessage.error('计算失败')
  }
}

// 4. 第二步：提交最终名单 (支持你修改过的数据)
const handleConfirm = async () => {
  try {
    for (const row of previewList.value) {
      if (!row.userId) {
        return ElMessage.error('请为每一行选择员工')
      }
      if (!row.startTime || !row.endTime || row.startTime >= row.endTime) {
        return ElMessage.error('开始时间必须早于结束时间')
      }
    }
    // 构造新的数据结构：items 列表
    const items = previewList.value.map(row => ({
      userId: row.userId,          // 你在下拉框里选的人
      startTime: row.startTime + ":00", // 你修改过的时间
      endTime: row.endTime + ":00"      // 你修改过的时间
    }))

    const payload = {
      targetDate: autoForm.value.targetDate,
      items: items // 发送详细清单
    }

    await axios.post('http://localhost:8080/schedule/confirm', payload, { withCredentials: true })
    ElMessage.success('✅ 排班已根据您的调整发布！')

    dialogVisible.value = false
    loadShifts() // 刷新日历
  } catch (error) {
    ElMessage.error('保存失败')
  }
}

const openDialog = () => {
  step.value = 1
  previewList.value = []
  dialogVisible.value = true
  if (props.isManager) {
    loadAllWorkers()
  }
}

onMounted(() => {
  loadShifts()
})

const refreshHandler = () => {
  loadShifts()
}

onMounted(() => {
  window.addEventListener('shift-updated', refreshHandler)
})

onUnmounted(() => {
  window.removeEventListener('shift-updated', refreshHandler)
})
</script>

<template>
  <div>
    <div style="margin-bottom: 15px; display: flex; justify-content: space-between;">
      <h3 style="margin: 0;">📅 排班日历</h3>
      <el-button type="success" @click="openDialog" :disabled="!props.isManager">🤖 智能自动排班</el-button>
    </div>

    <FullCalendar :options="calendarOptions" />

    <el-dialog v-model="dialogVisible" title="🤖 智能排班助手" width="850px">

      <div v-if="step === 1">
        <el-form :model="autoForm" label-width="100px">
          <el-form-item label="排班日期">
            <el-date-picker v-model="autoForm.targetDate" type="date" value-format="YYYY-MM-DD" style="width: 100%"/>
          </el-form-item>
          <el-form-item label="默认时间">
            <el-col :span="11">
              <el-time-select v-model="autoForm.startTime" start="06:00" step="01:00" end="22:00" placeholder="上班"/>
            </el-col>
            <el-col :span="2" style="text-align: center;">-</el-col>
            <el-col :span="11">
              <el-time-select v-model="autoForm.endTime" start="06:00" step="01:00" end="22:00" placeholder="下班"/>
            </el-col>
          </el-form-item>
          <el-form-item label="建议人数">
            <el-input-number v-model="autoForm.needCount" :min="1" :max="20" />
          </el-form-item>
        </el-form>
      </div>

      <div v-else>
        <el-alert title="请审核系统方案，您可以修改任意人员和时间：" type="success" :closable="false" style="margin-bottom: 10px;" />

        <el-table :data="previewList" border style="width: 100%">

          <el-table-column label="员工 (可更换)" width="160">
            <template #default="scope">
              <el-select v-model="scope.row.userId" placeholder="请选择" size="small">
                <el-option
                    v-for="user in allWorkers"
                    :key="user.id"
                    :label="user.realName"
                    :value="user.id"
                >
                  <span style="float: left">{{ user.realName }}</span>
                  <span style="float: right; color: #8492a6; font-size: 12px">
                    {{ user.preference === 'MORNING' ? '☀️' : (user.preference === 'NIGHT' ? '🌙' : '😐') }}
                  </span>
                </el-option>
              </el-select>
            </template>
          </el-table-column>

          <el-table-column label="推荐分" width="80" prop="score">
            <template #default="scope">
              <span style="color: #999">{{ scope.row.score }}</span>
            </template>
          </el-table-column>

          <el-table-column label="上班时间" width="140">
            <template #default="scope">
              <el-time-select v-model="scope.row.startTime" start="06:00" step="00:30" end="23:00" size="small" style="width: 120px"/>
            </template>
          </el-table-column>

          <el-table-column label="下班时间" width="140">
            <template #default="scope">
              <el-time-select v-model="scope.row.endTime" start="06:00" step="00:30" end="23:00" size="small" style="width: 120px"/>
            </template>
          </el-table-column>

          <el-table-column label="操作" width="80">
            <template #default="scope">
              <el-button size="small" type="danger" icon="Delete" circle @click="previewList.splice(scope.$index, 1)" />
            </template>
          </el-table-column>
        </el-table>

        <div style="margin-top: 10px;">
          <el-button size="small" @click="previewList.push({ userId: null, startTime: autoForm.startTime, endTime: autoForm.endTime, score: '-' })">
            + 手动增加一人
          </el-button>
        </div>
      </div>

      <template #footer>
        <div v-if="step === 1">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handlePreview">生成方案 ➡️</el-button>
        </div>
        <div v-else>
          <el-button @click="step = 1">⬅️ 重置条件</el-button>
          <el-button type="success" @click="handleConfirm">✅ 确认发布 (Commit)</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>
