<script setup>
import { ref, onMounted } from 'vue'
import * as echarts from 'echarts' // 引入画图工具
import axios from 'axios'

const chartRef = ref(null) // 对应 HTML 里的画图区域

onMounted(async () => {
  // 1. 初始化图表
  const myChart = echarts.init(chartRef.value)

  try {
    // 2. 去后端拿数据 (刚才写的 StatsController)
    const res = await axios.get('http://localhost:8080/stats/pie')
    const chartData = res.data // 拿到 [{name: 'MANAGER', value: 1}, ...]

    // 3. 配置图表样式
    const option = {
      title: {
        text: '👥 职位分布',
        left: 'center'
      },
      tooltip: { trigger: 'item' }, // 鼠标悬停显示详情
      legend: { bottom: '0%', left: 'center' },
      series: [
        {
          name: '职位人数',
          type: 'pie', // 指定是饼图
          radius: ['40%', '70%'], // 内圆和外圆的大小，形成甜甜圈
          avoidLabelOverlap: false,
          itemStyle: {
            borderRadius: 10,
            borderColor: '#fff',
            borderWidth: 2
          },
          label: { show: false }, // 平时不显示文字
          emphasis: {
            label: { show: true, fontSize: 16, fontWeight: 'bold' } // 鼠标放上去才显示
          },
          data: chartData // 【核心】填入后端数据
        }
      ]
    }

    // 4. 让图表画出来
    myChart.setOption(option)

  } catch (error) {
    console.error("图表数据获取失败", error)
  }
})
</script>

<template>
  <div ref="chartRef" style="width: 100%; height: 480px;"></div>
</template>
