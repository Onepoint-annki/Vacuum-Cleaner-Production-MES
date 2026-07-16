export const roleMap = { 1: '操作工', 2: '质检员', 3: '管理员', 4: '仓管员' }
export const statusMap = { 0: '禁用', 1: '启用' }
export const equipmentStatusMap = { 0: '运行', 1: '维修', 2: '异常', 3: '停机' }
export const processStatusMap = { 0: '停用', 1: '启用' }
export const materialStatusMap = { 0: '停用', 1: '启用' }
export const workOrderStatusMap = { 0: '未开工', 1: '生产中', 2: '已完工', 3: '已取消' }
export const produceStatusMap = { 0: '生产中', 1: '已完成' }
export const qualityResultMap = { 0: '不合格', 1: '合格' }
export const qualityCheckTypeMap = { 0: '生产初检', 1: '返工复检' }

export const equipmentStatusTypeMap = { 0: 'success', 1: 'warning', 2: 'danger', 3: 'info' }
export const workOrderStatusTypeMap = { 0: 'info', 1: 'primary', 2: 'success', 3: 'danger' }
export const enableStatusTypeMap = { 0: 'info', 1: 'success' }
export const qualityResultTypeMap = { 0: 'danger', 1: 'success' }

export const fieldLabelMap = {
  empNo: '工号', empName: '姓名', password: '密码', dept: '部门', role: '角色', phone: '手机号', status: '状态',
  equipmentCode: '设备编码', equipmentName: '设备名称', workstation: '工位', lastMaintainTime: '上次维保时间', remark: '备注',
  materialCode: '物料编码', materialName: '物料名称', unit: '单位', stockNum: '库存数量', safeStockNum: '安全库存',
  processCode: '工序编码', processName: '工序名称', sortNo: '排序号', standardSeconds: '标准工时（秒）',
  orderNo: '工单编号', productModel: '产品型号', planNum: '计划数量', finishNum: '完成数量', startTime: '开始时间', finishTime: '完工时间',
  endTime: '结束时间', endtime: '结束时间', end_time: '结束时间', beginTime: '开始时间', begintime: '开始时间', begin_time: '开始时间',
  productSn: '产品SN', employeeName: '员工姓名', inspectorName: '质检员', inspectorEmpNo: '质检员工号',
  result: '质检结果', originalResult: '原始质检结果', defectDesc: '缺陷描述', checkType: '检验类型', originalCheckId: '原始质检记录编号', reworkTaskId: '关联返工任务编号', reworkNo: '关联返工单号', checkTime: '质检时间',
  locationCode: '库位编码', operatorName: '入库人员', operatorEmpNo: '入库人员工号', storageTime: '入库时间',
  createTime: '创建时间', updateTime: '更新时间', createdAt: '创建时间', updatedAt: '更新时间'
}

const hiddenDetailKeys = new Set(['id', 'workOrderId', 'processId', 'employeeId', 'equipmentId', 'inspectorId', 'operatorId', 'materialId', 'productId', 'qualityCheckId', 'recordId'])
const fallbackLabelMap = { code: '编码', name: '名称', no: '编号', num: '数量', total: '总数', time: '时间', date: '日期', desc: '描述', type: '类型' }
export function text(value) { return value === null || value === undefined || value === '' ? '空' : value }
export function asList(data) { if (Array.isArray(data)) return data; if (Array.isArray(data?.records)) return data.records; if (Array.isArray(data?.list)) return data.list; if (Array.isArray(data?.rows)) return data.rows; return [] }
export function formatByKey(key, value) { if (key === 'role') return roleMap[value] || text(value); if (key === 'status') return statusMap[value] || text(value); if (key === 'result' || key === 'originalResult') return qualityResultMap[value] || text(value); if (key === 'checkType') return qualityCheckTypeMap[value] || text(value); return text(value) }
export function labelForKey(key) { if (fieldLabelMap[key]) return fieldLabelMap[key]; const normalized = String(key || '').replace(/_/g, ' ').replace(/([a-z])([A-Z])/g, '$1 $2').toLowerCase(); if (fieldLabelMap[normalized]) return fieldLabelMap[normalized]; for (const [part, label] of Object.entries(fallbackLabelMap)) { if (normalized.endsWith(part)) return label } return key }
export function detailRows(data, type = '') { if (!data || typeof data !== 'object') return []; return Object.entries(data).filter(([k]) => k !== 'password' && !hiddenDetailKeys.has(k)).map(([key, value]) => { let v = value; if (key === 'role') v = roleMap[value] || text(value); else if (key === 'status') { if (type === 'equipment') v = equipmentStatusMap[value] || text(value); else if (type === 'process') v = processStatusMap[value] || text(value); else if (type === 'material') v = materialStatusMap[value] || text(value); else if (type === 'workOrder') v = workOrderStatusMap[value] || text(value); else if (type === 'produce') v = produceStatusMap[value] || text(value); else v = statusMap[value] || text(value) } else if (key === 'result' || key === 'originalResult') v = qualityResultMap[value] || text(value); else if (key === 'checkType') v = qualityCheckTypeMap[value] || text(value); else if (typeof value === 'object' && value !== null) v = JSON.stringify(value); return { label: labelForKey(key), value: text(v) } }) }
export function required(message) { return [{ required: true, message, trigger: 'blur' }] }
export function rangeRule(label, min, max) { return { validator: (_, v, cb) => { if (v === '' || v === null || v === undefined) return cb(); const n = Number(v); if (!Number.isFinite(n)) return cb(new Error(`${label}必须是数字`)); if (n < min || n > max) return cb(new Error(`${label}必须在${min}到${max}之间`)); cb() }, trigger: 'blur' } }
export function buildQueryParams(query) { return { pageNum: 1, pageSize: 200, queryField: query.queryField || 'all', keyword: query.keyword || '' } }
export function toInt(v) { if (v === '' || v === null || v === undefined) return null; const n = Number(v); return Number.isFinite(n) ? Math.trunc(n) : null }
export function equipmentStatusType(status) { return equipmentStatusTypeMap[Number(status)] || 'info' }
export function workOrderStatusType(status) { return workOrderStatusTypeMap[Number(status)] || 'info' }
export function enableStatusType(status) { return enableStatusTypeMap[Number(status)] || 'info' }
export function qualityResultType(result) { return qualityResultTypeMap[Number(result)] || 'info' }
export function isLowStock(row) { return Number(row?.stockNum || 0) <= Number(row?.safeStockNum || 0) }
