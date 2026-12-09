<template>
  <div class="activity-page">
    <!-- 顶部导航 -->
    <div class="header">
      <div class="header-left">
        <h2>秒杀系统管理后台</h2>
      </div>

      <div class="header-right">
        <el-button @click="goProductManage">
          商品管理
        </el-button>

        <el-button type="primary" @click="openAddDialog">
          <el-icon><Plus /></el-icon>
          新增活动
        </el-button>
      </div>
    </div>

    <!-- 页面主体 -->
    <div class="main-content">
      <div class="page-title">
        <h2>秒杀活动管理</h2>
        <p>创建和管理秒杀活动，配置活动时间及启停状态。</p>
      </div>

      <!-- 活动列表 -->
      <el-card shadow="never">
        <template #header>
          <div class="table-header">
            <span>活动列表</span>

            <el-button
              :icon="Refresh"
              circle
              @click="loadActivities"
            />
          </div>
        </template>

        <el-table
          v-loading="loading"
          :data="activities"
          border
          stripe
          style="width: 100%"
        >
          <el-table-column
            prop="id"
            label="活动ID"
            width="85"
            align="center"
          />

          <el-table-column
            prop="title"
            label="活动名称"
            min-width="180"
          />

          <el-table-column
            prop="startTime"
            label="开始时间"
            min-width="180"
          >
            <template #default="{ row }">
              {{ formatTime(row.startTime) }}
            </template>
          </el-table-column>

          <el-table-column
            prop="endTime"
            label="结束时间"
            min-width="180"
          >
            <template #default="{ row }">
              {{ formatTime(row.endTime) }}
            </template>
          </el-table-column>

          <!-- 管理员设置的状态 -->
          <el-table-column
            label="启停状态"
            width="110"
            align="center"
          >
            <template #default="{ row }">
              <el-tag
                :type="Number(row.status) === 1 ? 'success' : 'info'"
              >
                {{ Number(row.status) === 1 ? '已启用' : '已停用' }}
              </el-tag>
            </template>
          </el-table-column>

          <!-- 根据时间计算的动态状态 -->
          <el-table-column
            label="实际活动状态"
            width="130"
            align="center"
          >
            <template #default="{ row }">
              <el-tag :type="getActualStatusType(row.actualStatus)">
                {{ getActualStatusText(row.actualStatus) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column
            prop="createdAt"
            label="创建时间"
            min-width="180"
          >
            <template #default="{ row }">
              {{ formatTime(row.createdAt) }}
            </template>
          </el-table-column>

          <!-- 操作 -->
<el-table-column
  label="操作"
  width="280"
  fixed="right"
  align="center"
>
  <template #default="{ row }">
    <!-- 管理活动商品 -->
    <el-button
      type="success"
      link
      @click="goActivityProducts(row)"
    >
      管理商品
    </el-button>

    <!-- 编辑活动 -->
    <el-button
      type="primary"
      link
      @click="openEditDialog(row)"
    >
      编辑
    </el-button>

    <!-- 启用 / 停用 -->
    <el-button
      :type="Number(row.status) === 1 ? 'warning' : 'success'"
      link
      @click="toggleStatus(row)"
    >
      {{ Number(row.status) === 1 ? '停用' : '启用' }}
    </el-button>
  </template>
</el-table-column>

          <template #empty>
            <el-empty description="暂无秒杀活动" />
          </template>
        </el-table>
      </el-card>
    </div>

    <!-- 新增 / 编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑秒杀活动' : '新增秒杀活动'"
      width="520px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item
          label="活动名称"
          prop="title"
        >
          <el-input
            v-model="form.title"
            placeholder="请输入活动名称"
            maxlength="100"
            show-word-limit
          />
        </el-form-item>

        <el-form-item
          label="开始时间"
          prop="startTime"
        >
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="选择开始时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item
          label="结束时间"
          prop="endTime"
        >
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="选择结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DDTHH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="活动状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="dialogVisible = false">
          取消
        </el-button>

        <el-button
          type="primary"
          :loading="submitting"
          @click="submitForm"
        >
          保存
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus,
  Refresh
} from '@element-plus/icons-vue'

import {
  getActivities,
  addActivity,
  updateActivity
} from '../api/activity'

const router = useRouter()

// 活动列表
const activities = ref([])

// 加载状态
const loading = ref(false)

// 弹窗状态
const dialogVisible = ref(false)

// 是否为编辑模式
const isEdit = ref(false)

// 提交状态
const submitting = ref(false)

// 表单引用
const formRef = ref(null)

// 表单数据
const form = reactive({
  id: null,
  title: '',
  startTime: '',
  endTime: '',
  status: 1
})

// 表单验证规则
const rules = {
  title: [
    {
      required: true,
      message: '请输入活动名称',
      trigger: 'blur'
    }
  ],
  startTime: [
    {
      required: true,
      message: '请选择开始时间',
      trigger: 'change'
    }
  ],
  endTime: [
    {
      required: true,
      message: '请选择结束时间',
      trigger: 'change'
    }
  ]
}

/**
 * 加载活动列表
 */
const loadActivities = async () => {
  loading.value = true

  try {
    const res = await getActivities()

    if (res.code === 200) {
      activities.value = res.data || []
    } else {
      ElMessage.error(res.message || '活动列表加载失败')
    }
  } catch (error) {
    console.error('加载活动失败：', error)
    ElMessage.error('活动列表加载失败')
  } finally {
    loading.value = false
  }
}

/**
 * 格式化时间
 */
const formatTime = (time) => {
  if (!time) {
    return '-'
  }

  return String(time).replace('T', ' ')
}

/**
 * 实际活动状态文字
 */
const getActualStatusText = (status) => {
  const statusMap = {
    0: '已停用',
    1: '未开始',
    2: '进行中',
    3: '已结束',
    4: '时间配置异常'
  }

  return statusMap[status] ?? '未知状态'
}

/**
 * 实际活动状态标签颜色
 */
const getActualStatusType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'warning',
    2: 'success',
    3: 'info',
    4: 'danger'
  }

  return typeMap[status] ?? 'info'
}

/**
 * 打开新增弹窗
 */
const openAddDialog = () => {
  isEdit.value = false

  Object.assign(form, {
    id: null,
    title: '',
    startTime: '',
    endTime: '',
    status: 1
  })

  dialogVisible.value = true
}

/**
 * 打开编辑弹窗
 */
const openEditDialog = (row) => {
  isEdit.value = true

  Object.assign(form, {
    id: row.id,
    title: row.title,
    startTime: row.startTime
      ? String(row.startTime).replace(' ', 'T')
      : '',
    endTime: row.endTime
      ? String(row.endTime).replace(' ', 'T')
      : '',
    status: Number(row.status)
  })

  dialogVisible.value = true
}

/**
 * 检查活动时间
 */
const validateActivityTime = () => {
  if (!form.startTime || !form.endTime) {
    ElMessage.warning('请选择活动开始和结束时间')
    return false
  }

  const start = new Date(form.startTime).getTime()
  const end = new Date(form.endTime).getTime()

  if (Number.isNaN(start) || Number.isNaN(end)) {
    ElMessage.warning('活动时间格式不正确')
    return false
  }

  if (end <= start) {
    ElMessage.warning('结束时间必须晚于开始时间')
    return false
  }

  return true
}

/**
 * 提交新增或编辑
 */
const submitForm = async () => {
  if (!formRef.value) {
    return
  }

  try {
    await formRef.value.validate()

    if (!validateActivityTime()) {
      return
    }

    submitting.value = true

    const data = {
      title: form.title.trim(),
      startTime: form.startTime,
      endTime: form.endTime,
      status: Number(form.status)
    }

    let res

    if (isEdit.value) {
      res = await updateActivity(form.id, data)
    } else {
      res = await addActivity(data)
    }

    if (res.code === 200) {
      ElMessage.success(
        isEdit.value ? '活动修改成功' : '活动新增成功'
      )

      dialogVisible.value = false

      await loadActivities()
    } else {
      ElMessage.error(res.message || '保存失败')
    }

  } catch (error) {
    if (error !== false) {
      console.error('保存活动失败：', error)
      ElMessage.error('保存失败，请检查后端接口')
    }
  } finally {
    submitting.value = false
  }
}

/**
 * 启用 / 停用活动
 */
const toggleStatus = async (row) => {
  const newStatus = Number(row.status) === 1 ? 0 : 1

  const actionText = newStatus === 1 ? '启用' : '停用'

  try {
    await ElMessageBox.confirm(
      `确定要${actionText}活动「${row.title}」吗？`,
      '操作确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const data = {
      title: row.title,
      startTime: row.startTime,
      endTime: row.endTime,
      status: newStatus
    }

    const res = await updateActivity(row.id, data)

    if (res.code === 200) {
      ElMessage.success(`活动${actionText}成功`)
      await loadActivities()
    } else {
      ElMessage.error(res.message || `${actionText}失败`)
    }

  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      console.error('活动状态修改失败：', error)
      ElMessage.error('活动状态修改失败')
    }
  }
}

/**
 * 管理当前活动的商品
 */
const goActivityProducts = (row) => {
  router.push(`/admin/activities/${row.id}/products`)
}

/**
 * 返回商品管理
 */
const goProductManage = () => {
  router.push('/admin/products')
}

// 页面初始化
onMounted(() => {
  loadActivities()
})
</script>

<style scoped>
.activity-page {
  min-height: 100vh;
  background: #f5f7fa;
}

.header {
  height: 64px;
  padding: 0 35px;
  background: #ffffff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.header-left h2 {
  margin: 0;
  color: #409eff;
  font-size: 22px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.main-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 35px 25px;
}

.page-title {
  margin-bottom: 25px;
}

.page-title h2 {
  margin: 0 0 10px;
  color: #303133;
  font-size: 25px;
}

.page-title p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.table-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: bold;
}

:deep(.el-table) {
  font-size: 13px;
}

@media screen and (max-width: 768px) {
  .header {
    height: auto;
    min-height: 64px;
    padding: 12px 15px;
    flex-wrap: wrap;
    gap: 12px;
  }

  .main-content {
    padding: 20px 12px;
  }
}
</style>