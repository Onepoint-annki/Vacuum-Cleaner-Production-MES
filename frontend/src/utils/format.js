export const roleMap = { 1: '操作工', 2: '质检员', 3: '管理员', 4: '仓管员' }
export const statusMap = { 0: '禁用', 1: '启用' }
export const equipmentStatusMap = { 0: '正常', 1: '维保', 2: '故障', 3: '停用' }
export const processStatusMap = { 0: '停用', 1: '启用' }
export const materialStatusMap = { 0: '停用', 1: '启用' }
export const workOrderStatusMap = { 0: '未开工', 1: '生产中', 2: '已完工', 3: '已取消' }
export const produceStatusMap = { 0: '生产中', 1: '已完成' }
export const qualityResultMap = { 0: '不合格', 1: '合格' }

export const fieldLabelMap = {
  id: 'ID', empNo: '工号', empName: '姓名', password: '密码', dept: '部门', role: '角色', phone: '手机号', status: '状态',
  equipmentCode: '设备编码', equipmentName: '设备名称', workstation: '工位', lastMaintainTime: '上次维保时间', remark: '备注',
  materialCode: '物料编码', materialName: '物料名称', unit: '单位', stockNum: '库存数量', safeStockNum: '安全库存',
  processCode: '工序编码', processName: '工序名称', sortNo: '排序号', standardSeconds: '标准工时（秒）',
  orderNo: '工单编号', productModel: '产品型号', planNum: '计划数量', finishNum: '完成数量', startTime: '开始时间', finishTime: '完工时间',
  productSn: '产品SN', workOrderId: '工单ID', processId: '工序ID', employeeId: '员工ID', equipmentId: '设备ID', processName: '工序名称', employeeName: '员工姓名',
  inspectorId: '质检员ID', inspectorName: '质检员', result: '质检结果', defectDesc: '缺陷描述', checkTime: '质检时间',
  locationCode: '库位编码', operatorId: '入库人员ID', operatorName: '入库人员', storageTime: '入库时间',
  createTime: '创建时间', updateTime: '更新时间'
}

export function text(value) { return value === null || value === undefined || value === '' ? '空' : value }
export function asList(data) { if (Array.isArray(data)) return data; if (Array.isArray(data?.records)) return data.records; if (Array.isArray(data?.list)) return data.list; if (Array.isArray(data?.rows)) return data.rows; return [] }
export function formatByKey(key, value) {
  if (key === 'role') return roleMap[value] || text(value)
  if (key === 'status') return statusMap[value] || equipmentStatusMap[value] || text(value)
  if (key === 'result') return qualityResultMap[value] || text(value)
  return text(value)
}
export function detailRows(data, type = '') {
  if (!data || typeof data !== 'object') return []
  return Object.entries(data).filter(([k]) => k !== 'password').map(([key, value]) => {
    let v = value
    if (key === 'role') v = roleMap[value] || text(value)
    else if (key === 'status') {
      if (type === 'equipment') v = equipmentStatusMap[value] || text(value)
      else if (type === 'process') v = processStatusMap[value] || text(value)
      else if (type === 'material') v = materialStatusMap[value] || text(value)
      else if (type === 'workOrder') v = workOrderStatusMap[value] || text(value)
      else if (type === 'produce') v = produceStatusMap[value] || text(value)
      else v = statusMap[value] || text(value)
    } else if (key === 'result') v = qualityResultMap[value] || text(value)
    else if (typeof value === 'object' && value !== null) v = JSON.stringify(value)
    return { label: fieldLabelMap[key] || key, value: text(v) }
  })
}
export function required(message) { return [{ required: true, message, trigger: 'blur' }] }
export function rangeRule(label, min, max) { return { validator: (_, v, cb) => { if (v === '' || v === null || v === undefined) return cb(); const n = Number(v); if (!Number.isFinite(n)) return cb(new Error(`${label}必须是数字`)); if (n < min || n > max) return cb(new Error(`${label}必须在${min}到${max}之间`)); cb() }, trigger: 'blur' } }
export function buildQueryParams(query) { return { pageNum: 1, pageSize: 200, queryField: query.queryField || 'all', keyword: query.keyword || '' } }
export function toInt(v) { if (v === '' || v === null || v === undefined) return null; const n = Number(v); return Number.isFinite(n) ? Math.trunc(n) : null }
