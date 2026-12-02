<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { bookingApi } from '@/api'
import { useMobile } from '@/composables/useMobile'
import { actionText, bookingStatusOptions, statusTag } from '@/utils/status'

const isMobile = useMobile()

const loading = ref(false)
const list = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 8,
  status: null,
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
  query.status = null
  query.pageNum = 1
  loadList()
}

async function handleCancel(row) {
  try {
    await ElMessageBox.confirm(
      `确定取消「${row.deviceName}」在 ${row.startTime} 的预约吗？`,
      '取消预约',
      { type: 'warning', confirmButtonText: '确定取消', cancelButtonText: '再想想' },
    )
    await bookingApi.cancel(row.id)
    ElMessage.success('已取消预约')
    loadList()
  } catch {
    // 用户放弃取消
  }
}

/* ---------------- 详情与审批流水 ---------------- */
const detailVisible = ref(false)
const detail = ref(null)
const logs = ref([])
const logsLoading = ref(false)

async function openDetail(row) {
  detail.value = row
  detailVisible.value = true
  logsLoading.value = true
  try {
    const res = await bookingApi.logs(row.id)
    logs.value = res.data
  } finally {
    logsLoading.value = false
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
          placeholder="按设备名称搜索"
          clearable
          style="width: 220px"
          @keyup.enter="handleSearch"
        />
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 140px">
          <el-option v-for="s in bookingStatusOptions" :key="s.value" :label="s.label" :value="s.value" />
        </el-select>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
      </div>

      <el-table v-loading="loading" :data="list" empty-text="还没有预约记录，去设备列表发起一条吧">
        <el-table-column label="设备" min-width="150">
          <template #default="{ row }">
            <div>{{ row.deviceName }}</div>
            <div class="muted">{{ row.deviceCode }} · {{ row.deviceLocation }}</div>
          </template>
        </el-table-column>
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
          min-width="150"
          show-overflow-tooltip
        />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusTag(row.status).type" effect="light" size="small">
              {{ statusTag(row.status).text }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" :fixed="isMobile ? false : 'right'">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click="openDetail(row)">详情</el-button>
            <el-button
              v-if="row.status === 0 || row.status === 1"
              type="danger"
              link
              size="small"
              @click="handleCancel(row)"
            >
              取消
            </el-button>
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

    <el-dialog v-model="detailVisible" title="预约详情" width="520px">
      <template v-if="detail">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="设备">
            {{ detail.deviceName }}（{{ detail.deviceCode }}）
          </el-descriptions-item>
          <el-descriptions-item label="存放位置">{{ detail.deviceLocation }}</el-descriptions-item>
          <el-descriptions-item label="预约时段">
            {{ detail.startTime }} 至 {{ detail.endTime }}
          </el-descriptions-item>
          <el-descriptions-item label="使用用途">{{ detail.purpose || '—' }}</el-descriptions-item>
          <el-descriptions-item label="当前状态">
            <el-tag :type="statusTag(detail.status).type" effect="light" size="small">
              {{ statusTag(detail.status).text }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="审批意见">{{ detail.auditRemark || '—' }}</el-descriptions-item>
        </el-descriptions>

        <div class="timeline-title">流转记录</div>
        <div v-loading="logsLoading" class="timeline-wrap">
          <el-timeline v-if="logs.length">
            <el-timeline-item
              v-for="item in logs"
              :key="item.id"
              :timestamp="item.createTime"
              placement="top"
              :type="item.action === 'REJECT' ? 'danger' : item.action === 'APPROVE' ? 'success' : 'primary'"
            >
              <div class="log-action">{{ actionText(item.action) }} · {{ item.operatorName }}</div>
              <div class="muted">{{ item.remark }}</div>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-else description="暂无流转记录" :image-size="60" />
        </div>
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

.timeline-title {
  margin: 22px 0 12px;
  font-size: 14px;
  font-weight: 500;
  color: #042c53;
}

.timeline-wrap {
  max-height: 260px;
  overflow-y: auto;
}

.log-action {
  font-size: 13px;
  color: #3a4453;
}
</style>
