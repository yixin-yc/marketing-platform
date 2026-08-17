// API统一导出
export * from './activity'
export * from './coupon'
export * from './user'
export * from './point'

// 通用API
import request from '@/utils/request'

// 上传文件
export function uploadFile(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/common/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 下载文件
export function downloadFile(url, filename) {
  return request({
    url,
    method: 'get',
    responseType: 'blob'
  }).then(response => {
    const link = document.createElement('a')
    link.href = URL.createObjectURL(response.data)
    link.download = filename
    link.click()
    URL.revokeObjectURL(link.href)
  })
}