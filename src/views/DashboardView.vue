<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { bookingApi, statsApi } from '@/api'
import { useUserStore } from '@/stores/user'
import { bookingStatusCodes, statusColor, statusTag } from '@/utils/status'

const userStore = useUserStore()

const loading = ref(false)
const stats = ref({
  deviceTotal: 0,
  bookingTotal: 0,
  pendingTotal: 0,
  todayBooking: 0,
  statusStats: [],
  deviceRank: [],
})
const recent = ref([])

const pieRef = ref()
const barRef = ref()
let pieChart = null
let barChart = null

const cards = [
  { key: 'deviceTotal', label: '设备总数', icon: 'Monitor', color: '#185fa5', bg: '#e6f1fb' },
  { key: 'bookingTotal', label: '预约总数', icon: 'Tickets', color: '#0f6e56', bg: '#e1f5ee' },
  { key: 'pendingTotal', label: '待审批', icon: 'AlarmClock', color: '#854f0b', bg: '#faeeda' },
  { key: 'todayBooking', label: '今日新增', icon: 'TrendCharts', color: '#993556', bg: '#fbeaf0' },
]

/**
 * 按状态码取色并补齐缺失状态。
 * 后端只返回有数据的那些状态，如果直接 map 会导致颜色随下标漂移，
 * 所以这里固定遍历 0-4，缺的补 0。
 */
function buildPieData() {
  const byName = new Map((stats.value.statusStats || []).map((item) => [item.name, item.value]))
  return bookingStatusCodes.map((code) => {
    const tag = statusTag(code)
    return {
      name: tag.text,
      value: byName.get(tag.text) || 0,
      itemStyle: { color: statusColor(code) },
    }
  })
}

function renderPie() {
  if (!pieRef.value) {
    return
  }
  if (!pieChart) {
    pieChart = echarts.init(pieRef.value)
  }
  pieChart.setOption({
    tooltip: { trigger: 'item', formatter: '{b}：{c} 单（{d}%）' },
    legend: {
      bottom: 0,
      icon: 'circle',
      itemWidth: 8,
      itemHeight: 8,
      textStyle: { fontSize: 12, color: '#5f6b7a' },
    },
    series: [
      {
        type: 'pie',
        radius: ['46%', '68%'],
        center: ['50%', '43%'],
        itemStyle: { borderColor: '#fff', borderWidth: 2 },
        label: { show: false },
        emphasis: { scaleSize: 6 },
        data: buildPieData(),
      },
    ],
  })
}

function renderBar() {
  if (!barRef.value) {
    return
  }
  if (!barChart) {
    barChart = echarts.init(barRef.value)
  }
  const rank = [...(stats.value.deviceRank || [])].reverse()
  barChart.setOption({
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 4, right: 24, top: 12, bottom: 4, containLabel: true },
    xAxis: {
      type: 'value',
      minInterval: 1,
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#9aa5b4', fontSize: 11 },
      splitLine: { lineStyle: { color: '#eef1f6' } },
    },
    yAxis: {
      type: 'category',
      data: rank.map((item) => item.name),
      axisLine: { show: false },
      axisTick: { show: false },
      axisLabel: { color: '#5f6b7a', fontSize: 12 },
    },
    series: [
      {
        type: 'bar',
        barWidth: 14,
        itemStyle: { color: '#378ADD', borderRadius: [0, 7, 7, 0] },
        data: rank.map((item) => item.value),
      },
    ],
  })
}

function handleResize() {
  pieChart?.resize()
  barChart?.resize()
}

async function load() {
  loading.value = true
  try {
    const [statsRes, bookingRes] = await Promise.all([
      statsApi.overview(),
      bookingApi.page({ pageNum: 1, pageSize: 5 }),
    ])
    stats.value = statsRes.data
    recent.value = bookingRes.data.records || []
    await nextTick()
    renderPie()
    renderBar()
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  load()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  pieChart?.dispose()
  barChart?.dispose()
  pieChart = null
  barChart = null
})
</script>

<template>
  <div v-loading="loading">
    <div class="page-header">
      <h2>你好，{{ userStore.displayName }}</h2>
    </div>

    <el-row :gutter="16">
      <el-col v-for="card in cards" :key="card.key" :xs="12" :sm="12" :md="6">
        <div class="stat-card">
          <div class="stat-icon" :style="{ background: card.bg, color: card.color }">
            <el-icon :size="18"><component :is="card.icon" /></el-icon>
          </div>
          <div class="stat-body">
            <div class="stat-value">{{ stats[card.key] }}</div>
            <div class="stat-label">{{ card.label }}</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :xs="24" :md="12">
        <div class="panel chart-panel">
          <div class="panel-title">预约状态分布</div>
          <div ref="pieRef" class="chart"></div>
        </div>
      </el-col>
      <el-col :xs="24" :md="12">
        <div class="panel chart-panel">
          <div class="panel-title">设备预约热度 Top 5</div>
          <div ref="barRef" class="chart"></div>
        </div>
      </el-col>
    </el-row>

    <div class="panel">
      <div class="panel-head">
        <div class="panel-title">最近预约</div>
        <router-link to="/bookings" class="more-link">查看全部</router-link>
      </div>
      <el-table :data="recent" size="default" empty-text="暂无预约记录">
        <el-table-column prop="deviceName" label="设备" min-width="130" />
        <el-table-column prop="userName" label="申请人" width="100" />
        <el-table-column label="预约时段" width="230">
          <template #default="{ row }">
            <div>{{ row.startTime }}</div>
            <div class="muted">至 {{ row.endTime }}</div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status).type" effect="light" size="small">
              {{ statusTag(row.status).text }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<style scoped>
.stat-card {
  display: flex;
  gap: 14px;
  align-items: center;
  padding: 18px 20px;
  margin-bottom: 16px;
  background: #fff;
  border: 1px solid var(--lab-border);
  border-radius: 10px;
}

.stat-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 10px;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  line-height: 1.2;
  color: #042c53;
}

.stat-label {
  margin-top: 2px;
  font-size: 12.5px;
  color: #7a8698;
}

.chart-row {
  margin-bottom: 0;
}

.chart-panel {
  margin-bottom: 16px;
}

.panel-title {
  margin-bottom: 10px;
  font-size: 14px;
  font-weight: 500;
  color: #042c53;
}

.panel-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.more-link {
  font-size: 13px;
}

.chart {
  width: 100%;
  height: 260px;
}

/* 窄屏下四个统计卡挤成两列，收紧内边距避免「设备总数」折行 */
@media (max-width: 768px) {
  .stat-card {
    gap: 8px;
    padding: 12px;
  }

  .stat-icon {
    width: 32px;
    height: 32px;
  }

  .stat-value {
    font-size: 20px;
  }

  .stat-label {
    font-size: 11px;
    white-space: nowrap;
  }
}
</style>
