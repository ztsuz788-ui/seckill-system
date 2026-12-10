<template>
  <div class="page-container">
    <header class="header">
      <div class="logo" @click="goBack">秒杀系统</div>

      <div class="user-info">
        <span>欢迎，{{ nickname || username }}</span>
        <el-button type="danger" plain size="small" @click="handleLogout">
          退出登录
        </el-button>
      </div>
    </header>

    <main class="main-content">
      <el-button @click="goBack" class="back-button">
        返回商品中心
      </el-button>

      <!-- 商品详情 -->
      <div v-loading="loading" class="detail-container">
        <el-empty
          v-if="!loading && !product"
          description="商品不存在或查询失败"
        />

        <el-card v-if="product" class="detail-card">
          <div class="product-image">
            <img
              v-if="product.image"
              :src="getImageUrl(product.image)"
              alt="商品图片"
            />

            <el-icon v-else :size="72">
              <Goods />
            </el-icon>
          </div>

          <div class="product-info">
            <h2>{{ product.name }}</h2>

            <p class="description">
              {{ product.description || '暂无商品描述' }}
            </p>

            <div class="price">
              ¥{{ product.originalPrice }}
            </div>

            <el-divider />

            <div class="info-row">
              <span>商品编号</span>
              <span>{{ product.id }}</span>
            </div>

            <div class="info-row">
              <span>商品总库存</span>
              <span>{{ product.totalStock }}</span>
            </div>

            <div class="info-row">
              <span>当前可用库存</span>
              <span>{{ product.availableStock }}</span>
            </div>

            <div class="info-row">
              <span>商品状态</span>
              <el-tag :type="Number(product.status) === 1 ? 'success' : 'info'">
                {{ Number(product.status) === 1 ? '上架' : '下架' }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </div>

      <!-- 秒杀活动 -->
      <div v-if="product" class="activity-section">
        <h2>秒杀活动</h2>

        <div v-loading="activityLoading || orderLoading">
          <el-empty
            v-if="!activityLoading && activities.length === 0"
            description="该商品暂未参加秒杀活动"
          />

          <el-card
            v-for="item in activities"
            :key="item.activityProductId"
            class="activity-card"
            shadow="hover"
          >
            <h3>{{ item.title }}</h3>

            <div class="activity-price">
              秒杀价格：¥{{ item.seckillPrice }}
            </div>

            <div class="info-row">
              <span>活动开始时间</span>
              <span>{{ formatTime(item.startTime) }}</span>
            </div>

            <div class="info-row">
              <span>活动结束时间</span>
              <span>{{ formatTime(item.endTime) }}</span>
            </div>

            <div class="info-row">
              <span>活动状态</span>
              <el-tag :type="getActivityStatus(item).type">
                {{ getActivityStatus(item).text }}
              </el-tag>
            </div>

            <div class="info-row">
              <span>活动总库存</span>
              <span>{{ item.totalStock }}</span>
            </div>

            <div class="info-row">
              <span>活动可用库存</span>
              <span>{{ item.availableStock }}</span>
            </div>

            <div class="info-row">
              <span>活动商品 ID</span>
              <span>{{ item.activityProductId }}</span>
            </div>

            <!-- 秒杀按钮 -->
            <el-button
              type="primary"
              class="seckill-button"
              :disabled="
                orderLoading ||
                !canSeckill(item) ||
                seckillLoadingId !== null ||
                processingActivityProductId !== null
              "
              :loading="
                seckillLoadingId === item.activityProductId ||
                processingActivityProductId === item.activityProductId
              "
              @click="handleSeckill(item)"
            >
              {{ getSeckillButtonText(item) }}
            </el-button>

            <!-- 已参与提示 -->
            <el-alert
              v-if="hasPurchased(item)"
              class="processing-alert"
              title="你已参与过该商品的秒杀，请前往订单中心查看订单详情。"

              type="success"
              show-icon
              :closable="false"
            />

            <!-- 当前活动的处理状态 -->
            <el-alert
              v-if="processingActivityProductId === item.activityProductId"
              class="processing-alert"
              title="秒杀请求已提交，正在等待系统处理"
              description="系统正在处理 RabbitMQ 消息，请不要重复提交。"
              type="info"
              show-icon
              :closable="false"
            />
          </el-card>
        </div>
      </div>
    </main>

    <!-- 秒杀最终结果弹窗 -->
    <el-dialog
      v-model="resultDialogVisible"
      title="秒杀处理结果"
      width="420px"
      :close-on-click-modal="false"
    >
      <div class="result-content">
        <el-result
          :icon="resultInfo.type"
          :title="resultInfo.title"
          :sub-title="resultInfo.message"
        >
          <template #extra>
            <div v-if="resultInfo.orderNo" class="order-number">
              订单编号：{{ resultInfo.orderNo }}
            </div>

            <el-button
              v-if="resultInfo.type === 'success'"
              type="primary"
              @click="goToOrders"
            >
              查看我的订单
            </el-button>

            <el-button
              v-else
              @click="resultDialogVisible = false"
            >
              知道了
            </el-button>
          </template>
        </el-result>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Goods } from '@element-plus/icons-vue'

import { getProductById } from '../api/product'
import { getActivityProducts } from '../api/activityProduct'
import { getActivityById } from '../api/activity'

import {
  submitAsyncSeckillOrder,
  getMessageStatus,
  getMyOrders
} from '../api/order'

// 路由
const route = useRoute()
const router = useRouter()

// 商品信息
const product = ref(null)
const loading = ref(false)

// 秒杀活动信息
const activities = ref([])
const activityLoading = ref(false)

// 当前用户已经参与过的活动商品 ID
const purchasedActivityProductIds = ref(new Set())
const orderLoading = ref(false)

// 当前正在提交秒杀请求的活动商品 ID
const seckillLoadingId = ref(null)

// 当前正在等待 MQ 处理的活动商品 ID
const processingActivityProductId = ref(null)

// 秒杀结果弹窗
const resultDialogVisible = ref(false)

const resultInfo = ref({
  type: 'info',
  title: '',
  message: '',
  orderNo: ''
})

// 登录用户信息
const username = localStorage.getItem('username') || ''
const nickname = localStorage.getItem('nickname') || ''

// 轮询配置：每隔 2 秒查询一次，最多查询 60 次
const POLL_INTERVAL = 2000
const MAX_POLL_COUNT = 60

// 记录当前轮询任务
let pollingTimer = null
let pollingStopped = false

// 查询商品详情
const loadProduct = async () => {
  loading.value = true

  try {
    const res = await getProductById(route.params.id)

    if (res.code === 200) {
      product.value = res.data
    } else {
      ElMessage.error(res.message || '获取商品详情失败')
    }
  } catch (error) {
    ElMessage.error(
      error.response?.data?.message || '获取商品详情失败'
    )
  } finally {
    loading.value = false
  }
}

// 查询当前商品关联的秒杀活动
const loadActivities = async () => {
  activityLoading.value = true

  try {
    const res = await getActivityProducts()

    if (res.code !== 200) {
      ElMessage.error(res.message || '获取活动商品失败')
      return
    }

    const productId = Number(route.params.id)

    const matchedProducts = (res.data || []).filter(
      item => Number(item.productId) === productId
    )

    if (matchedProducts.length === 0) {
      activities.value = []
      return
    }

    const activityIds = [
      ...new Set(matchedProducts.map(item => item.activityId))
    ]

    const activityResults = await Promise.all(
      activityIds.map(id => getActivityById(id))
    )

    activities.value = matchedProducts
      .map(item => {
        const index = activityIds.findIndex(
          id => Number(id) === Number(item.activityId)
        )

        const activityRes = activityResults[index]

        if (!activityRes || activityRes.code !== 200) {
          return null
        }

        return {
          ...activityRes.data,
          activityProductId: item.id,
          seckillPrice: item.seckillPrice,
          totalStock: item.totalStock,
          availableStock: item.availableStock
        }
      })
      .filter(Boolean)

  } catch (error) {
    console.error('获取秒杀活动失败：', error)
    ElMessage.error('获取秒杀活动失败')
  } finally {
    activityLoading.value = false
  }
}

// 查询当前用户的订单，判断是否已经参与过秒杀
const loadMyOrders = async () => {
  const token = localStorage.getItem('token')

  if (!token) {
    purchasedActivityProductIds.value = new Set()
    return
  }

  orderLoading.value = true

  try {
    const res = await getMyOrders()

    if (res.code !== 200 || !Array.isArray(res.data)) {
      console.warn('获取我的订单失败，暂时无法判断参与状态')
      return
    }

    const ids = res.data
      .map(order => Number(order.activityProductId))
      .filter(id => Number.isFinite(id) && id > 0)

    purchasedActivityProductIds.value = new Set(ids)

  } catch (error) {
    console.error('查询我的订单失败：', error)
  } finally {
    orderLoading.value = false
  }
}

// 判断是否已经参与当前活动商品
const hasPurchased = (item) => {
  return purchasedActivityProductIds.value.has(
    Number(item.activityProductId)
  )
}

// 判断活动状态
const getActivityStatus = (item) => {
  switch (Number(item.actualStatus)) {
    case 0:
      return {
        text: '已停用',
        type: 'info'
      }

    case 1:
      return {
        text: '未开始',
        type: 'warning'
      }

    case 2:
      return {
        text: '进行中',
        type: 'success'
      }

    case 3:
      return {
        text: '已结束',
        type: 'info'
      }

    case 4:
      return {
        text: '配置异常',
        type: 'danger'
      }

    default:
      return {
        text: '未知状态',
        type: 'info'
      }
  }
}

// 判断当前活动是否允许秒杀
const canSeckill = (item) => {
  if (hasPurchased(item)) {
    return false
  }

  if (!product.value || Number(product.value.status) !== 1) {
    return false
  }

  if (Number(item.actualStatus) !== 2) {
    return false
  }

  if (Number(item.availableStock) <= 0) {
    return false
  }

  return true
}

// 根据商品和活动状态显示按钮文字
const getSeckillButtonText = (item) => {
  if (processingActivityProductId.value === item.activityProductId) {
    return '正在处理中...'
  }

  if (hasPurchased(item)) {
    return '已参与秒杀'
  }

  if (!product.value || Number(product.value.status) !== 1) {
    return '商品已下架'
  }

  switch (Number(item.actualStatus)) {
    case 0:
      return '活动已停用'

    case 1:
      return '活动未开始'

    case 2:
      return Number(item.availableStock) <= 0
        ? '已售罄'
        : '立即秒杀'

    case 3:
      return '活动已结束'

    case 4:
      return '活动配置异常'

    default:
      return '暂不可参与'
  }
}

// 等待指定时间
const sleep = (ms) => {
  return new Promise(resolve => {
    pollingTimer = setTimeout(resolve, ms)
  })
}

// 查询一次异步秒杀处理结果
const querySeckillResult = async (messageId) => {
  return await getMessageStatus(messageId)
}

// 显示秒杀成功
const showSeckillSuccess = (data) => {
  resultInfo.value = {
    type: 'success',
    title: '秒杀成功！',
    message: '订单已成功创建，请前往订单中心查看订单。',
    orderNo: ''
  }

  resultDialogVisible.value = true

  ElMessage.success('秒杀成功，订单已创建')

  // 更新本地已参与状态
  const activityProductId = Number(
    localStorage.getItem('lastSeckillActivityProductId')
  )

  if (activityProductId > 0) {
    purchasedActivityProductIds.value.add(activityProductId)
  }

  clearPendingSeckill()
}

// 显示秒杀失败
const showSeckillFailure = (data) => {
  resultInfo.value = {
    type: 'error',
    title: '秒杀失败',
    message: data.failureReason || '本次秒杀未能成功，请稍后再试。',
    orderNo: ''
  }

  resultDialogVisible.value = true

  clearPendingSeckill()
}

// 显示系统异常，等待人工核查
const showManualReview = (data) => {
  resultInfo.value = {
    type: 'warning',
    title: '系统异常，等待核查',
    message: data.failureReason ||
      '本次请求遇到系统异常，已记录并等待人工核查，请暂时不要重复提交。',
    orderNo: ''
  }

  resultDialogVisible.value = true

  clearPendingSeckill()
}

// 清除本地处理中记录
const clearPendingSeckill = () => {
  localStorage.removeItem('lastSeckillMessageId')
  localStorage.removeItem('lastSeckillActivityProductId')

  processingActivityProductId.value = null
}

// 轮询 MQ 处理结果
const pollSeckillResult = async (messageId, activityProductId) => {
  if (processingActivityProductId.value !== null) {
    return
  }

  pollingStopped = false
  processingActivityProductId.value = Number(activityProductId)

  let pollCount = 0

  while (pollCount < MAX_POLL_COUNT && !pollingStopped) {
    try {
      const res = await querySeckillResult(messageId)

      if (pollingStopped) {
        return
      }

      if (res.code !== 200 || !res.data) {
        throw new Error(res.message || '查询消息状态失败')
      }

      const data = res.data
      const status = Number(data.status)

      if (status === 1) {
        showSeckillSuccess(data)
        return
      }

      if (status === 2) {
        showSeckillFailure(data)
        return
      }

      if (status === 3) {
        showManualReview(data)
        return
      }

      if (status !== 0) {
        console.warn('未知消息状态：', data.status)
      }

    } catch (error) {
      console.warn('查询秒杀结果暂时失败：', error)
    }

    pollCount++

    if (pollCount < MAX_POLL_COUNT && !pollingStopped) {
      await sleep(POLL_INTERVAL)
    }
  }

  if (!pollingStopped) {
    resultInfo.value = {
      type: 'warning',
      title: '处理时间较长',
      message: '暂时没有获取到最终结果。请稍后重新进入商品详情查询，不要重复提交本次秒杀。',
      orderNo: ''
    }

    resultDialogVisible.value = true
  }
}

// 提交异步秒杀请求
const handleSeckill = async (item) => {
  if (!canSeckill(item)) {
    ElMessage.warning('当前活动暂不可参与')
    return
  }

  const token = localStorage.getItem('token')

  if (!token) {
    ElMessage.warning('请先登录后再参与秒杀')
    router.push('/login')
    return
  }

  if (
    seckillLoadingId.value !== null ||
    processingActivityProductId.value !== null
  ) {
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定参与「${item.title}」秒杀活动吗？`,
      '确认参与秒杀',
      {
        confirmButtonText: '确认秒杀',
        cancelButtonText: '再想想',
        type: 'warning'
      }
    )

    seckillLoadingId.value = item.activityProductId

    const res = await submitAsyncSeckillOrder(
      item.activityProductId
    )

    if (res.code !== 200) {
      ElMessage.error(res.message || '秒杀请求提交失败')
      return
    }

    const messageId = res.data

    if (!messageId) {
      ElMessage.warning('请求已返回，但未获取到消息编号')
      return
    }

    localStorage.setItem('lastSeckillMessageId', messageId)

    localStorage.setItem(
      'lastSeckillActivityProductId',
      String(item.activityProductId)
    )

    ElMessage.info('秒杀请求已提交，正在等待处理结果...')

    await pollSeckillResult(
      messageId,
      item.activityProductId
    )

  } catch (error) {
    if (error === 'cancel' || error === 'close') {
      return
    }

    ElMessage.error(
      error.response?.data?.message || '秒杀请求提交失败，请稍后重试'
    )
  } finally {
    seckillLoadingId.value = null
  }
}

// 页面刷新后恢复查询
const resumePendingSeckill = () => {
  const messageId = localStorage.getItem('lastSeckillMessageId')

  const activityProductId = localStorage.getItem(
    'lastSeckillActivityProductId'
  )

  if (!messageId || !activityProductId) {
    return
  }

  ElMessage.info('检测到尚未完成的秒杀请求，正在恢复查询...')

  pollSeckillResult(messageId, activityProductId)
}

// 格式化时间
const formatTime = (time) => {
  if (!time) {
    return '-'
  }

  return String(time).replace('T', ' ')
}

// 图片地址
const getImageUrl = (image) => {
  if (!image) {
    return ''
  }

  const imageUrl = String(image).trim()

  if (/^https?:\/\//i.test(imageUrl)) {
    if (import.meta.env.PROD) {
      return imageUrl.replace(
        /^https?:\/\/localhost:8080/i,
        ''
      )
    }

    return imageUrl
  }

  if (import.meta.env.DEV) {
    return `http://localhost:8080${imageUrl.startsWith('/') ? imageUrl : `/${imageUrl}`}`
  }

  return imageUrl.startsWith('/') ? imageUrl : `/${imageUrl}`
}

// 返回商品中心
const goBack = () => {
  router.push('/products')
}

// 前往订单中心
const goToOrders = () => {
  resultDialogVisible.value = false
  router.push('/orders')
}

// 退出登录
const handleLogout = () => {
  pollingStopped = true

  if (pollingTimer) {
    clearTimeout(pollingTimer)
    pollingTimer = null
  }

  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  localStorage.removeItem('username')
  localStorage.removeItem('nickname')

  ElMessage.success('已退出登录')
  router.push('/login')
}

// 页面加载
onMounted(async () => {
  await loadProduct()

  if (product.value) {
    await loadActivities()
  }

  await loadMyOrders()

  // 页面加载后恢复尚未完成的秒杀结果查询
  resumePendingSeckill()
})

// 离开页面时停止当前轮询
onBeforeUnmount(() => {
  pollingStopped = true

  if (pollingTimer) {
    clearTimeout(pollingTimer)
    pollingTimer = null
  }
})
</script>

<style scoped>
.page-container {
  min-height: 100vh;
  background: #f5f7fa;
}

.header {
  height: 64px;
  padding: 0 8%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.logo {
  font-size: 22px;
  font-weight: bold;
  color: #409eff;
  cursor: pointer;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 18px;
  color: #606266;
}

.main-content {
  max-width: 1000px;
  margin: 0 auto;
  padding: 35px 20px;
}

.back-button {
  margin-bottom: 20px;
}

.detail-card {
  border-radius: 12px;
}

.product-image {
  height: 220px;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #f0f5ff;
  color: #409eff;
  border-radius: 8px;
  overflow: hidden;
}

.product-image img {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.product-info {
  padding: 20px 5px;
}

.product-info h2 {
  font-size: 26px;
  color: #303133;
  margin-bottom: 15px;
}

.description {
  color: #909399;
  line-height: 1.8;
}

.price {
  margin-top: 20px;
  color: #f56c6c;
  font-size: 30px;
  font-weight: bold;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 0;
  color: #606266;
  border-bottom: 1px solid #ebeef5;
}

.activity-section {
  margin-top: 30px;
}

.activity-section > h2 {
  margin-bottom: 20px;
  color: #303133;
  font-size: 24px;
}

.activity-card {
  margin-bottom: 20px;
  border-radius: 10px;
}

.activity-card h3 {
  font-size: 20px;
  margin-bottom: 20px;
  color: #303133;
}

.activity-price {
  color: #f56c6c;
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 15px;
}

.seckill-button {
  width: 100%;
  margin-top: 20px;
}

.processing-alert {
  margin-top: 15px;
}

.result-content {
  padding: 5px 0;
}

.order-number {
  margin-bottom: 18px;
  color: #606266;
  font-size: 14px;
  word-break: break-all;
}
</style>