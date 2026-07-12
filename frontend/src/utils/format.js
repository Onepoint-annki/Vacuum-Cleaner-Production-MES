export const roleMap = { 1: '???', 2: '???', 3: '???', 4: '???' }
export const statusMap = { 0: '??', 1: '??' }
export const equipStatusMap = { 0: '??', 1: '???', 2: '??', 3: '??' }
export const workOrderStatusMap = { 0: '???', 1: '???', 2: '???', 3: '???' }
export const qualityResultMap = { 0: '???', 1: '??' }
export const produceStatusMap = { 0: '???', 1: '???' }

export const fieldLabelMap = {
  id: 'ID', empNo: '??', empName: '??', password: '??', dept: '??', role: '??', phone: '???', status: '??',
  equipmentCode: '????', equipmentName: '????', workstation: '??', lastMaintainTime: '????', remark: '??',
  materialCode: '????', materialName: '????', unit: '??', stockNum: '????', safeStockNum: '????',
  processCode: '????', processName: '????', sortNo: '????', standardSeconds: '???????',
  orderNo: '????', productModel: '????', planNum: '????', finishNum: '????', startTime: '????', finishTime: '????',
  productSn: '??SN', workOrderId: '??ID', processId: '??ID', employeeId: '??ID', employeeName: '????', equipmentId: '??ID',
  inspectorId: '???ID', inspectorName: '???', result: '????', defectDesc: '????', checkTime: '????',
  locationCode: '??', operatorId: '????ID', operatorName: '????', storageTime: '????',
  createTime: '????', updateTime: '????'
}

export function text(value) { return value === null || value === undefined || value === '' ? '?' : value }
export function asList(data) { if (Array.isArray(data)) return data; if (Array.isArray(data?.records)) return data.records; if (Array.isArray(data?.list)) return data.list; if (Array.isArray(data?.rows)) return data.rows; return [] }
export function flatEntries(data) { if (!data || typeof data !== 'object') return []; return Object.entries(data) }
export function displayValue(key, value) {
  if (key === 'role') return roleMap[value] || text(value)
  if (key === 'status') return statusMap[value] || equipStatusMap[value] || workOrderStatusMap[value] || text(value)
  if (key === 'result') return qualityResultMap[value] || text(value)
  return text(value)
}
export function detailRows(data) { return flatEntries(data).map(([key, value]) => ({ label: fieldLabelMap[key] || key, value: displayValue(key, value) })) }
export function positiveInt(rule, value, callback) {
  const n = Number(value)
  if (!Number.isInteger(n) || n <= 0) return callback(new Error('????? 0 ???'))
  if (n > 1000000) return callback(new Error('????????? 1000000'))
  callback()
}
export function nonNegativeInt(rule, value, callback) {
  const n = Number(value)
  if (!Number.isInteger(n) || n < 0) return callback(new Error('?????? 0 ???'))
  if (n > 100000000) return callback(new Error('????????? 100000000'))
  callback()
}
