<template>
  <div class="dashboard">
    <h2>系统概览</h2>
    
    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #409eff">
              <el-icon :size="40" color="#fff"><Connection /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-title">实例总数</div>
              <div class="stat-value">{{ statistics.totalInstances }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #67c23a">
              <el-icon :size="40" color="#fff"><CircleCheck /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-title">在线实例</div>
              <div class="stat-value">{{ statistics.onlineInstances }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #e6a23c">
              <el-icon :size="40" color="#fff"><User /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-title">用户总数</div>
              <div class="stat-value">{{ statistics.totalUsers }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #f56c6c">
              <el-icon :size="40" color="#fff"><Warning /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-title">告警数量</div>
              <div class="stat-value">{{ statistics.alertCount }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 实例列表和快速操作 -->
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>Redis实例列表</span>
              <el-button size="small" type="primary" @click="goToCluster">管理实例</el-button>
            </div>
          </template>
          
          <el-table :data="instances" stripe v-loading="loading.instances">
            <el-table-column prop="name" label="实例名称" />
            <el-table-column prop="connectionType" label="类型" width="120">
              <template #default="{ row }">
                <el-tag size="small">{{ formatType(row.connectionType) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="host" label="地址" width="200">
              <template #default="{ row }">
                {{ row.host }}:{{ row.port }}
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 0 ? 'success' : 'danger'" size="small">
                  {{ row.status === 0 ? '正常' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="150">
              <template #default="{ row }">
                <el-button size="small" @click="goToMonitor(row)">监控</el-button>
                <el-button size="small" type="primary" @click="goToData(row)">数据</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>快速操作</span>
          </template>
          
          <div class="quick-actions">
            <el-button type="primary" :icon="Plus" @click="goToCluster" style="width: 100%; margin-bottom: 15px">
              添加Redis实例
            </el-button>
            <el-button :icon="Monitor" @click="goToMonitor" style="width: 100%; margin-bottom: 15px">
              查看监控数据
            </el-button>
            <el-button :icon="Document" @click="goToData" style="width: 100%; margin-bottom: 15px">
              数据管理
            </el-button>
            <el-button :icon="Setting" @click="goToSettings" style="width: 100%">
              系统设置
            </el-button>
          </div>
        </el-card>
        
        <el-card style="margin-top: 20px">
          <template #header>
            <span>系统信息</span>
          </template>
          
          <el-descriptions :column="1" size="small">
            <el-descriptions-item label="系统版本">v1.0.0</el-descriptions-item>
            <el-descriptions-item label="后端框架">SpringBoot 2.7.18</el-descriptions-item>
            <el-descriptions-item label="前端框架">Vue 3.3</el-descriptions-item>
            <el-descriptions-item label="数据库">MySQL 8.0</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Connection, CircleCheck, User, Warning, Plus, Monitor, Document, Setting } from '@element-plus/icons-vue'
import { getInstanceList } from '@/api/instance'
import { getUserPage } from '@/api/system'

const router = useRouter()

const loading = reactive({
  instances: false,
  users: false
})

const statistics = reactive({
  totalInstances: 0,
  onlineInstances: 0,
  totalUsers: 0,
  alertCount: 0
})

const instances = ref([])

// 加载统计数据
const loadStatistics = async () => {
  try {
    // 加载实例统计
    loading.instances = true
    const instanceRes = await getInstanceList()
    instances.value = instanceRes.data.slice(0, 10) // 只显示前10个
    statistics.totalInstances = instanceRes.data.length
    statistics.onlineInstances = instanceRes.data.filter(item => item.status === 0).length
    loading.instances = false
    
    // 加载用户统计
    loading.users = true
    const userRes = await getUserPage({ current: 1, size: 1 })
    statistics.totalUsers = userRes.total || 0
    loading.users = false
    
    // 告警数量暂时为0（待实现）
    statistics.alertCount = 0
  } catch (error) {
    console.error('加载统计数据失败：', error)
  }
}

// 格式化连接类型
const formatType = (type) => {
  const types = {
    standalone: '单机',
    sentinel: '哨兵',
    cluster: '集群'
  }
  return types[type] || type
}

// 导航方法
const goToCluster = () => {
  router.push('/cluster')
}

const goToMonitor = (instance) => {
  router.push('/monitor')
}

const goToData = (instance) => {
  router.push('/data')
}

const goToSettings = () => {
  router.push('/settings')
}

onMounted(() => {
  loadStatistics()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
}

.dashboard h2 {
  margin-bottom: 20px;
  color: #303133;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.stat-icon {
  width: 70px;
  height: 70px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
}

.stat-info {
  flex: 1;
}

.stat-title {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.quick-actions {
  padding: 10px 0;
}

:deep(.el-card) {
  border-radius: 8px;
}

:deep(.el-card__header) {
  padding: 15px 20px;
  font-weight: 600;
}
</style>
