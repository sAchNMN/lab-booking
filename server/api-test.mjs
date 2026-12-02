// 默认连本机 8080，可用环境变量覆盖：BASE_URL=http://127.0.0.1:18082/api node api-test.mjs
const BASE = process.env.BASE_URL || 'http://127.0.0.1:8080/api'

async function req(method, path, body, token) {
  const headers = { 'Content-Type': 'application/json' }
  if (token) headers.Authorization = `Bearer ${token}`
  const res = await fetch(BASE + path, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined,
  })
  return res.json()
}

const ok = (t) => `\u2713 ${t}`
const bad = (t) => `\u2717 ${t}`

async function main() {
  let pass = 0
  let fail = 0
  const check = (cond, label, extra = '') => {
    if (cond) {
      pass++
      console.log(ok(label), extra)
    } else {
      fail++
      console.log(bad(label), extra)
    }
  }

  const admin = await req('POST', '/auth/login', { username: 'admin', password: '123456' })
  check(admin.code === 200 && admin.data.token, '管理员登录', admin.data?.roleName || admin.message)
  const adminToken = admin.data.token

  const stu = await req('POST', '/auth/login', { username: 'student', password: '123456' })
  check(stu.code === 200, '学生登录', stu.data?.realName || stu.message)
  const stuToken = stu.data.token

  const wrong = await req('POST', '/auth/login', { username: 'student', password: 'wrong' })
  check(wrong.code !== 200, '错误密码被拒绝', wrong.message)

  const devices = await req('GET', '/devices?pageNum=1&pageSize=5', null, stuToken)
  check(devices.code === 200 && devices.data.total === 8, '设备分页', `total=${devices.data?.total}`)

  const noAuth = await req('GET', '/devices', null, null)
  check(noAuth.code === 401, '无 token 拦截', noAuth.message)

  const occupied = await req(
    'POST',
    '/bookings',
    { deviceId: 1, startTime: '2026-12-05 10:00:00', endTime: '2026-12-05 12:00:00', purpose: '测试冲突' },
    stuToken,
  )
  check(occupied.code !== 200, '时段冲突被拦截', occupied.message)

  const free = await req(
    'POST',
    '/bookings',
    { deviceId: 1, startTime: '2026-12-20 09:00:00', endTime: '2026-12-20 11:00:00', purpose: '端到端测试' },
    stuToken,
  )
  check(free.code === 200, '空闲时段预约成功', free.message)

  const mine = await req('GET', '/bookings?pageNum=1&pageSize=20', null, stuToken)
  const created = mine.data.records.find((b) => b.purpose === '端到端测试')
  check(Boolean(created) && created.status === 0, '学生端看到待审批单', `statusText=${created?.statusText}`)

  const stuAudit = await req('POST', '/bookings/audit', { bookingId: created.id, approved: true }, stuToken)
  check(stuAudit.code === 403, '学生无审批权限', stuAudit.message)

  const audit = await req(
    'POST',
    '/bookings/audit',
    { bookingId: created.id, approved: true, remark: '同意，请按时归还' },
    adminToken,
  )
  check(audit.code === 200, '管理员审批通过', audit.message)

  const again = await req('POST', '/bookings/audit', { bookingId: created.id, approved: true }, adminToken)
  check(again.code !== 200, '重复审批被拒绝', again.message)

  const logs = await req('GET', `/bookings/${created.id}/logs`, null, stuToken)
  check(logs.code === 200 && logs.data.length === 2, '流转记录完整', `条数=${logs.data?.length}`)

  const finish = await req('PUT', `/bookings/${created.id}/finish`, null, adminToken)
  check(finish.code === 200, '确认归还', finish.message)

  const stats = await req('GET', '/stats/overview', null, adminToken)
  check(stats.code === 200 && stats.data.deviceTotal === 8, '看板统计',
    `设备${stats.data?.deviceTotal} 预约${stats.data?.bookingTotal} 待审${stats.data?.pendingTotal}`)

  const past = await req(
    'POST',
    '/bookings',
    { deviceId: 2, startTime: '2020-01-01 09:00:00', endTime: '2020-01-01 10:00:00', purpose: '过去时间' },
    stuToken,
  )
  check(past.code !== 200, '过去时段被拒绝', past.message)

  const broken = await req(
    'POST',
    '/bookings',
    { deviceId: 5, startTime: '2026-12-22 09:00:00', endTime: '2026-12-22 10:00:00', purpose: '维修中设备' },
    stuToken,
  )
  check(broken.code !== 200, '维修中设备不可预约', broken.message)

  console.log(`\n结果：通过 ${pass} 项，失败 ${fail} 项`)
  process.exit(fail === 0 ? 0 : 1)
}

main().catch((e) => {
  console.error('测试异常:', e.message)
  process.exit(1)
})
