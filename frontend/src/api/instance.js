import request from '@/utils/request'

/**
 * 获取实例列表
 */
export function getInstanceList(params) {
  return request({
    url: '/redis/instance/list',
    method: 'get',
    params
  })
}

/**
 * 分页查询实例
 */
export function getInstancePage(params) {
  return request({
    url: '/redis/instance/page',
    method: 'get',
    params
  })
}

/**
 * 获取实例详情
 */
export function getInstanceById(id) {
  return request({
    url: `/redis/instance/${id}`,
    method: 'get'
  })
}

/**
 * 创建实例
 */
export function createInstance(data) {
  return request({
    url: '/redis/instance',
    method: 'post',
    data
  })
}

/**
 * 更新实例
 */
export function updateInstance(data) {
  return request({
    url: '/redis/instance',
    method: 'put',
    data
  })
}

/**
 * 删除实例
 */
export function deleteInstance(id) {
  return request({
    url: `/redis/instance/${id}`,
    method: 'delete'
  })
}

/**
 * 测试连接
 */
export function testConnection(data) {
  return request({
    url: '/redis/instance/test',
    method: 'post',
    data
  })
}

/**
 * 获取实例信息
 */
export function getInstanceInfo(id, section) {
  return request({
    url: `/redis/instance/${id}/info`,
    method: 'get',
    params: { section }
  })
}

