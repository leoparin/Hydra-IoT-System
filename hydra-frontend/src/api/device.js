import request from '../utils/request'

export function fetchDeviceList(params = {}) {
  return request({
    url: '/devices',
    method: 'get',
    params
  })
}

export function deleteDevice(id) {
  return request({
    url: `/devices/${id}`,
    method: 'delete'
  })
}

export function controlDevice(data) {
  return request({
    url: '/devices/control',
    method: 'post',
    data
  })
}
