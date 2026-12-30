import { api } from './client';

export const listUsers = (params) => api.get('/api/admin/users', { params }).then(r => r.data);
export const getUser = (id) => api.get(`/api/admin/users/${id}`).then(r => r.data);
export const createUser = (payload) => api.post('/api/admin/users', payload).then(r => r.data);
export const updateUser = (id, payload) => api.put(`/api/admin/users/${id}`, payload).then(r => r.data);
export const setUserStatus = (id, active) => api.patch(`/api/admin/users/${id}/status`, { active }).then(r => r.data);
export const removeUser = (id) => api.delete(`/api/admin/users/${id}`).then(r => r.data);
export const resetUserPassword = (id, newPassword) => api.post(`/api/admin/users/${id}/reset-password`, { newPassword }).then(r => r.data);
export const listSettings = (category) => api.get('/api/admin/settings', { params: category ? { category } : {} }).then(r => r.data);
export const createSetting = (category, key, payload) => api.post('/api/admin/settings', payload, { params: { category, key } }).then(r => r.data);
export const updateSetting = (id, payload) => api.put(`/api/admin/settings/${id}`, payload).then(r => r.data);
export const deleteSetting = (id) => api.delete(`/api/admin/settings/${id}`).then(r => r.data);
export const listMasterData = () => api.get('/api/admin/master-data').then(r => r.data);
export const createMasterData = (payload) => api.post('/api/admin/master-data', payload).then(r => r.data);
export const updateMasterData = (id, payload) => api.put(`/api/admin/master-data/${id}`, payload).then(r => r.data);
export const deleteMasterData = (id) => api.delete(`/api/admin/master-data/${id}`).then(r => r.data);
export const listSystemAudit = (params) => api.get('/api/admin/audit', { params }).then(r => r.data);

export const listAccessMatrix = () => api.get('/api/admin/access-matrix').then(r => r.data);
