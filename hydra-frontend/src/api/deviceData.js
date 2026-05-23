import request from '../utils/request'

export function fetchDeviceHistory(deviceId, params = {}) {
  return request({
    url: `/device-data/history/${deviceId}`,
    method: 'get',
    params
  })
}
