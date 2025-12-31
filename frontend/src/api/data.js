import request from '@/utils/request'

/**
 * 扫描Key
 */
export function scanKeys(params) {
  return request({
    url: '/redis/data/scan',
    method: 'get',
    params
  })
}

/**
 * 获取Key树形结构
 */
export function getKeyTree(params) {
  return request({
    url: '/redis/data/tree',
    method: 'get',
    params
  })
}

/**
 * 获取Key信息
 */
export function getKeyInfo(params) {
  return request({
    url: '/redis/data/key/info',
    method: 'get',
    params
  })
}

/**
 * 获取Key值
 */
export function getKeyValue(params) {
  return request({
    url: '/redis/data/key/value',
    method: 'get',
    params
  })
}

/**
 * 删除Key
 */
export function deleteKeys(instanceId, keys) {
  return request({
    url: '/redis/data/key',
    method: 'delete',
    params: { instanceId },
    data: keys
  })
}

/**
 * 重命名Key
 */
export function renameKey(params) {
  return request({
    url: '/redis/data/key/rename',
    method: 'put',
    params
  })
}

/**
 * 设置TTL
 */
export function setExpire(params) {
  return request({
    url: '/redis/data/key/expire',
    method: 'put',
    params
  })
}

/**
 * String操作
 */
export function getString(params) {
  return request({
    url: '/redis/data/string',
    method: 'get',
    params
  })
}

export function setString(params) {
  return request({
    url: '/redis/data/string',
    method: 'post',
    params
  })
}

/**
 * Hash操作
 */
export function getHashAll(params) {
  return request({
    url: '/redis/data/hash/all',
    method: 'get',
    params
  })
}

/**
 * List操作
 */
export function getList(params) {
  return request({
    url: '/redis/data/list',
    method: 'get',
    params
  })
}

/**
 * Set操作
 */
export function getSetMembers(params) {
  return request({
    url: '/redis/data/set',
    method: 'get',
    params
  })
}

/**
 * ZSet操作
 */
export function getZSetMembers(params) {
  return request({
    url: '/redis/data/zset',
    method: 'get',
    params
  })
}

