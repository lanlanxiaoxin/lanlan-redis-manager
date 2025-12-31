import request from '@/utils/request'

/**
 * 用户登录
 */
export function login(data) {
  return request({
    url: '/auth/login',
    method: 'post',
    data
  })
}

/**
 * 用户注册
 */
export function register(data) {
  return request({
    url: '/auth/register',
    method: 'post',
    data
  })
}

/**
 * 用户登出
 */
export function logout() {
  return request({
    url: '/auth/logout',
    method: 'post'
  })
}

/**
 * 修改当前用户密码
 */
export function changeMyPassword(oldPassword, newPassword) {
  return request({
    url: '/auth/change-password',
    method: 'put',
    params: {
      oldPassword,
      newPassword
    }
  })
}

