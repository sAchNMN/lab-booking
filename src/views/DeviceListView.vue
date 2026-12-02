<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { bookingApi, deviceApi } from '@/api'
import { useUserStore } from '@/stores/user'
import { useMobile } from '@/composables/useMobile'
import { deviceStatusOptions, deviceStatusTag } from '@/utils/status'

const userStore = useUserStore()
const isMobile = useMobile()

const loading = ref(false)
const list = ref([])
const categories = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 8,
  keyword: '',
  categoryId: null,
  status: null,
})

/* ---------------- 列表 ---------------- */
async function loadList() {
  loading.value = true
  try {
    const res = await deviceApi.page({ ...query })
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
  query.categoryId = null
  query.status = null
  query.pageNum = 1
  loadList()
}

function handlePageChange(page) {
  query.pageNum = page
  loadList()
}

/* ---------------- 预约 ---------------- */
const bookingVisible = ref(false)
const bookingSubmitting = ref(false)
const bookingFormRef = ref()
const bookingForm = reactive({
  deviceId: null,
  deviceName: '',
  timeRange: [],
  purpose: '',
})

const occupied = ref([])
const occupiedLoading = ref(false)

const bookingRules = {
  timeRange: [{ required: true, message: '请选择预约时段', trigger: 'change' }],
  purpose: [{ required: true, message: '请填写使用用途', trigger: 'blur' }],
}

/** 把 2026-12-05 09:00:00 压成 12-05 09:00，一行能放下 */
function slotText(slot) {
  const short = (value) => value.slice(5, 16).replace('T', ' ')
  return `${short(slot.startTime)} ~ ${short(slot.endTime)}`
}

async function openBooking(row) {
  bookingForm.deviceId = row.id
  bookingForm.deviceName = `${row.name}（${row.code}）`
  bookingForm.timeRange = []
  bookingForm.purpose = ''
  occupied.value = []
  bookingVisible.value = true

  occupiedLoading.value = true
  try {
    const res = await bookingApi.occupied(row.id)
    occupied.value = res.data || []
  } finally {
    occupiedLoading.value = false
  }
}

async function submitBooking() {
  const valid = await bookingFormRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  bookingSubmitting.value = true
  try {
    await bookingApi.create({
      deviceId: bookingForm.deviceId,
      startTime: bookingForm.timeRange[0],
      endTime: bookingForm.timeRange[1],
      purpose: bookingForm.purpose,
    })
    ElMessage.success('预约申请已提交，等待管理员审批')
    bookingVisible.value = false
  } finally {
    bookingSubmitting.value = false
  }
}

/* ---------------- 设备维护（管理员） ---------------- */
const deviceVisible = ref(false)
const deviceSubmitting = ref(false)
const deviceFormRef = ref()
const isEdit = ref(false)
const deviceForm = reactive({
  id: null,
  code: '',
  name: '',
  categoryId: null,
  location: '',
  status: 0,
  description: '',
})

const deviceRules = {
  code: [{ required: true, message: '请输入设备编号', trigger: 'blur' }],
  name: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
}

function openCreate() {
  isEdit.value = false
  Object.assign(deviceForm, {
    id: null,
    code: '',
    name: '',
    categoryId: null,
    location: '',
    status: 0,
    description: '',
  })
  deviceVisible.value = true
}

function openEdit(row) {
  isEdit.value = true
  Object.assign(deviceForm, {
    id: row.id,
    code: row.code,
    name: row.name,
    categoryId: row.categoryId,
    location: row.location,
    status: row.status,
    description: row.description,
  })
  deviceVisible.value = true
}

async function submitDevice() {
  const valid = await deviceFormRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  deviceSubmitting.value = true
  try {
    const payload = {
      code: deviceForm.code,
      name: deviceForm.name,
      categoryId: deviceForm.categoryId,
      location: deviceForm.location,
      status: deviceForm.status,
      description: deviceForm.description,
    }
    if (isEdit.value) {
      await deviceApi.update(deviceForm.id, payload)
      ElMessage.success('修改成功')
    } else {
      await deviceApi.create(payload)
      ElMessage.success('新增成功')
    }
    deviceVisible.value = false
    loadList()
  } finally {
    deviceSubmitting.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除设备「${row.name}」吗？该操作不可恢复。`, '删除确认', {
      type: 'warning',
      confirmButtonText: '删除',
      cancelButtonText: '取消',
    })
    await deviceApi.remove(row.id)
    ElMessage.success('删除成功')
    loadList()
  } catch {
    // 取消删除
  }
}

onMounted(async () => {
  const res = await deviceApi.categories()
  categories.value = res.data
  loadList()
})
</script>

<template>
  <div>
    <div class="panel">
      <div class="toolbar">
        <el-input
          v-model="query.keyword"
          placeholder="按名称 / 编号 / 位置搜索"
          clearable
          style="width: 240px"
          @keyup.enter="handleSearch"
        />
        <el-select v-model="query.categoryId" placeholder="全部分类" clearable style="width: 150px">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 130px">
          <el-option v-for="s in deviceStatusOptions" :key="s.value" :label="s.label" :value="s.value" />
        </el-select>
        <el-button type="primary" @click="handleSearch">查询</el-button>
        <el-button @click="handleReset">重置</el-button>
        <div class="spacer"></div>
        <el-button v-if="userStore.isAdmin" type="primary" plain @click="openCreate">
          <el-icon><Plus /></el-icon>新增设备
        </el-button>
      </div>

      <el-table v-loading="loading" :data="list" empty-text="没有找到符合条件的设备">
        <el-table-column v-if="!isMobile" prop="code" label="编号" width="130" />
        <el-table-column label="设备名称" min-width="140">
          <template #default="{ row }">
            <div>{{ row.name }}</div>
            <div v-if="isMobile" class="muted">{{ row.code }}</div>
          </template>
        </el-table-column>
        <el-table-column v-if="!isMobile" prop="categoryName" label="分类" width="120" />
        <el-table-column v-if="!isMobile" prop="location" label="存放位置" width="140" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="deviceStatusTag(row.status).type" effect="light" size="small">
              {{ deviceStatusTag(row.status).text }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column
          label="操作"
          :width="userStore.isAdmin ? 190 : 90"
          :fixed="isMobile ? false : 'right'"
        >
          <template #default="{ row }">
            <el-button
              v-if="row.status === 0"
              type="primary"
              link
              size="small"
              @click="openBooking(row)"
            >
              预约
            </el-button>
            <el-button v-if="userStore.isAdmin" type="primary" link size="small" @click="openEdit(row)">
              编辑
            </el-button>
            <el-button v-if="userStore.isAdmin" type="danger" link size="small" @click="handleDelete(row)">
              删除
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
          @current-change="handlePageChange"
        />
      </div>
    </div>

    <!-- 预约弹窗 -->
    <el-dialog v-model="bookingVisible" title="提交预约申请" width="560px">
      <el-form ref="bookingFormRef" :model="bookingForm" :rules="bookingRules" label-width="84px">
        <el-form-item label="设备">
          <span>{{ bookingForm.deviceName }}</span>
        </el-form-item>
        <el-form-item label="已占用">
          <div v-loading="occupiedLoading" class="slots">
            <template v-if="occupied.length">
              <span v-for="slot in occupied" :key="slot.startTime" class="slot">
                {{ slotText(slot) }}
              </span>
            </template>
            <span v-else-if="!occupiedLoading" class="muted">暂无占用</span>
          </div>
        </el-form-item>
        <el-form-item label="预约时段" prop="timeRange">
          <el-date-picker
            v-model="bookingForm.timeRange"
            type="datetimerange"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            :default-time="[new Date(2000, 0, 1, 9, 0, 0), new Date(2000, 0, 1, 11, 0, 0)]"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="使用用途" prop="purpose">
          <el-input
            v-model="bookingForm.purpose"
            type="textarea"
            :rows="3"
            maxlength="200"
            show-word-limit
            placeholder="例如：电子技术实验课，小组 4 人使用"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="bookingVisible = false">取消</el-button>
        <el-button type="primary" :loading="bookingSubmitting" @click="submitBooking">提交申请</el-button>
      </template>
    </el-dialog>

    <!-- 设备维护弹窗 -->
    <el-dialog v-model="deviceVisible" :title="isEdit ? '编辑设备' : '新增设备'" width="520px">
      <el-form ref="deviceFormRef" :model="deviceForm" :rules="deviceRules" label-width="80px">
        <el-form-item label="编号" prop="code">
          <el-input v-model="deviceForm.code" placeholder="如 LAB-OSC-002" />
        </el-form-item>
        <el-form-item label="名称" prop="name">
          <el-input v-model="deviceForm.name" placeholder="设备名称" />
        </el-form-item>
        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="deviceForm.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="存放位置">
          <el-input v-model="deviceForm.location" placeholder="如 实验楼 A301" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="deviceForm.status">
            <el-radio v-for="s in deviceStatusOptions" :key="s.value" :value="s.value">
              {{ s.label }}
            </el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="deviceForm.description" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="deviceVisible = false">取消</el-button>
        <el-button type="primary" :loading="deviceSubmitting" @click="submitDevice">保存</el-button>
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

.slots {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
  min-height: 24px;
}

.slot {
  padding: 2px 8px;
  font-size: 12px;
  color: #5f6b7a;
  background: #f1efe8;
  border-radius: 5px;
}
</style>
