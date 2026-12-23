<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import * as statsApi from '../../api/modules/stats'

const loading = ref(false)
const chartRef = ref<HTMLDivElement | null>(null)

async function load() {
  loading.value = true
  try {
    const rows = await statsApi.booksByType()
    const chart = echarts.init(chartRef.value!)
    chart.setOption({
      tooltip: {},
      grid: { left: 40, right: 20, top: 20, bottom: 40 },
      xAxis: { type: 'category', data: rows.map((r) => r.name), axisLabel: { rotate: 20 } },
      yAxis: { type: 'value' },
      series: [{ type: 'bar', data: rows.map((r) => r.counts) }],
    })
    window.addEventListener('resize', () => chart.resize(), { passive: true })
  } catch (e: any) {
    ElMessage.error(e?.message || '加载失败')
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<template>
  <el-card>
    <template #header>
      <div style="display: flex; justify-content: space-between; align-items: center">
        <div style="font-weight: 700">统计分析</div>
        <el-button :loading="loading" @click="load">刷新</el-button>
      </div>
    </template>
    <div ref="chartRef" style="height: 420px; width: 100%" />
  </el-card>
</template>

