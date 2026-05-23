<script setup>
import { onBeforeUnmount, onMounted, ref, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import * as echarts from 'echarts'
import { fetchDeviceList } from '../api/device'
import { fetchDeviceHistory } from '../api/deviceData'

const deviceOptions = ref([])
const selectedDeviceId = ref('')
const temperatureChartRef = ref(null)
const humidityChartRef = ref(null)

let temperatureChartInstance = null
let humidityChartInstance = null
let refreshTimer = null

async function loadDeviceOptions() {
  try {
    const response = await fetchDeviceList({ page: 1, size: 200 })
    const records = Array.isArray(response?.records) ? response.records : []
    deviceOptions.value = records.map((item) => ({
      value: item.deviceId,
      label: item.deviceId
    }))
  } catch (error) {
    ElMessage.error('获取设备列表失败')
  }
}

function formatTime(timestamp) {
  if (!timestamp) return ''
  const d = new Date(timestamp)
  const pad = (n) => String(n).padStart(2, '0')
  return `${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

function getErrorMessage(error, fallback) {
  return error.response?.data?.message || error.response?.data?.error || error.message || fallback
}

async function refreshChartData(deviceId, showEmptyMessage = true) {
  if (!deviceId) return
  try {
    const data = await fetchDeviceHistory(deviceId, { limit: 50 })
    if (!Array.isArray(data) || data.length === 0) {
      if (showEmptyMessage) {
        ElMessage.info('该设备暂无历史数据')
      }
      updateChart(temperatureChartInstance, [], [], '温度 (°C)', '#F56C6C')
      updateChart(humidityChartInstance, [], [], '湿度 (%RH)', '#409EFF')
      return
    }

    const times = data.map((item) => formatTime(item.timestamp))
    const temperatures = data.map((item) => item.temperature)
    const humidities = data.map((item) => item.humidity)

    updateChart(temperatureChartInstance, times, temperatures, '温度 (°C)', '#F56C6C')
    updateChart(humidityChartInstance, times, humidities, '湿度 (%RH)', '#409EFF')
  } catch (error) {
    if (showEmptyMessage) {
      ElMessage.error(getErrorMessage(error, '获取历史数据失败'))
    }
  }
}

async function handleDeviceChange(deviceId) {
  stopAutoRefresh()
  if (!deviceId) {
    updateChart(temperatureChartInstance, [], [], '温度 (°C)', '#F56C6C')
    updateChart(humidityChartInstance, [], [], '湿度 (%RH)', '#409EFF')
    return
  }
  await refreshChartData(deviceId, true)
  startAutoRefresh()
}

function startAutoRefresh() {
  stopAutoRefresh()
  if (!selectedDeviceId.value) return
  refreshTimer = setInterval(() => {
    refreshChartData(selectedDeviceId.value, false)
  }, 5000)
}

function stopAutoRefresh() {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
}

function createChartOption(xData, yData, yName, color) {
  return {
    grid: { top: 40, right: 24, bottom: 40, left: 50 },
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: xData,
      axisLabel: { rotate: 30, fontSize: 11 }
    },
    yAxis: {
      type: 'value',
      name: yName,
      nameTextStyle: { fontSize: 12 }
    },
    series: [
      {
        data: yData,
        type: 'line',
        smooth: true,
        lineStyle: { color, width: 2 },
        itemStyle: { color },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: color },
            { offset: 1, color: 'rgba(255,255,255,0)' }
          ])
        },
        symbol: 'circle',
        symbolSize: 4
      }
    ]
  }
}

function updateChart(instance, xData, yData, yName, color) {
  if (!instance) return
  instance.setOption(createChartOption(xData, yData, yName, color), { notMerge: xData.length === 0 })
}

function initCharts() {
  if (temperatureChartRef.value) {
    temperatureChartInstance = echarts.init(temperatureChartRef.value)
  }
  if (humidityChartRef.value) {
    humidityChartInstance = echarts.init(humidityChartRef.value)
  }
}

function resizeCharts() {
  temperatureChartInstance?.resize()
  humidityChartInstance?.resize()
}

function disposeCharts() {
  temperatureChartInstance?.dispose()
  humidityChartInstance?.dispose()
  temperatureChartInstance = null
  humidityChartInstance = null
}

onMounted(async () => {
  await loadDeviceOptions()
  await nextTick()
  initCharts()
  window.addEventListener('resize', resizeCharts)
})

onBeforeUnmount(() => {
  stopAutoRefresh()
  window.removeEventListener('resize', resizeCharts)
  disposeCharts()
})
</script>

<template>
  <el-card shadow="never">
    <template #header>
      <div class="page-card__header page-card__header--between">
        <span>监控大屏</span>
      </div>
    </template>

    <div class="dashboard-toolbar">
      <span class="dashboard-toolbar__label">选择设备：</span>
      <el-select
        v-model="selectedDeviceId"
        placeholder="请选择一个设备"
        clearable
        style="width: 280px"
        @change="handleDeviceChange"
      >
        <el-option
          v-for="item in deviceOptions"
          :key="item.value"
          :label="item.label"
          :value="item.value"
        />
      </el-select>
    </div>

    <div class="dashboard-charts">
      <div class="dashboard-charts__item">
        <div class="dashboard-charts__title">温度趋势</div>
        <div ref="temperatureChartRef" class="dashboard-charts__container"></div>
      </div>

      <div class="dashboard-charts__item">
        <div class="dashboard-charts__title">湿度趋势</div>
        <div ref="humidityChartRef" class="dashboard-charts__container"></div>
      </div>
    </div>
  </el-card>
</template>

<style scoped>
.page-card__header--between {
  justify-content: space-between;
  width: 100%;
}

.dashboard-toolbar {
  display: flex;
  align-items: center;
  margin-bottom: 24px;
}

.dashboard-toolbar__label {
  margin-right: 12px;
  font-weight: 500;
  color: #374151;
}

.dashboard-charts {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.dashboard-charts__item {
  background: #fff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  padding: 16px;
}

.dashboard-charts__title {
  font-size: 15px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 8px;
}

.dashboard-charts__container {
  width: 100%;
  height: 300px;
}
</style>
