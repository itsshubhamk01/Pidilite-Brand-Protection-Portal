import { api } from './client';

export const listDbTables = () => api.get('/api/admin/database/tables').then(r => r.data);
export const getDbRows = (table, params={}) => api.get(`/api/admin/database/${encodeURIComponent(table)}/rows`, {params}).then(r => r.data);
