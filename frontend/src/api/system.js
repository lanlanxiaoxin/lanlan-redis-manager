import request from '@/utils/request'

// ========== 用户管理 ==========

/**
 * 分页查询用户
 */
export function getUserPage(params) {
  return request({
    url: '/system/user/page',
    method: 'get',
    params
  })
}

/**
 * 获取用户详情
 */
export function getUserById(id) {
  return request({
    url: `/system/user/${id}`,
    method: 'get'
  })
}

/**
 * 创建用户
 */
export function createUser(data) {
  return request({
    url: '/system/user',
    method: 'post',
    data
  })
}

/**
 * 更新用户
 */
export function updateUser(data) {
  return request({
    url: '/system/user',
    method: 'put',
    data
  })
}

/**
 * 删除用户
 */
export function deleteUser(id) {
  return request({
    url: `/system/user/${id}`,
    method: 'delete'
  })
}

/**
 * 分配角色
 */
export function assignRoles(userId, roleIds) {
  return request({
    url: `/system/user/${userId}/roles`,
    method: 'post',
    data: roleIds
  })
}

/**
 * 获取用户的角色
 */
export function getUserRoles(userId) {
  return request({
    url: `/system/user/${userId}/roles`,
    method: 'get'
  })
}

/**
 * 重置用户密码（管理员）
 */
export function resetUserPassword(userId, newPassword) {
  return request({
    url: `/system/user/${userId}/reset-password`,
    method: 'put',
    params: {
      newPassword
    }
  })
}

// ========== 角色管理 ==========

/**
 * 分页查询角色
 */
export function getRolePage(params) {
  return request({
    url: '/system/role/page',
    method: 'get',
    params
  })
}

/**
 * 获取所有角色
 */
export function getRoleList() {
  return request({
    url: '/system/role/list',
    method: 'get'
  })
}

/**
 * 获取角色详情
 */
export function getRoleById(id) {
  return request({
    url: `/system/role/${id}`,
    method: 'get'
  })
}

/**
 * 创建角色
 */
export function createRole(data) {
  return request({
    url: '/system/role',
    method: 'post',
    data
  })
}

/**
 * 更新角色
 */
export function updateRole(data) {
  return request({
    url: '/system/role',
    method: 'put',
    data
  })
}

/**
 * 删除角色
 */
export function deleteRole(id) {
  return request({
    url: `/system/role/${id}`,
    method: 'delete'
  })
}

/**
 * 分配权限
 */
export function assignPermissions(roleId, permissionIds) {
  return request({
    url: `/system/role/${roleId}/permissions`,
    method: 'post',
    data: permissionIds
  })
}

/**
 * 获取角色的权限
 */
export function getRolePermissions(roleId) {
  return request({
    url: `/system/role/${roleId}/permissions`,
    method: 'get'
  })
}

// ========== 权限管理 ==========

/**
 * 获取权限树
 */
export function getPermissionTree() {
  return request({
    url: '/system/permission/tree',
    method: 'get'
  })
}

/**
 * 获取权限详情
 */
export function getPermissionById(id) {
  return request({
    url: `/system/permission/${id}`,
    method: 'get'
  })
}

/**
 * 创建权限
 */
export function createPermission(data) {
  return request({
    url: '/system/permission',
    method: 'post',
    data
  })
}

/**
 * 更新权限
 */
export function updatePermission(data) {
  return request({
    url: '/system/permission',
    method: 'put',
    data
  })
}

/**
 * 删除权限
 */
export function deletePermission(id) {
  return request({
    url: `/system/permission/${id}`,
    method: 'delete'
  })
}

// ========== 操作日志 ==========

/**
 * 分页查询操作日志
 */
export function getOperationLogPage(params) {
  return request({
    url: '/system/log/page',
    method: 'get',
    params
  })
}

