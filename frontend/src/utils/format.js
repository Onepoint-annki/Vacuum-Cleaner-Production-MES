export const roleMap = { 1: '操作工', 2: '质检员', 3: '管理员', 4: '仓管员' }
export const statusMap = { 0: '禁用', 1: '启用' }
export const workOrderStatusMap = { 0: '未开工', 1: '生产中', 2: '已完工', 3: '已作废' }
export const qualityResultMap = { 0: '不合格', 1: '合格' }
export function text(value) { if (value === null || value === undefined || value === '') return '-'; return value }
export function asList(data) { if (Array.isArray(data)) return data; if (Array.isArray(data?.records)) return data.records; if (Array.isArray(data?.list)) return data.list; if (Array.isArray(data?.rows)) return data.rows; return [] }
export function flatEntries(data) { if (!data || typeof data !== 'object') return []; return Object.entries(data).map(([key, value]) => ({ key, value: typeof value === 'object' ? JSON.stringify(value) : value })) }
export function detailRows(data) { return flatEntries(data).map((item) => ({ label: item.key, value: text(item.value) })) }
