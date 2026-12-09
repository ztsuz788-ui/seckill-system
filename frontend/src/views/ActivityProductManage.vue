<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h2>活动商品管理</h2>
        <p v-if="activity">
          当前活动：{{ activity.title }}
        </p>
      </div>

      <div class="header-actions">
        <el-button @click="goBack">
          返回活动列表
        </el-button>

        <el-button
          type="primary"
          @click="openAddDialog"
          :disabled="!canAddProduct"
        >
          添加商品
        </el-button>
      </div>
    </div>

    <!-- 活动信息 -->
    <el-card class="activity-card" v-if="activity">
      <template #header>
        <span>活动信息</span>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="活动名称">
          {{ activity.title }}
        </el-descriptions-item>

        <el-descriptions-item label="活动ID">
          {{ activity.id }}
        </el-descriptions-item>

        <el-descriptions-item label="开始时间">
          {{ formatTime(activity.startTime) }}
        </el-descriptions-item>

        <el-descriptions-item label="结束时间">
          {{ formatTime(activity.endTime) }}
        </el-descriptions-item>

        <el-descriptions-item label="活动状态">
          <el-tag :type="getActivityStatusType(activity)">
            {{ getActivityStatusText(activity) }}
          </el-tag>
        </el-descriptions-item>

        <el-descriptions-item label="管理员设置">
          <el-tag
            :type="Number(activity.status) === 1 ? 'success' : 'info'"
          >
            {{ Number(activity.status) === 1 ? '已启用' : '已停用' }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 已关联商品 -->
    <el-card class="product-card">
      <template #header>
        <div class="card-header">
          <span>已关联商品</span>

          <el-button
            size="small"
            @click="loadActivityProducts"
          >
            刷新
          </el-button>
        </div>
      </template>

      <el-table
        :data="activityProducts"
        v-loading="loading"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column
          prop="id"
          label="关联ID"
          width="90"
          align="center"
        />

        <el-table-column
          prop="productId"
          label="商品ID"
          width="90"
          align="center"
        />

        <el-table-column
          prop="productName"
          label="商品名称"
          min-width="160"
        />

        <el-table-column
          label="商品原价"
          width="120"
          align="center"
        >
          <template #default="{ row }">
            ¥{{ row.productPrice }}
          </template>
        </el-table-column>

        <el-table-column
          label="秒杀价格"
          width="120"
          align="center"
        >
          <template #default="{ row }">
            <span class="price">
              ¥{{ row.seckillPrice }}
            </span>
          </template>
        </el-table-column>

        <el-table-column
          prop="totalStock"
          label="活动总库存"
          width="120"
          align="center"
        />

        <el-table-column
          prop="availableStock"
          label="活动可用库存"
          width="130"
          align="center"
        />

        <el-table-column
          label="操作"
          width="180"
          fixed="right"
          align="center"
        >
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              :disabled="!canEditProduct"
              @click="handleEdit(row)"
            >
              编辑
            </el-button>

            <el-button
              type="danger"
              link
              @click="handleRemove(row)"
            >
              解除关联
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-empty
        v-if="!loading && activityProducts.length === 0"
        description="当前活动还没有关联商品"
      />
    </el-card>

    <!-- 添加商品弹窗 -->
    <el-dialog
      v-model="addDialogVisible"
      title="添加活动商品"
      width="550px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="110px"
      >
        <el-form-item label="选择商品" prop="productId">
          <el-select
            v-model="form.productId"
            placeholder="请选择商品"
            style="width: 100%"
            filterable
          >
            <el-option
              v-for="product in availableProducts"
              :key="product.id"
              :label="`${product.name}（原价：¥${getProductPrice(product)}）`"
              :value="product.id"
            />
          </el-select>
        </el-form-item>

        <el-form-item label="秒杀价格" prop="seckillPrice">
          <el-input-number
            v-model="form.seckillPrice"
            :min="0.01"
            :precision="2"
            :step="1"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="活动库存" prop="totalStock">
          <el-input-number
            v-model="form.totalStock"
            :min="1"
            :precision="0"
            :step="1"
            style="width: 100%"
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <el-button @click="addDialogVisible = false">
          取消
        </el-button>

        <el-button
          type="primary"
          :loading="submitting"
          @click="submitAdd"
        >
          确认添加
        </el-button>
      </template>
    </el-dialog>

    <!-- 编辑商品弹窗 -->
    <el-dialog
      v-model="editDialogVisible"
      title="编辑活动商品"
      width="500px"
      destroy-on-close
    >
      <el-form
        ref="editFormRef"
        :model="editForm"
        :rules="editRules"
        label-width="110px"
      >
        <el-form-item label="商品名称">
          <el-input
            :model-value="editForm.productName"
            disabled
          />
        </el-form-item>

        <el-form-item label="商品原价">
          <el-input
            :model-value="`¥${editForm.productPrice}`"
            disabled
          />
        </el-form-item>

        <el-form-item label="秒杀价格" prop="seckillPrice">
          <el-input-number
            v-model="editForm.seckillPrice"
            :min="0.01"
            :precision="2"
            :step="1"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="活动总库存">
          <el-input
            :model-value="String(editForm.totalStock)"
            disabled
          />
        </el-form-item>

        <el-form-item label="活动可用库存">
          <el-input
            :model-value="String(editForm.availableStock)"
            disabled
          />
        </el-form-item>

        <el-alert
          title="本次仅修改秒杀价格，不会修改任何库存数据。"
          type="info"
          :closable="false"
          show-icon
        />
      </el-form>

      <template #footer>
        <el-button @click="editDialogVisible = false">
          取消
        </el-button>

        <el-button
          type="primary"
          :loading="editSubmitting"
          @click="submitEdit"
        >
          保存修改
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import {
  getActivityProducts,
  addActivityProduct,
  updateActivityProductPrice
} from '../api/activityProduct'

import {
  getActivityById
} from '../api/activity'

import {
  getProducts
} from '../api/product'

const route = useRoute()
const router = useRouter()

// 当前活动ID
const activityId = Number(route.params.id)

// 页面数据
const activity = ref(null)
const activityProducts = ref([])
const products = ref([])

// 加载状态
const loading = ref(false)
const submitting = ref(false)
const editSubmitting = ref(false)

// 添加弹窗
const addDialogVisible = ref(false)
const formRef = ref(null)

// 添加商品表单
const form = ref({
  productId: null,
  seckillPrice: 0,
  totalStock: 1
})

// 编辑弹窗
const editDialogVisible = ref(false)
const editFormRef = ref(null)

// 编辑商品表单
const editForm = ref({
  id: null,
  productName: '',
  productPrice: 0,
  seckillPrice: 0,
  totalStock: 0,
  availableStock: 0
})

// 添加表单验证
const rules = {
  productId: [
    {
      required: true,
      message: '请选择商品',
      trigger: 'change'
    }
  ],
  seckillPrice: [
    {
      required: true,
      message: '请输入秒杀价格',
      trigger: 'blur'
    }
  ],
  totalStock: [
    {
      required: true,
      message: '请输入活动库存',
      trigger: 'blur'
    }
  ]
}

// 编辑表单验证
const editRules = {
  seckillPrice: [
    {
      required: true,
      message: '请输入秒杀价格',
      trigger: 'blur'
    }
  ]
}

// 过滤已经关联的商品，只允许选择上架商品
const availableProducts = computed(() => {
  const associatedIds = activityProducts.value.map(
    item => Number(item.productId)
  )

  return products.value.filter(product => {
    return Number(product.status) === 1 &&
      !associatedIds.includes(Number(product.id))
  })
})

// 活动是否允许添加商品
// 管理员必须启用活动，且活动尚未开始
const canAddProduct = computed(() => {
  if (!activity.value) {
    return false
  }

  return Number(activity.value.status) === 1 &&
    Number(activity.value.actualStatus) === 1
})

// 活动是否允许编辑商品
// 管理员必须启用活动，且活动尚未开始
const canEditProduct = computed(() => {
  if (!activity.value) {
    return false
  }

  return Number(activity.value.status) === 1 &&
    Number(activity.value.actualStatus) === 1
})

// 获取商品价格，兼容不同字段命名
const getProductPrice = (product) => {
  return product.originalPrice ??
    product.price ??
    product.productPrice ??
    0
}

// 查询活动信息
const loadActivity = async () => {
  try {
    const res = await getActivityById(activityId)

    if (res.code === 200) {
      activity.value = res.data
    } else {
      ElMessage.error(res.message || '获取活动信息失败')
    }
  } catch (error) {
    console.error('获取活动信息失败：', error)
    ElMessage.error('获取活动信息失败')
  }
}

// 查询活动商品
const loadActivityProducts = async () => {
  loading.value = true

  try {
    const res = await getActivityProducts()

    if (res.code === 200) {
      activityProducts.value = (res.data || []).filter(
        item => Number(item.activityId) === activityId
      )
    } else {
      ElMessage.error(res.message || '获取活动商品失败')
    }
  } catch (error) {
    console.error('获取活动商品失败：', error)
    ElMessage.error('获取活动商品失败')
  } finally {
    loading.value = false
  }
}

// 查询商品列表
const loadProducts = async () => {
  try {
    const res = await getProducts()

    if (res.code === 200) {
      products.value = res.data || []
    } else {
      ElMessage.error(res.message || '获取商品列表失败')
    }
  } catch (error) {
    console.error('获取商品列表失败：', error)
    ElMessage.error('获取商品列表失败')
  }
}

// 打开添加弹窗
const openAddDialog = () => {
  if (!canAddProduct.value) {
    ElMessage.warning('只有已启用且尚未开始的活动才能添加商品')
    return
  }

  if (availableProducts.value.length === 0) {
    ElMessage.warning('没有可添加的上架商品')
    return
  }

  form.value = {
    productId: null,
    seckillPrice: 0,
    totalStock: 1
  }

  addDialogVisible.value = true
}

// 提交添加
const submitAdd = async () => {
  if (!formRef.value) {
    return
  }

  await formRef.value.validate(async (valid) => {
    if (!valid) {
      return
    }

    const selectedProduct = products.value.find(
      item => Number(item.id) === Number(form.value.productId)
    )

    if (!selectedProduct) {
      ElMessage.error('商品不存在')
      return
    }

    const productPrice = Number(getProductPrice(selectedProduct))

    if (Number(form.value.seckillPrice) <= 0) {
      ElMessage.warning('秒杀价格必须大于0')
      return
    }

    if (Number(form.value.seckillPrice) >= productPrice) {
      ElMessage.warning('秒杀价格必须低于商品原价')
      return
    }

    if (
      !Number.isInteger(Number(form.value.totalStock)) ||
      Number(form.value.totalStock) <= 0
    ) {
      ElMessage.warning('活动库存必须是正整数')
      return
    }

    submitting.value = true

    try {
      const res = await addActivityProduct({
        activityId,
        productId: form.value.productId,
        seckillPrice: form.value.seckillPrice,
        totalStock: form.value.totalStock
      })

      if (res.code === 200) {
        ElMessage.success('活动商品添加成功')
        addDialogVisible.value = false

        await loadActivityProducts()
        await loadProducts()
      } else {
        ElMessage.error(res.message || '添加活动商品失败')
      }
    } catch (error) {
      console.error('添加活动商品失败：', error)

      ElMessage.error(
        error.response?.data?.message || '添加活动商品失败'
      )
    } finally {
      submitting.value = false
    }
  })
}

// 打开编辑弹窗
const handleEdit = (row) => {
  if (!canEditProduct.value) {
    ElMessage.warning('只有已启用且尚未开始的活动才能编辑商品')
    return
  }

  editForm.value = {
    id: row.id,
    productName: row.productName,
    productPrice: Number(row.productPrice),
    seckillPrice: Number(row.seckillPrice),
    totalStock: row.totalStock,
    availableStock: row.availableStock
  }

  editDialogVisible.value = true
}

// 提交编辑
const submitEdit = async () => {
  if (!editFormRef.value) {
    return
  }

  if (!canEditProduct.value) {
    ElMessage.warning('当前活动状态不允许编辑')
    return
  }

  await editFormRef.value.validate(async (valid) => {
    if (!valid) {
      return
    }

    const price = Number(editForm.value.seckillPrice)
    const originalPrice = Number(editForm.value.productPrice)

    if (!Number.isFinite(price) || price <= 0) {
      ElMessage.warning('秒杀价格必须大于0')
      return
    }

    if (price >= originalPrice) {
      ElMessage.warning('秒杀价格必须低于商品原价')
      return
    }

    editSubmitting.value = true

    try {
      const res = await updateActivityProductPrice(
        editForm.value.id,
        editForm.value.seckillPrice
      )

      if (res.code === 200) {
        ElMessage.success('秒杀价格修改成功')

        editDialogVisible.value = false

        await loadActivityProducts()
      } else {
        ElMessage.error(res.message || '修改秒杀价格失败')
      }
    } catch (error) {
      console.error('修改秒杀价格失败：', error)

      ElMessage.error(
        error.response?.data?.message || '修改秒杀价格失败'
      )
    } finally {
      editSubmitting.value = false
    }
  })
}

// 解除关联：暂时不执行实际操作
const handleRemove = () => {
  ElMessage.info('解除关联功能正在完善，暂不执行操作')
}

// 活动状态文字
const getActivityStatusText = (row) => {
  // 管理员停用
  if (Number(row.status) !== 1) {
    return '已停用'
  }

  const status = Number(row.actualStatus)

  if (status === 1) {
    return '未开始'
  }

  if (status === 2) {
    return '进行中'
  }

  if (status === 3) {
    return '已结束'
  }

  if (status === 4) {
    return '时间配置异常'
  }

  return '未知状态'
}

// 活动状态颜色
const getActivityStatusType = (row) => {
  if (Number(row.status) !== 1) {
    return 'info'
  }

  const status = Number(row.actualStatus)

  if (status === 1) {
    return 'warning'
  }

  if (status === 2) {
    return 'success'
  }

  if (status === 3) {
    return 'danger'
  }

  if (status === 4) {
    return 'warning'
  }

  return 'info'
}

// 时间格式化
const formatTime = (time) => {
  if (!time) {
    return '-'
  }

  return String(time).replace('T', ' ')
}

// 返回活动列表
const goBack = () => {
  router.push('/admin/activities')
}

// 页面初始化
onMounted(async () => {
  if (!activityId || Number.isNaN(activityId)) {
    ElMessage.error('活动ID无效')
    return
  }

  await Promise.all([
    loadActivity(),
    loadActivityProducts(),
    loadProducts()
  ])
})
</script>

<style scoped>
.page-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0 0 8px;
  font-size: 22px;
}

.page-header p {
  margin: 0;
  color: #909399;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.activity-card {
  margin-bottom: 20px;
}

.product-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price {
  color: #f56c6c;
  font-weight: bold;
}
</style>