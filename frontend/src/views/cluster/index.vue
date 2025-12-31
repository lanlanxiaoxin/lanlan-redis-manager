<template>
  <div class="cluster">
    <h2>集群管理</h2>
    <el-button type="primary" @click="showAddDialog = true" style="margin-bottom: 20px">
      添加实例
    </el-button>
    
    <el-table :data="instances" border stripe>
      <el-table-column prop="name" label="实例名称" />
      <el-table-column prop="connectionType" label="连接类型" />
      <el-table-column prop="host" label="主机" />
      <el-table-column prop="port" label="端口" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button size="small" @click="handleTest(row)">测试</el-button>
          <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 添加实例对话框 -->
    <el-dialog v-model="showAddDialog" title="添加实例" width="600px">
      <el-form :model="instanceForm" label-width="120px">
        <el-form-item label="实例名称">
          <el-input v-model="instanceForm.name" />
        </el-form-item>
        <el-form-item label="连接类型">
          <el-select v-model="instanceForm.connectionType">
            <el-option label="单机" value="standalone" />
            <el-option label="哨兵" value="sentinel" />
            <el-option label="集群" value="cluster" />
          </el-select>
        </el-form-item>
        <el-form-item label="主机">
          <el-input v-model="instanceForm.host" />
        </el-form-item>
        <el-form-item label="端口">
          <el-input-number v-model="instanceForm.port" :min="1" :max="65535" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="instanceForm.password" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAdd">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getInstanceList, createInstance, deleteInstance, testConnection } from '@/api/instance'

const instances = ref([])
const showAddDialog = ref(false)
const instanceForm = ref({
  name: '',
  connectionType: 'standalone',
  host: '',
  port: 6379,
  password: ''
})

const loadInstances = async () => {
  try {
    const res = await getInstanceList()
    instances.value = res.data
  } catch (error) {
    console.error('加载实例列表失败：', error)
  }
}

const handleAdd = async () => {
  try {
    await createInstance(instanceForm.value)
    ElMessage.success('添加成功')
    showAddDialog.value = false
    loadInstances()
  } catch (error) {
    console.error('添加实例失败：', error)
  }
}

const handleTest = async (row) => {
  try {
    const res = await testConnection(row)
    if (res.data) {
      ElMessage.success('连接成功')
    } else {
      ElMessage.error('连接失败')
    }
  } catch (error) {
    console.error('测试连接失败：', error)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该实例吗？', '提示', {
      type: 'warning'
    })
    await deleteInstance(row.id)
    ElMessage.success('删除成功')
    loadInstances()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除实例失败：', error)
    }
  }
}

onMounted(() => {
  loadInstances()
})
</script>

<style scoped>
.cluster h2 {
  margin-bottom: 20px;
}
</style>

