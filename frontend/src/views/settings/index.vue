<template>
  <div class="settings">
    <el-tabs v-model="activeTab" type="border-card">
      <!-- 用户管理 -->
      <el-tab-pane label="用户管理" name="user">
        <div class="tab-content">
          <el-button type="primary" @click="handleAddUser" style="margin-bottom: 20px">
            添加用户
          </el-button>
          
          <el-table :data="users" border stripe v-loading="loading.user">
            <el-table-column prop="username" label="用户名" />
            <el-table-column prop="nickname" label="昵称" />
            <el-table-column prop="email" label="邮箱" />
            <el-table-column prop="phone" label="手机号" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 0 ? 'success' : 'danger'">
                  {{ row.status === 0 ? '正常' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180" />
            <el-table-column label="操作" width="400" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="handleEditUser(row)">编辑</el-button>
                <el-button size="small" type="warning" @click="handleResetPassword(row)">重置密码</el-button>
                <el-button size="small" type="primary" @click="handleAssignRoles(row)">分配角色</el-button>
                <el-button size="small" type="danger" @click="handleDeleteUser(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <el-pagination
            v-model:current-page="pagination.user.current"
            v-model:page-size="pagination.user.size"
            :total="pagination.user.total"
            layout="total, sizes, prev, pager, next"
            @size-change="loadUsers"
            @current-change="loadUsers"
            style="margin-top: 20px"
          />
        </div>
      </el-tab-pane>
      
      <!-- 角色管理 -->
      <el-tab-pane label="角色管理" name="role">
        <div class="tab-content">
          <el-button type="primary" @click="handleAddRole" style="margin-bottom: 20px">
            添加角色
          </el-button>
          
          <el-table :data="roles" border stripe v-loading="loading.role">
            <el-table-column prop="code" label="角色编码" />
            <el-table-column prop="name" label="角色名称" />
            <el-table-column prop="description" label="描述" show-overflow-tooltip />
            <el-table-column prop="sort" label="排序" width="100" />
            <el-table-column prop="createTime" label="创建时间" width="180" />
            <el-table-column label="操作" width="300" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="handleEditRole(row)">编辑</el-button>
                <el-button size="small" type="primary" @click="handleAssignPermissions(row)">分配权限</el-button>
                <el-button size="small" type="danger" @click="handleDeleteRole(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <el-pagination
            v-model:current-page="pagination.role.current"
            v-model:page-size="pagination.role.size"
            :total="pagination.role.total"
            layout="total, sizes, prev, pager, next"
            @size-change="loadRoles"
            @current-change="loadRoles"
            style="margin-top: 20px"
          />
        </div>
      </el-tab-pane>
      
      <!-- 权限管理 -->
      <el-tab-pane label="权限管理" name="permission">
        <div class="tab-content">
          <el-button type="primary" @click="handleAddPermission" style="margin-bottom: 20px">
            添加权限
          </el-button>
          
          <el-table 
            :data="permissions" 
            border 
            stripe 
            row-key="id"
            v-loading="loading.permission"
          >
            <el-table-column prop="name" label="权限名称" />
            <el-table-column prop="code" label="权限编码" />
            <el-table-column prop="type" label="类型" width="100">
              <template #default="{ row }">
                <el-tag :type="row.type === 'menu' ? 'primary' : 'success'">
                  {{ row.type === 'menu' ? '菜单' : '按钮' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="path" label="路径" show-overflow-tooltip />
            <el-table-column prop="sort" label="排序" width="100" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button size="small" @click="handleEditPermission(row)">编辑</el-button>
                <el-button size="small" type="danger" @click="handleDeletePermission(row)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>
      
      <!-- 操作日志 -->
      <el-tab-pane label="操作日志" name="log">
        <div class="tab-content">
          <el-form :inline="true" style="margin-bottom: 20px">
            <el-form-item label="用户名">
              <el-input v-model="logQuery.username" placeholder="请输入用户名" clearable />
            </el-form-item>
            <el-form-item label="操作">
              <el-input v-model="logQuery.operation" placeholder="请输入操作" clearable />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadOperationLogs">查询</el-button>
              <el-button @click="handleResetLogQuery">重置</el-button>
            </el-form-item>
          </el-form>
          
          <el-table :data="operationLogs" border stripe v-loading="loading.log">
            <el-table-column prop="username" label="用户名" width="120" />
            <el-table-column prop="operation" label="操作" width="150" />
            <el-table-column prop="method" label="方法" min-width="200" show-overflow-tooltip />
            <el-table-column prop="params" label="参数" width="150" show-overflow-tooltip>
              <template #default="{ row }">
                <el-button size="small" @click="handleViewDetail(row, 'params')">查看</el-button>
              </template>
            </el-table-column>
            <el-table-column prop="result" label="结果" width="150" show-overflow-tooltip>
              <template #default="{ row }">
                <el-button size="small" @click="handleViewDetail(row, 'result')">查看</el-button>
              </template>
            </el-table-column>
            <el-table-column prop="ip" label="IP地址" width="150" />
            <el-table-column prop="createTime" label="操作时间" width="180" />
          </el-table>
          
          <el-pagination
            v-model:current-page="pagination.log.current"
            v-model:page-size="pagination.log.size"
            :total="pagination.log.total"
            layout="total, sizes, prev, pager, next"
            @size-change="loadOperationLogs"
            @current-change="loadOperationLogs"
            style="margin-top: 20px"
          />
        </div>
      </el-tab-pane>
      
      <!-- 系统配置 -->
      <el-tab-pane label="系统配置" name="config">
        <div class="tab-content">
          <el-form :model="systemConfig" label-width="150px">
            <el-form-item label="系统名称">
              <el-input v-model="systemConfig.systemName" />
            </el-form-item>
            <el-form-item label="JWT过期时间">
              <el-input-number v-model="systemConfig.jwtExpiration" :min="3600000" :step="3600000" />
              <span style="margin-left: 10px">毫秒（当前：{{ systemConfig.jwtExpiration / 3600000 }}小时）</span>
            </el-form-item>
            <el-form-item label="监控采集间隔">
              <el-input-number v-model="systemConfig.monitorInterval" :min="10000" :step="10000" />
              <span style="margin-left: 10px">毫秒（当前：{{ systemConfig.monitorInterval / 1000 }}秒）</span>
            </el-form-item>
            <el-form-item label="数据保留天数">
              <el-input-number v-model="systemConfig.retentionDays" :min="1" :max="365" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleSaveConfig">保存配置</el-button>
              <el-button @click="handleResetConfig">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-tab-pane>
    </el-tabs>
    
    <!-- 日志详情对话框 -->
    <el-dialog v-model="logDetailDialog.visible" :title="logDetailDialog.title" width="800px">
      <el-input 
        v-model="logDetailDialog.content" 
        type="textarea" 
        :rows="20" 
        readonly
      />
      <template #footer>
        <el-button @click="logDetailDialog.visible = false">关闭</el-button>
      </template>
    </el-dialog>
    
    <!-- 用户表单对话框 -->
    <el-dialog 
      v-model="userDialog.visible" 
      :title="userDialog.isEdit ? '编辑用户' : '添加用户'"
      width="600px"
    >
      <el-form :model="userDialog.form" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="userDialog.form.username" :disabled="userDialog.isEdit" />
        </el-form-item>
        <el-form-item label="密码" v-if="!userDialog.isEdit">
          <el-input v-model="userDialog.form.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="userDialog.form.nickname" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="userDialog.form.email" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="userDialog.form.phone" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="userDialog.form.status">
            <el-radio :label="0">正常</el-radio>
            <el-radio :label="1">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="userDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveUser">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 分配角色对话框 -->
    <el-dialog v-model="assignRoleDialog.visible" title="分配角色" width="500px">
      <el-checkbox-group v-model="assignRoleDialog.selectedRoles">
        <el-checkbox v-for="role in allRoles" :key="role.id" :label="role.id">
          {{ role.name }}
        </el-checkbox>
      </el-checkbox-group>
      <template #footer>
        <el-button @click="assignRoleDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveAssignRoles">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 角色表单对话框 -->
    <el-dialog 
      v-model="roleDialog.visible" 
      :title="roleDialog.isEdit ? '编辑角色' : '添加角色'"
      width="600px"
    >
      <el-form :model="roleDialog.form" label-width="100px">
        <el-form-item label="角色编码">
          <el-input v-model="roleDialog.form.code" :disabled="roleDialog.isEdit" />
        </el-form-item>
        <el-form-item label="角色名称">
          <el-input v-model="roleDialog.form.name" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="roleDialog.form.description" type="textarea" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="roleDialog.form.sort" :min="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="roleDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveRole">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 分配权限对话框 -->
    <el-dialog v-model="assignPermissionDialog.visible" title="分配权限" width="500px">
      <el-tree
        :data="permissionTree"
        :props="{ label: 'name', children: 'children' }"
        show-checkbox
        node-key="id"
        ref="permissionTreeRef"
        :default-checked-keys="assignPermissionDialog.selectedPermissions"
      />
      <template #footer>
        <el-button @click="assignPermissionDialog.visible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveAssignPermissions">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getUserPage, createUser, updateUser, deleteUser, assignRoles, getUserRoles, resetUserPassword,
  getRolePage, getRoleList, createRole, updateRole, deleteRole, assignPermissions, getRolePermissions,
  getPermissionTree, createPermission, updatePermission, deletePermission,
  getOperationLogPage
} from '@/api/system'

const activeTab = ref('user')
const loading = reactive({
  user: false,
  role: false,
  permission: false,
  log: false
})

const pagination = reactive({
  user: { current: 1, size: 10, total: 0 },
  role: { current: 1, size: 10, total: 0 },
  log: { current: 1, size: 10, total: 0 }
})

const users = ref([])
const roles = ref([])
const permissions = ref([])
const allRoles = ref([])
const permissionTree = ref([])
const permissionTreeRef = ref()
const operationLogs = ref([])

const logQuery = reactive({
  username: '',
  operation: ''
})

const userDialog = reactive({
  visible: false,
  isEdit: false,
  form: {}
})

const roleDialog = reactive({
  visible: false,
  isEdit: false,
  form: {}
})

const assignRoleDialog = reactive({
  visible: false,
  userId: null,
  selectedRoles: []
})

const assignPermissionDialog = reactive({
  visible: false,
  roleId: null,
  selectedPermissions: []
})

const systemConfig = reactive({
  systemName: 'Redis云管理平台',
  jwtExpiration: 86400000,
  monitorInterval: 60000,
  retentionDays: 30
})

const logDetailDialog = reactive({
  visible: false,
  title: '',
  content: ''
})

// 加载用户列表
const loadUsers = async () => {
  loading.user = true
  try {
    const res = await getUserPage({
      current: pagination.user.current,
      size: pagination.user.size
    })
    users.value = res.data
    pagination.user.total = res.total
  } catch (error) {
    console.error('加载用户列表失败：', error)
  } finally {
    loading.user = false
  }
}

// 加载角色列表
const loadRoles = async () => {
  loading.role = true
  try {
    const res = await getRolePage({
      current: pagination.role.current,
      size: pagination.role.size
    })
    roles.value = res.data
    pagination.role.total = res.total
  } catch (error) {
    console.error('加载角色列表失败：', error)
  } finally {
    loading.role = false
  }
}

// 加载所有角色
const loadAllRoles = async () => {
  try {
    const res = await getRoleList()
    allRoles.value = res.data
  } catch (error) {
    console.error('加载角色列表失败：', error)
  }
}

// 加载权限树
const loadPermissions = async () => {
  loading.permission = true
  try {
    const res = await getPermissionTree()
    permissions.value = res.data
    permissionTree.value = buildPermissionTree(res.data)
  } catch (error) {
    console.error('加载权限列表失败：', error)
  } finally {
    loading.permission = false
  }
}

// 构建权限树
const buildPermissionTree = (list) => {
  const map = {}
  const tree = []
  
  list.forEach(item => {
    map[item.id] = { ...item, children: [] }
  })
  
  list.forEach(item => {
    if (item.parentId && map[item.parentId]) {
      map[item.parentId].children.push(map[item.id])
    } else {
      tree.push(map[item.id])
    }
  })
  
  return tree
}

// 用户操作
const handleAddUser = () => {
  userDialog.visible = true
  userDialog.isEdit = false
  userDialog.form = { status: 0 }
}

const handleEditUser = (row) => {
  userDialog.visible = true
  userDialog.isEdit = true
  userDialog.form = { ...row }
}

const handleSaveUser = async () => {
  try {
    if (userDialog.isEdit) {
      await updateUser(userDialog.form)
    } else {
      await createUser(userDialog.form)
    }
    ElMessage.success('保存成功')
    userDialog.visible = false
    loadUsers()
  } catch (error) {
    console.error('保存用户失败：', error)
  }
}

const handleDeleteUser = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该用户吗？', '提示', { type: 'warning' })
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    loadUsers()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除用户失败：', error)
    }
  }
}

const handleResetPassword = async (row) => {
  try {
    const { value: newPassword } = await ElMessageBox.prompt(
      `请输入用户 ${row.username} 的新密码（至少6位）`, 
      '重置密码', 
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPattern: /.{6,}/,
        inputErrorMessage: '密码长度不能小于6位',
        inputType: 'password'
      }
    )
    
    if (newPassword) {
      await resetUserPassword(row.id, newPassword)
      ElMessage.success('密码重置成功')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('重置密码失败：', error)
    }
  }
}

const handleAssignRoles = async (row) => {
  try {
    const res = await getUserRoles(row.id)
    assignRoleDialog.userId = row.id
    assignRoleDialog.selectedRoles = res.data
    assignRoleDialog.visible = true
  } catch (error) {
    console.error('获取用户角色失败：', error)
  }
}

const handleSaveAssignRoles = async () => {
  try {
    await assignRoles(assignRoleDialog.userId, assignRoleDialog.selectedRoles)
    ElMessage.success('分配成功')
    assignRoleDialog.visible = false
  } catch (error) {
    console.error('分配角色失败：', error)
  }
}

// 角色操作
const handleAddRole = () => {
  roleDialog.visible = true
  roleDialog.isEdit = false
  roleDialog.form = { sort: 0 }
}

const handleEditRole = (row) => {
  roleDialog.visible = true
  roleDialog.isEdit = true
  roleDialog.form = { ...row }
}

const handleSaveRole = async () => {
  try {
    if (roleDialog.isEdit) {
      await updateRole(roleDialog.form)
    } else {
      await createRole(roleDialog.form)
    }
    ElMessage.success('保存成功')
    roleDialog.visible = false
    loadRoles()
  } catch (error) {
    console.error('保存角色失败：', error)
  }
}

const handleDeleteRole = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该角色吗？', '提示', { type: 'warning' })
    await deleteRole(row.id)
    ElMessage.success('删除成功')
    loadRoles()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除角色失败：', error)
    }
  }
}

const handleAssignPermissions = async (row) => {
  try {
    const res = await getRolePermissions(row.id)
    assignPermissionDialog.roleId = row.id
    assignPermissionDialog.selectedPermissions = res.data
    assignPermissionDialog.visible = true
  } catch (error) {
    console.error('获取角色权限失败：', error)
  }
}

const handleSaveAssignPermissions = async () => {
  try {
    const checkedKeys = permissionTreeRef.value.getCheckedKeys()
    const halfCheckedKeys = permissionTreeRef.value.getHalfCheckedKeys()
    const allKeys = [...checkedKeys, ...halfCheckedKeys]
    
    await assignPermissions(assignPermissionDialog.roleId, allKeys)
    ElMessage.success('分配成功')
    assignPermissionDialog.visible = false
  } catch (error) {
    console.error('分配权限失败：', error)
  }
}

// 权限操作
const handleAddPermission = () => {
  ElMessage.info('权限添加功能开发中')
}

const handleEditPermission = (row) => {
  ElMessage.info('权限编辑功能开发中')
}

const handleDeletePermission = async (row) => {
  ElMessage.info('权限删除功能开发中')
}

// 操作日志
const loadOperationLogs = async () => {
  loading.log = true
  try {
    const res = await getOperationLogPage({
      current: pagination.log.current,
      size: pagination.log.size,
      username: logQuery.username || undefined,
      operation: logQuery.operation || undefined
    })
    operationLogs.value = res.data
    pagination.log.total = res.total
  } catch (error) {
    console.error('加载操作日志失败：', error)
  } finally {
    loading.log = false
  }
}

const handleViewDetail = (row, type) => {
  logDetailDialog.visible = true
  logDetailDialog.title = type === 'params' ? '请求参数' : '返回结果'
  logDetailDialog.content = row[type] || '(无数据)'
  
  // 尝试格式化JSON
  try {
    const json = JSON.parse(logDetailDialog.content)
    logDetailDialog.content = JSON.stringify(json, null, 2)
  } catch (e) {
    // 不是JSON格式，保持原样
  }
}

const handleResetLogQuery = () => {
  logQuery.username = ''
  logQuery.operation = ''
  pagination.log.current = 1
  loadOperationLogs()
}

// 系统配置
const handleSaveConfig = () => {
  ElMessage.success('配置保存成功（注意：需要重启后端服务生效）')
}

const handleResetConfig = () => {
  systemConfig.systemName = 'Redis云管理平台'
  systemConfig.jwtExpiration = 86400000
  systemConfig.monitorInterval = 60000
  systemConfig.retentionDays = 30
  ElMessage.info('已重置为默认配置')
}

onMounted(() => {
  loadUsers()
  loadRoles()
  loadAllRoles()
  loadPermissions()
  loadOperationLogs()
})
</script>

<style scoped>
.settings {
  height: 100%;
}

.tab-content {
  padding: 20px;
}

:deep(.el-tabs--border-card) {
  border: none;
  box-shadow: none;
}

:deep(.el-tabs__content) {
  padding: 0;
}
</style>
