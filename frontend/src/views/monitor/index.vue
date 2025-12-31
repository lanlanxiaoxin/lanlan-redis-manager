<template>
  <div class="monitor">
    <el-row :gutter="20">
      <!-- 左侧：实例选择和实时信息 -->
      <el-col :span="6">
        <el-card>
          <template #header>
            <span>选择实例</span>
          </template>
          <el-select 
            v-model="selectedInstance" 
            placeholder="请选择实例" 
            style="width: 100%"
            @change="handleInstanceChange"
          >
            <el-option
              v-for="item in instances"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-card>
        
        <el-card style="margin-top: 20px" v-if="instanceInfo">
          <template #header>
            <span>实例信息</span>
          </template>
          <el-descriptions :column="1" size="small">
            <el-descriptions-item label="版本">{{ instanceInfo.redis_version }}</el-descriptions-item>
            <el-descriptions-item label="运行模式">{{ instanceInfo.redis_mode }}</el-descriptions-item>
            <el-descriptions-item label="运行时间">{{ formatUptime(instanceInfo.uptime_in_seconds) }}</el-descriptions-item>
            <el-descriptions-item label="连接数">{{ instanceInfo.connected_clients }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
      
      <!-- 右侧：监控信息 -->
      <el-col :span="18">
        <!-- 关键指标卡片 -->
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card>
              <el-statistic title="内存使用" :value="memoryUsage" suffix="MB">
                <template #prefix>
                  <el-icon><Cpu /></el-icon>
                </template>
              </el-statistic>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card>
              <el-statistic title="已用Key数" :value="totalKeys">
                <template #prefix>
                  <el-icon><Key /></el-icon>
                </template>
              </el-statistic>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card>
              <el-statistic title="命令执行数" :value="totalCommands">
                <template #prefix>
                  <el-icon><DocumentCopy /></el-icon>
                </template>
              </el-statistic>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card>
              <el-statistic title="命中率" :value="hitRate" suffix="%">
                <template #prefix>
                  <el-icon><TrendCharts /></el-icon>
                </template>
              </el-statistic>
            </el-card>
          </el-col>
        </el-row>
        
        <!-- 详细信息标签页 -->
        <el-card style="margin-top: 20px">
          <el-tabs v-model="activeTab">
            <!-- 内存信息 -->
            <el-tab-pane label="内存信息" name="memory">
              <el-descriptions :column="2" border v-if="instanceInfo">
                <el-descriptions-item label="已用内存">{{ formatBytes(instanceInfo.used_memory) }}</el-descriptions-item>
                <el-descriptions-item label="内存峰值">{{ formatBytes(instanceInfo.used_memory_peak) }}</el-descriptions-item>
                <el-descriptions-item label="系统内存">{{ formatBytes(instanceInfo.total_system_memory) }}</el-descriptions-item>
                <el-descriptions-item label="内存碎片率">{{ instanceInfo.mem_fragmentation_ratio }}</el-descriptions-item>
              </el-descriptions>
            </el-tab-pane>
            
            <!-- 统计信息 -->
            <el-tab-pane label="统计信息" name="stats">
              <el-descriptions :column="2" border v-if="instanceInfo">
                <el-descriptions-item label="总连接数">{{ instanceInfo.total_connections_received }}</el-descriptions-item>
                <el-descriptions-item label="总命令数">{{ instanceInfo.total_commands_processed }}</el-descriptions-item>
                <el-descriptions-item label="每秒操作数">{{ instanceInfo.instantaneous_ops_per_sec }}</el-descriptions-item>
                <el-descriptions-item label="网络输入">{{ formatBytes(instanceInfo.total_net_input_bytes) }}</el-descriptions-item>
                <el-descriptions-item label="网络输出">{{ formatBytes(instanceInfo.total_net_output_bytes) }}</el-descriptions-item>
                <el-descriptions-item label="拒绝连接数">{{ instanceInfo.rejected_connections }}</el-descriptions-item>
              </el-descriptions>
            </el-tab-pane>
            
            <!-- 持久化信息 -->
            <el-tab-pane label="持久化" name="persistence">
              <el-descriptions :column="2" border v-if="instanceInfo">
                <el-descriptions-item label="AOF启用">{{ instanceInfo.aof_enabled === '1' ? '是' : '否' }}</el-descriptions-item>
                <el-descriptions-item label="RDB最后保存">{{ formatTimestamp(instanceInfo.rdb_last_save_time) }}</el-descriptions-item>
                <el-descriptions-item label="RDB变更数">{{ instanceInfo.rdb_changes_since_last_save }}</el-descriptions-item>
                <el-descriptions-item label="AOF当前大小">{{ formatBytes(instanceInfo.aof_current_size) }}</el-descriptions-item>
              </el-descriptions>
            </el-tab-pane>
            
            <!-- 客户端信息 -->
            <el-tab-pane label="客户端" name="clients">
              <el-descriptions :column="2" border v-if="instanceInfo">
                <el-descriptions-item label="已连接客户端">{{ instanceInfo.connected_clients }}</el-descriptions-item>
                <el-descriptions-item label="阻塞的客户端">{{ instanceInfo.blocked_clients }}</el-descriptions-item>
                <el-descriptions-item label="最大输出缓冲区">{{ formatBytes(instanceInfo.client_recent_max_output_buffer) }}</el-descriptions-item>
                <el-descriptions-item label="最大输入缓冲区">{{ formatBytes(instanceInfo.client_recent_max_input_buffer) }}</el-descriptions-item>
              </el-descriptions>
            </el-tab-pane>
            
            <!-- CPU信息 -->
            <el-tab-pane label="CPU" name="cpu">
              <el-descriptions :column="2" border v-if="instanceInfo">
                <el-descriptions-item label="使用的CPU(系统)">{{ instanceInfo.used_cpu_sys }}</el-descriptions-item>
                <el-descriptions-item label="使用的CPU(用户)">{{ instanceInfo.used_cpu_user }}</el-descriptions-item>
                <el-descriptions-item label="子进程CPU(系统)">{{ instanceInfo.used_cpu_sys_children }}</el-descriptions-item>
                <el-descriptions-item label="子进程CPU(用户)">{{ instanceInfo.used_cpu_user_children }}</el-descriptions-item>
              </el-descriptions>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Cpu, Key, DocumentCopy, TrendCharts } from '@element-plus/icons-vue'
import { getInstanceList, getInstanceInfo } from '@/api/instance'

const instances = ref([])
const selectedInstance = ref(null)
const instanceInfo = ref(null)
const activeTab = ref('memory')
let refreshTimer = null

// 计算属性
const memoryUsage = computed(() => {
  if (!instanceInfo.value?.used_memory) return 0
  return (instanceInfo.value.used_memory / 1024 / 1024).toFixed(2)
})

const totalKeys = computed(() => {
  if (!instanceInfo.value) return 0
  // 统计所有db的key数量
  let total = 0
  Object.keys(instanceInfo.value).forEach(key => {
    if (key.startsWith('db')) {
      const match = instanceInfo.value[key].match(/keys=(\d+)/)
      if (match) {
        total += parseInt(match[1])
      }
    }
  })
  return total
})

const totalCommands = computed(() => {
  return instanceInfo.value?.total_commands_processed || 0
})

const hitRate = computed(() => {
  if (!instanceInfo.value) return 0
  const hits = parseInt(instanceInfo.value.keyspace_hits || 0)
  const misses = parseInt(instanceInfo.value.keyspace_misses || 0)
  const total = hits + misses
  if (total === 0) return 0
  return ((hits / total) * 100).toFixed(2)
})

// 加载实例列表
const loadInstances = async () => {
  try {
    const res = await getInstanceList()
    instances.value = res.data
    if (instances.value.length > 0) {
      selectedInstance.value = instances.value[0].id
      loadInstanceInfo()
    }
  } catch (error) {
    console.error('加载实例列表失败：', error)
  }
}

// 加载实例信息
const loadInstanceInfo = async () => {
  if (!selectedInstance.value) return
  
  try {
    const res = await getInstanceInfo(selectedInstance.value)
    instanceInfo.value = res.data
  } catch (error) {
    console.error('加载实例信息失败：', error)
    ElMessage.error('获取实例信息失败')
  }
}

// 实例切换
const handleInstanceChange = () => {
  loadInstanceInfo()
}

// 格式化字节
const formatBytes = (bytes) => {
  if (!bytes) return '0 B'
  const sizes = ['B', 'KB', 'MB', 'GB', 'TB']
  const i = Math.floor(Math.log(bytes) / Math.log(1024))
  return (bytes / Math.pow(1024, i)).toFixed(2) + ' ' + sizes[i]
}

// 格式化运行时间
const formatUptime = (seconds) => {
  if (!seconds) return '0秒'
  const days = Math.floor(seconds / 86400)
  const hours = Math.floor((seconds % 86400) / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  
  const parts = []
  if (days > 0) parts.push(`${days}天`)
  if (hours > 0) parts.push(`${hours}小时`)
  if (minutes > 0) parts.push(`${minutes}分钟`)
  
  return parts.join(' ') || '0秒'
}

// 格式化时间戳
const formatTimestamp = (timestamp) => {
  if (!timestamp) return '-'
  const date = new Date(parseInt(timestamp) * 1000)
  return date.toLocaleString('zh-CN')
}

// 定时刷新
const startRefresh = () => {
  refreshTimer = setInterval(() => {
    loadInstanceInfo()
  }, 5000) // 每5秒刷新
}

const stopRefresh = () => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
}

onMounted(() => {
  loadInstances()
  startRefresh()
})

onUnmounted(() => {
  stopRefresh()
})
</script>

<style scoped>
.monitor {
  height: 100%;
}

:deep(.el-statistic__content) {
  font-size: 24px;
}

:deep(.el-card) {
  height: 100%;
}
</style>
