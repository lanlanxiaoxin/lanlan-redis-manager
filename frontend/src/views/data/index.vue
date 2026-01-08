<template>
  <div class="data-manager">
    <el-card class="search-card">
      <el-form :inline="true">
        <el-form-item label="选择实例">
          <el-select v-model="selectedInstance" placeholder="选择实例" style="width: 250px" @change="handleInstanceChange">
            <el-option
              v-for="item in instances"
              :key="item.id"
              :label="item.name"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="Key模式">
          <el-input
            v-model="searchPattern"
            placeholder="输入Key模式（支持*通配符）"
            style="width: 300px"
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button @click="handleSearch" :icon="Search">搜索</el-button>
            </template>
          </el-input>
        </el-form-item>
        
        <el-form-item label="分隔符" v-if="viewMode === 'tree'">
          <el-input
            v-model="separator"
            placeholder="分隔符"
            style="width: 100px"
          />
        </el-form-item>
        
        <el-form-item label="视图模式">
          <el-radio-group v-model="viewMode" @change="handleViewModeChange">
            <el-radio-button label="list">列表</el-radio-button>
            <el-radio-button label="tree">树形</el-radio-button>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item v-if="viewMode === 'list'">
          <el-button type="danger" @click="handleBatchDelete" :disabled="selectedKeys.length === 0">
            批量删除({{ selectedKeys.length }})
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 列表视图 -->
    <el-card class="table-card" v-if="viewMode === 'list'">
      <el-table 
        :data="keys" 
        border 
        stripe 
        @selection-change="handleSelectionChange"
        v-loading="loading"
      >
        <el-table-column type="selection" width="55" />
        <el-table-column prop="key" label="Key" min-width="200" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getTypeColor(row.type)">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ttl" label="TTL(秒)" width="120">
          <template #default="{ row }">
            <span v-if="row.ttl === -1">永久</span>
            <span v-else-if="row.ttl === -2">不存在</span>
            <span v-else>{{ row.ttl }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="size" label="大小" width="120" />
        <el-table-column label="操作" width="300" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleView(row)" :icon="View">查看</el-button>
            <el-button size="small" type="primary" @click="handleEdit(row)" :icon="Edit">编辑</el-button>
            <el-button size="small" type="warning" @click="handleSetTTL(row)" :icon="Timer">TTL</el-button>
            <el-button size="small" type="danger" @click="handleDeleteKey(row)" :icon="Delete">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :page-sizes="[50, 100, 200, 500]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSearch"
        @current-change="handleSearch"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
    
    <!-- 树形视图 -->
    <el-card class="tree-card" v-else>
      <div class="tree-container" v-loading="loading">
        <el-tree
          :data="treeData"
          :props="treeProps"
          node-key="id"
          :expand-on-click-node="false"
          class="key-tree"
        >
          <template #default="{ node, data }">
            <div class="tree-node">
              <span class="node-label">
                <el-icon v-if="!data.isLeaf" style="margin-right: 5px"><Folder /></el-icon>
                <el-icon v-else style="margin-right: 5px"><Document /></el-icon>
                {{ data.label }}
                <el-tag v-if="!data.isLeaf" size="small" type="info" style="margin-left: 8px">
                  {{ countKeysInNode(data) }}个Key
                </el-tag>
              </span>
              <span class="node-type" v-if="data.isLeaf">
                <el-tag :type="getTypeColor(data.type)" size="small">{{ data.type }}</el-tag>
              </span>
              <span class="node-actions">
                <template v-if="data.isLeaf">
                  <el-button size="small" @click.stop="handleViewTree(data)" :icon="View" link>查看</el-button>
                  <el-button size="small" type="primary" @click.stop="handleEditTree(data)" :icon="Edit" link>编辑</el-button>
                  <el-button size="small" type="warning" @click.stop="handleSetTTLTree(data)" :icon="Timer" link>TTL</el-button>
                  <el-button size="small" type="danger" @click.stop="handleDeleteKeyTree(data)" :icon="Delete" link>删除</el-button>
                </template>
                <template v-else>
                  <el-button size="small" type="danger" @click.stop="handleDeleteTreeCascade(data)" :icon="Delete" link>级联删除</el-button>
                </template>
              </span>
            </div>
          </template>
        </el-tree>
      </div>
    </el-card>
    
    <!-- 查看数据对话框 -->
    <el-dialog v-model="viewDialog.visible" :title="`查看 ${viewDialog.key}`" width="800px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="类型">
          <el-tag :type="getTypeColor(viewDialog.type)">{{ viewDialog.type }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="TTL">
          <span v-if="viewDialog.ttl === -1">永久</span>
          <span v-else-if="viewDialog.ttl === -2">不存在</span>
          <span v-else>{{ viewDialog.ttl }} 秒</span>
        </el-descriptions-item>
      </el-descriptions>
      
      <el-divider />
      
      <!-- String类型 -->
      <div v-if="viewDialog.type === 'string'">
        <el-input 
          v-model="viewDialog.value" 
          type="textarea" 
          :rows="10" 
          readonly
          :placeholder="viewDialog.value ? '' : '(空值)'"
        />
      </div>
      
      <!-- Hash类型 -->
      <div v-else-if="viewDialog.type === 'hash'">
        <el-table :data="formatHashData(viewDialog.value)" border max-height="400">
          <el-table-column prop="field" label="字段" width="200" />
          <el-table-column prop="value" label="值" show-overflow-tooltip />
        </el-table>
      </div>
      
      <!-- List类型 -->
      <div v-else-if="viewDialog.type === 'list'">
        <el-table :data="formatListData(viewDialog.value)" border max-height="400">
          <el-table-column prop="index" label="索引" width="100" />
          <el-table-column prop="value" label="值" show-overflow-tooltip />
        </el-table>
      </div>
      
      <!-- Set类型 -->
      <div v-else-if="viewDialog.type === 'set'">
        <el-table :data="formatSetData(viewDialog.value)" border max-height="400">
          <el-table-column prop="value" label="成员" show-overflow-tooltip />
        </el-table>
      </div>
      
      <!-- ZSet类型 -->
      <div v-else-if="viewDialog.type === 'zset'">
        <el-table :data="formatZSetData(viewDialog.value)" border max-height="400">
          <el-table-column prop="member" label="成员" show-overflow-tooltip />
          <el-table-column prop="score" label="分数" width="150" />
        </el-table>
      </div>
      
      <template #footer>
        <el-button @click="viewDialog.visible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <!-- 编辑数据对话框 -->
    <el-dialog v-model="editDialog.visible" :title="`编辑 ${editDialog.key}`" width="800px">
      <el-form label-width="100px">
        <el-form-item label="TTL(秒)">
          <el-input-number v-model="editDialog.ttl" :min="-1" />
          <span style="margin-left: 10px; color: #999">-1表示永久</span>
        </el-form-item>
        
        <!-- String类型编辑 -->
        <el-form-item label="值" v-if="editDialog.type === 'string'">
          <el-input v-model="editDialog.value" type="textarea" :rows="10" />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="editDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveEdit">保存</el-button>
      </template>
    </el-dialog>
    
    <!-- 设置TTL对话框 -->
    <el-dialog v-model="ttlDialog.visible" title="设置TTL" width="400px">
      <el-form label-width="100px">
        <el-form-item label="Key">
          <el-input v-model="ttlDialog.key" readonly />
        </el-form-item>
        <el-form-item label="TTL(秒)">
          <el-input-number v-model="ttlDialog.ttl" :min="-1" style="width: 200px" />
          <div style="margin-top: 5px; color: #999; font-size: 12px">
            -1表示永久，0表示立即过期
          </div>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="ttlDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveTTL">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, View, Edit, Delete, Timer, Folder, Document } from '@element-plus/icons-vue'
import { getInstanceList } from '@/api/instance'
import { scanKeys, getKeyTree, getKeyInfo, getKeyValue, deleteKeys, setExpire, setString } from '@/api/data'

const instances = ref([])
const selectedInstance = ref(null)
const searchPattern = ref('*')
const separator = ref(':')
const viewMode = ref('list')
const keys = ref([])
const selectedKeys = ref([])
const loading = ref(false)

// 树形视图数据
const treeData = ref([])
const treeProps = {
  children: 'children',
  label: 'label'
}

const pagination = ref({
  current: 1,
  size: 50,
  total: 0
})

const viewDialog = ref({
  visible: false,
  key: '',
  type: '',
  ttl: 0,
  value: null
})

const editDialog = ref({
  visible: false,
  key: '',
  type: '',
  ttl: 0,
  value: ''
})

const ttlDialog = ref({
  visible: false,
  key: '',
  ttl: -1
})

// 加载实例列表
const loadInstances = async () => {
  try {
    const res = await getInstanceList()
    instances.value = res.data
    if (instances.value.length > 0) {
      selectedInstance.value = instances.value[0].id
      handleSearch()
    }
  } catch (error) {
    console.error('加载实例列表失败：', error)
  }
}

// 实例切换
const handleInstanceChange = () => {
  pagination.value.current = 1
  handleSearch()
}

// 视图模式切换
const handleViewModeChange = () => {
  handleSearch()
}

// 搜索Key
const handleSearch = async () => {
  if (!selectedInstance.value) {
    ElMessage.warning('请先选择实例')
    return
  }
  
  if (viewMode.value === 'tree') {
    await loadTreeData()
  } else {
    await loadListData()
  }
}

// 加载列表数据
const loadListData = async () => {
  loading.value = true
  try {
    const res = await scanKeys({
      instanceId: selectedInstance.value,
      pattern: searchPattern.value,
      cursor: '0',
      count: pagination.value.size
    })
    
    // 获取每个Key的详细信息
    const keyList = res.data.keys || []
    pagination.value.total = keyList.length
    
    // 分页处理
    const start = (pagination.value.current - 1) * pagination.value.size
    const end = start + pagination.value.size
    const pageKeys = keyList.slice(start, end)
    
    // 批量获取Key信息
    const keyInfoPromises = pageKeys.map(key => 
      getKeyInfo({ instanceId: selectedInstance.value, key })
        .catch(() => ({ data: { key, type: 'unknown', ttl: -2, size: 0 } }))
    )
    
    const keyInfoResults = await Promise.all(keyInfoPromises)
    keys.value = keyInfoResults.map(res => res.data)
  } catch (error) {
    console.error('搜索Key失败：', error)
    keys.value = []
  } finally {
    loading.value = false
  }
}

// 加载树形数据
const loadTreeData = async () => {
  loading.value = true
  try {
    const res = await getKeyTree({
      instanceId: selectedInstance.value,
      pattern: searchPattern.value,
      separator: separator.value
    })
    
    treeData.value = res.data || []
  } catch (error) {
    console.error('获取树形数据失败：', error)
    treeData.value = []
  } finally {
    loading.value = false
  }
}

// 选择变化
const handleSelectionChange = (selection) => {
  selectedKeys.value = selection
}

// 查看数据
const handleView = async (row) => {
  if (!selectedInstance.value) return
  
  try {
    loading.value = true
    const res = await getKeyValue({
      instanceId: selectedInstance.value,
      key: row.key
    })
    
    viewDialog.value = {
      visible: true,
      key: row.key,
      type: res.data.type,
      ttl: res.data.ttl,
      value: res.data.value
    }
  } catch (error) {
    console.error('获取Key值失败：', error)
  } finally {
    loading.value = false
  }
}

// 编辑数据
const handleEdit = async (row) => {
  if (row.type !== 'string') {
    ElMessage.warning('当前仅支持编辑String类型数据')
    return
  }
  
  try {
    loading.value = true
    const res = await getKeyValue({
      instanceId: selectedInstance.value,
      key: row.key
    })
    
    editDialog.value = {
      visible: true,
      key: row.key,
      type: res.data.type,
      ttl: res.data.ttl,
      value: res.data.value
    }
  } catch (error) {
    console.error('获取Key值失败：', error)
  } finally {
    loading.value = false
  }
}

// 保存编辑
const handleSaveEdit = async () => {
  try {
    await setString({
      instanceId: selectedInstance.value,
      key: editDialog.value.key,
      value: editDialog.value.value,
      ttl: editDialog.value.ttl > 0 ? editDialog.value.ttl : null
    })
    
    ElMessage.success('保存成功')
    editDialog.value.visible = false
    handleSearch()
  } catch (error) {
    console.error('保存失败：', error)
  }
}

// 设置TTL
const handleSetTTL = (row) => {
  ttlDialog.value = {
    visible: true,
    key: row.key,
    ttl: row.ttl > 0 ? row.ttl : -1
  }
}

// 保存TTL
const handleSaveTTL = async () => {
  try {
    if (ttlDialog.value.ttl === -1) {
      // 移除TTL
      ElMessage.warning('移除TTL功能暂未实现')
    } else {
      await setExpire({
        instanceId: selectedInstance.value,
        key: ttlDialog.value.key,
        seconds: ttlDialog.value.ttl
      })
      ElMessage.success('设置成功')
    }
    
    ttlDialog.value.visible = false
    handleSearch()
  } catch (error) {
    console.error('设置TTL失败：', error)
  }
}

// 删除单个Key
const handleDeleteKey = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该Key吗？', '提示', {
      type: 'warning'
    })
    
    await deleteKeys(selectedInstance.value, [row.key])
    ElMessage.success('删除成功')
    handleSearch()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除Key失败：', error)
    }
  }
}

// 批量删除
const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedKeys.value.length} 个Key吗？`, '提示', {
      type: 'warning'
    })
    
    const keyList = selectedKeys.value.map(item => item.key)
    await deleteKeys(selectedInstance.value, keyList)
    ElMessage.success('删除成功')
    handleSearch()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败：', error)
    }
  }
}

// 格式化Hash数据
const formatHashData = (value) => {
  if (!value) return []
  return Object.entries(value).map(([field, val]) => ({ field, value: val }))
}

// 格式化List数据
const formatListData = (value) => {
  if (!Array.isArray(value)) return []
  return value.map((val, index) => ({ index, value: val }))
}

// 格式化Set数据
const formatSetData = (value) => {
  if (!Array.isArray(value)) return []
  return value.map(val => ({ value: val }))
}

// 格式化ZSet数据
const formatZSetData = (value) => {
  if (!Array.isArray(value)) return []
  return value.map(item => ({
    member: item.value || item.member,
    score: item.score
  }))
}

// 获取类型颜色
const getTypeColor = (type) => {
  const colors = {
    string: 'success',
    hash: 'warning',
    list: 'info',
    set: 'primary',
    zset: 'danger',
    stream: ''
  }
  return colors[type] || ''
}

// ========== 树形视图操作 ==========

// 查看数据（树形）
const handleViewTree = async (data) => {
  if (!selectedInstance.value) return
  
  try {
    loading.value = true
    const res = await getKeyValue({
      instanceId: selectedInstance.value,
      key: data.fullKey
    })
    
    viewDialog.value = {
      visible: true,
      key: data.fullKey,
      type: res.data.type,
      ttl: res.data.ttl,
      value: res.data.value
    }
  } catch (error) {
    console.error('获取Key值失败：', error)
  } finally {
    loading.value = false
  }
}

// 编辑数据（树形）
const handleEditTree = async (data) => {
  if (data.type !== 'string') {
    ElMessage.warning('当前仅支持编辑String类型数据')
    return
  }
  
  try {
    loading.value = true
    const res = await getKeyValue({
      instanceId: selectedInstance.value,
      key: data.fullKey
    })
    
    editDialog.value = {
      visible: true,
      key: data.fullKey,
      type: res.data.type,
      ttl: res.data.ttl,
      value: res.data.value
    }
  } catch (error) {
    console.error('获取Key值失败：', error)
  } finally {
    loading.value = false
  }
}

// 设置TTL（树形）
const handleSetTTLTree = (data) => {
  ttlDialog.value = {
    visible: true,
    key: data.fullKey,
    ttl: data.ttl > 0 ? data.ttl : -1
  }
}

// 删除Key（树形）
const handleDeleteKeyTree = async (data) => {
  try {
    await ElMessageBox.confirm('确定要删除该Key吗？', '提示', {
      type: 'warning'
    })
    
    await deleteKeys(selectedInstance.value, [data.fullKey])
    ElMessage.success('删除成功')
    handleSearch()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除Key失败：', error)
    }
  }
}

// 递归收集节点及其所有子节点中的Key
const collectKeysFromNode = (node) => {
  const keys = []
  
  // 如果是叶子节点，添加该Key
  if (node.isLeaf && node.fullKey) {
    keys.push(node.fullKey)
  }
  
  // 递归处理子节点
  if (node.children && node.children.length > 0) {
    for (const child of node.children) {
      keys.push(...collectKeysFromNode(child))
    }
  }
  
  return keys
}

// 统计节点下的Key数量
const countKeysInNode = (node) => {
  return collectKeysFromNode(node).length
}

// 级联删除（树形）
const handleDeleteTreeCascade = async (data) => {
  if (!selectedInstance.value) return
  
  // 收集所有要删除的Key
  const keysToDelete = collectKeysFromNode(data)
  
  if (keysToDelete.length === 0) {
    ElMessage.warning('该文件夹下没有Key')
    return
  }
  
  try {
    // 构建确认消息
    let confirmMessage = ''
    if (data.isLeaf) {
      confirmMessage = `确定要删除Key "${data.label}" 吗？`
    } else {
      // 显示前几个Key作为预览
      const previewKeys = keysToDelete.slice(0, 5).map(key => `  • ${key}`).join('\n')
      const moreKeys = keysToDelete.length > 5 ? `\n  ... 还有 ${keysToDelete.length - 5} 个Key` : ''
      confirmMessage = `确定要级联删除文件夹 "${data.fullKey || data.label}" 下的所有 ${keysToDelete.length} 个Key吗？\n\n将要删除的Key：\n${previewKeys}${moreKeys}\n\n⚠️ 警告：此操作不可恢复！`
    }
    
    await ElMessageBox.confirm(confirmMessage, '级联删除确认', {
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      dangerouslyUseHTMLString: false
    })
    
    loading.value = true
    
    // 批量删除所有Key（分批处理，避免一次性删除过多）
    const batchSize = 100
    let deletedCount = 0
    
    for (let i = 0; i < keysToDelete.length; i += batchSize) {
      const batch = keysToDelete.slice(i, i + batchSize)
      await deleteKeys(selectedInstance.value, batch)
      deletedCount += batch.length
    }
    
    ElMessage.success(`成功删除 ${deletedCount} 个Key`)
    handleSearch()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('级联删除失败：', error)
      ElMessage.error('删除失败：' + (error.response?.data?.message || error.message))
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadInstances()
})
</script>

<style scoped>
.data-manager {
  height: 100%;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.search-card {
  flex-shrink: 0;
}

.table-card, .tree-card {
  flex: 1;
  overflow: auto;
}

.tree-container {
  height: 100%;
  overflow: auto;
  padding: 10px;
}

.key-tree {
  background-color: transparent;
}

.tree-node {
  display: flex;
  align-items: center;
  width: 100%;
  padding-right: 20px;
}

.node-label {
  flex: 1;
  display: flex;
  align-items: center;
  font-size: 14px;
}

.node-type {
  margin-left: 10px;
  margin-right: 10px;
}

.node-actions {
  display: none;
  gap: 5px;
}

.tree-node:hover .node-actions {
  display: flex;
}

:deep(.el-card__body) {
  height: 100%;
  display: flex;
  flex-direction: column;
}

:deep(.el-table) {
  flex: 1;
}

:deep(.el-tree-node__content) {
  height: 36px;
}
</style>

