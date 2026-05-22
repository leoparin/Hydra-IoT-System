<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { deleteDevice, fetchDeviceList, controlDevice } from '../api/device'

const loading = ref(false)
const deviceList = ref([])

function getErrorMessage(error, fallbackMessage) {
  return (
    error.response?.data?.message ||
    error.response?.data?.error ||
    error.message ||
    fallbackMessage
  )
}

function formatDeviceRow(item) {
  return {
    id: item.id,
    deviceId: item.deviceId,
    deviceName: item.deviceName || `设备 ${item.deviceId}`,
    status: item.status || 'offline',
    temperature: item.latestTemperature ?? '--',
    humidity: item.latestHumidity ?? '--',
    timestamp: item.latestUpdatedAt || ''
  }
}

async function loadDeviceList() {
  loading.value = true

  try {
    const response = await fetchDeviceList({
      page: 1,
      size: 20
    })

    const records = Array.isArray(response?.records) ? response.records : []
    deviceList.value = records.map(formatDeviceRow)
  } catch (error) {
    ElMessage.error(getErrorMessage(error, '加载设备列表失败'))
  } finally {
    loading.value = false
  }
}

function handleDelete(device) {
  ElMessageBox.confirm(
    `确认删除设备「${device.deviceName}」吗？`,
    '删除确认',
    {
      type: 'warning'
    }
  )
    .then(async () => {
      try {
        if (device.id) {
          await deleteDevice(device.id)
        }

        deviceList.value = deviceList.value.filter((item) => item.id !== device.id)
        ElMessage.success('设备删除成功')
      } catch (error) {
        ElMessage.error(getErrorMessage(error, '删除设备失败'))
      }
    })
    .catch(() => {})
}

async function handleControl(device, action) {
  try {
    await controlDevice({
      deviceId: device.deviceId,
      action: action
    })
    ElMessage.success(`设备 ${device.deviceId} ${action === 'on' ? '开启' : '关闭'}指令已下发`)
  } catch (error) {
    ElMessage.error(getErrorMessage(error, '控制指令下发失败'))
  }
}

onMounted(() => {
  loadDeviceList()
})
</script>

<template>
  <el-card shadow="never">
    <template #header>
      <div class="page-card__header page-card__header--between">
        <span>设备管理</span>
        <el-button @click="loadDeviceList">刷新数据</el-button>
      </div>
    </template>

    <el-table
      v-loading="loading"
      :data="deviceList"
      border
      stripe
      style="width: 100%"
    >
      <el-table-column prop="deviceId" label="设备ID" min-width="140" />
      <el-table-column prop="deviceName" label="设备名称" min-width="200" />

      <el-table-column label="当前状态" min-width="120">
        <template #default="{ row }">
          <el-tag :type="row.status === 'online' ? 'success' : 'danger'">
            {{ row.status === 'online' ? '在线' : '离线' }}
          </el-tag>
        </template>
      </el-table-column>

      <el-table-column label="最新温度" min-width="120">
        <template #default="{ row }">
          {{ row.temperature }} °C
        </template>
      </el-table-column>

      <el-table-column label="最新湿度" min-width="120">
        <template #default="{ row }">
          {{ row.humidity }} %RH
        </template>
      </el-table-column>

      <el-table-column prop="timestamp" label="最近上报时间" min-width="180" />

      <el-table-column label="操作" min-width="200" fixed="right">
        <template #default="{ row }">
          <div class="device-actions">
            <el-button type="success" link @click="handleControl(row, 'on')">
              开启
            </el-button>
            <el-button type="warning" link @click="handleControl(row, 'off')">
              关闭
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)">
              删除
            </el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>
  </el-card>
</template>

<style scoped>
.page-card__header--between {
  justify-content: space-between;
  width: 100%;
}

.device-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}
</style>
