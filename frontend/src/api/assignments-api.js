import { http } from './rest-client';

export const AssignmentsAPI = {
  listByUser:  (userId)   => http.get(`/api/user-devices/user/${userId}`),
  listByDevice:(deviceId) => http.get(`/api/user-devices/device/${deviceId}`),
  link:        (userId, deviceId) => http.post('/api/user-devices', { userId, deviceId }),
  unlink:      (userId, deviceId) => http.del('/api/user-devices', { userId, deviceId })
};
