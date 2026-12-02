<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { bookingApi } from '@/api'
import { useMobile } from '@/composables/useMobile'
import { bookingStatusOptions, statusTag } from '@/utils/status'

const isMobile = useMobile()

const loading = ref(false)
const list = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 8,
  status: 0,
  keyword: '',
})

async function loadList() {
  loading.value = true
  try {
    const res = await bookingApi.page({ ...query })
    list.value = res.data.records
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.pageNum = 1
  loadList()
}

function handleReset() {
  query.keyword = ''
  query.status = 0
  query.pageNum = 1
  loadList()
}

/* ---------------- 审批 ---------------- */
const auditVisible = ref(false)
const auditSubmitting = ref(false)
const auditRow = ref(null)
const auditForm = reactive({
  approved: true,
  remark: '',
})

function openAudit(row, approved) {
  auditRow.value = row
  auditForm.approved = approved
  auditForm.remark = approved ? '同意，请按时归还' : ''
  auditVisible.value = true
}

async function submitAudit() {
  if (!auditForm.approved && !auditForm.remark.trim()) {
    ElMessage.warning('驳回时请填写驳回原因')
    return
  }
  auditSubmitting.value = true
  try {
    await bookingApi.audit({
      bookingId: auditRow.value.id,
      approved: auditForm.approved,
      remark: auditForm.remark.trim() || null,
    })
    ElMessage.success(auditForm.approved ? '已审批通过' : '已驳回')
    auditVisible.value = false
    loadList()
  } finally {
    auditSubmitting.value = false
  }
}

async function handleFinish(row) {
  try {
    await ElMessageBox.confirm(
      `确认「${row.deviceName}」已归还吗？确认后该预约单将标记为已完成。`,
      '确认归还',
      { type: 'info', confirmButtonText: '确认归还', cancelButtonText: '取消' },
    )
    await bookingApi.finish(row.id)
    ElMessage.success('已确认归还')
    loadList()
  } catch {
    // 取消操作
  }
}

onMounted(loadList)
</script>

<template>
  <div>
    <div class="panel">
      <div class="toolbar">
        <el-input
          v-model="query.keyword"
          placeholder="按设备 / 申请人 / 用途搜索"
          clearable
          style="width: 250px"
          @keyup.enter="handleSearch"
        />
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px">
          <el-option v-for="s in bookingStatusOptions" :key="s.value" :label="s.label" :value="s.value" />
        </el-select>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="list" empty-text="暂无待处理的预约申请">
        <el-table-column label="设备" min-width="150">
          <template #default="{ row }">
            <div>{{ row.deviceName }}</div>
            <div class="muted">{{ row.deviceCode }} · {{ row.deviceLocation }}</div>
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="申请人" width="100" />
        <el-table-column label="预约时段" width="230">
          <template #default="{ row }">
            <div>{{ row.startTime }}</div>
            <div class="muted">至 {{ row.endTime }}</div>
          </template>
        </el-table-column>
        <el-table-column
          v-if="!isMobile"
          prop="purpose"
          label="用途"
          min-width="140"
          show-overflow-tooltip
        />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status).type" effect="light" size="small">
              {{ statusTag(row.status).text }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="170" :fixed="isMobile ? false : 'right'">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" link size="small" @click="openAudit(row, true)">通过</el-button>
              <el-button type="danger" link size="small" @click="openAudit(row, false)">驳回</el-button>
            </template>
            <el-button
              v-else-if="row.status === 1"
              type="primary"
              link
              size="small"
              @click="handleFinish(row)"
            >
              确认归还
            </el-button>
            <span v-else class="muted">已处理</span>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination
          layout="total, prev, pager, next"
          :total="total"
          :current-page="query.pageNum"
          :page-size="query.pageSize"
          @current-change="(page) => { query.pageNum = page; loadList() }"
        />
      </div>
    </div>

    <el-dialog v-model="auditVisible" :title="auditForm.approved ? '审批通过' : '驳回申请'" width="460px">
      <div v-if="auditRow" class="audit-summary">
        <div><span class="label">设备：</span>{{ auditRow.deviceName }}</div>
        <div><span class="label">申请人：</span>{{ auditRow.userName }}</div>
        <div><span class="label">时段：</span>{{ auditRow.startTime }} 至 {{ auditRow.endTime }}</div>
      </div>
      <el-input
        v-model="auditForm.remark"
        type="textarea"
        :rows="3"
        maxlength="120"
        show-word-limit
        :placeholder="auditForm.approved ? '审批意见（选填）' : '请填写驳回原因'"
      />
      <template #footer>
        <el-button @click="auditVisible = false">取消</el-button>
        <el-button
          :type="auditForm.approved ? 'success' : 'danger'"
          :loading="auditSubmitting"
          @click="submitAudit"
        >
          {{ auditForm.approved ? '确认通过' : '确认驳回' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.pager {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.audit-summary {
  padding: 12px 14px;
  margin-bottom: 14px;
  font-size: 13px;
  line-height: 1.9;
  color: #3a4453;
  background: #f7f9fc;
  border-radius: 8px;
}

.audit-summary .label {
  color: #9aa5b4;
}
</style>
