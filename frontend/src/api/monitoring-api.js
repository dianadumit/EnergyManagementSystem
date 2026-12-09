import { http } from "./rest-client";

export const MonitoringAPI = {
  getDaily: (deviceId, day) =>
      http.get(`/api/monitoring/${deviceId}/${day}`),
};
