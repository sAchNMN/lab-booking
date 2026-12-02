/**
 * 状态映射统一收口。
 * <p>
 * 预约状态、设备状态在两三个页面都要用，抽成工具函数避免各写一遍
 * （这是「组件/逻辑复用」在答辩里最好讲的一个例子）。
 */

const BOOKING_STATUS = {
  0: { text: '待审批', type: 'warning', color: '#EF9F27' },
  1: { text: '已通过', type: 'success', color: '#1D9E75' },
  2: { text: '已驳回', type: 'danger', color: '#E24B4A' },
  3: { text: '已取消', type: 'info', color: '#B4B2A9' },
  4: { text: '已完成', type: 'primary', color: '#378ADD' },
}

const DEVICE_STATUS = {
  0: { text: '可预约', type: 'success' },
  1: { text: '维修中', type: 'warning' },
  2: { text: '已停用', type: 'info' },
}

const ACTION_TEXT = {
  SUBMIT: '提交申请',
  APPROVE: '审批通过',
  REJECT: '审批驳回',
  CANCEL: '取消预约',
  FINISH: '确认归还',
}

export function statusTag(status) {
  return BOOKING_STATUS[status] || { text: '未知', type: 'info', color: '#B4B2A9' }
}

/**
 * 状态对应的固定颜色。
 * 图表必须按状态码取色，不能按数组下标 —— 否则某个状态数量为 0 时，
 * 后面的颜色会整体前移，导致「已驳回」显示成绿色。
 */
export function statusColor(status) {
  return BOOKING_STATUS[status]?.color || '#B4B2A9'
}

export const bookingStatusCodes = [0, 1, 2, 3, 4]

export function deviceStatusTag(status) {
  return DEVICE_STATUS[status] || { text: '未知', type: 'info' }
}

export function actionText(action) {
  return ACTION_TEXT[action] || action
}

export const bookingStatusOptions = [
  { label: '待审批', value: 0 },
  { label: '已通过', value: 1 },
  { label: '已驳回', value: 2 },
  { label: '已取消', value: 3 },
  { label: '已完成', value: 4 },
]

export const deviceStatusOptions = [
  { label: '可预约', value: 0 },
  { label: '维修中', value: 1 },
  { label: '已停用', value: 2 },
]
