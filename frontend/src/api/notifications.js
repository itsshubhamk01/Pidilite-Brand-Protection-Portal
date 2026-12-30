import { api } from './client';
export const listNotifications = () => api.get('/api/notifications').then(r=>r.data);
export const markNotificationRead = (id) => api.patch(`/api/notifications/${id}/read`).then(r=>r.data);
export const deleteNotification = (id) => api.delete(`/api/notifications/${id}`).then(r=>r.data);
