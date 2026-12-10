```vue
<template>
  <div class="product-page">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="header-left">
        <h2>秒杀系统</h2>
      </div>

      <div class="header-right">
        <span class="welcome">
          欢迎你，{{ username }}
        </span>

        <el-button type="primary" plain @click="viewOrders">
          我的订单
        </el-button>

        <el-button type="danger" plain @click="handleLogout">
          退出登录
        </el-button>
      </div>
    </header>

    <!-- 页面主体 -->
    <main class="main-content">
      <div class="page-title">
        <h2>商品中心</h2>
        <p>浏览当前正在销售的商品和秒杀活动</p>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading">
        <el-icon class="is-loading" :size="30">
          <Loading />
        </el-icon>
        <p>商品加载中...</p>
      </div>

      <!-- 商品为空 -->
      <el-empty
        v-else-if="products.length === 0"
        description="当前暂无上架商品"
      />

      <!-- 商品列表 -->
      <div v-else class="product-list">
        <el-card
          v-for="product in products"
          :key="product.id"
          class="product-card"
          shadow="hover"
        >
          <!-- 商品图片 -->
          <div class="product-image">
            <el-image
              v-if="product.image"
              :src="getImageUrl(product.image)"
              fit="contain"
              class="image-content"
            >
              <template #error>
                <div class="image-error">
                  <el-icon :size="48">
                    <Goods />
                  </el-icon>
                </div>
              </template>
            </el-image>

            <div v-else class="image-placeholder">
              <el-icon :size="48">
                <Goods />
              </el-icon>
            </div>
          </div>

          <!-- 商品基本信息 -->
          <div class="product-info">
            <h3 class="product-name">
              {{ product.name }}
            </h3>

            <p class="product-description">
              {{ product.description || '暂无商品描述' }}
            </p>

            <div class="product-price">
              <span class="price-label">商品原价：</span>
              <span class="price-value">
                ¥{{ product.originalPrice }}
              </span>
            </div>

            <div class="product-stock">
              可用库存：
              <span>{{ product.availableStock }}</span>
            </div>
          </div>

          <!-- 秒杀活动信息 -->
          <div
            v-if="productActivities[product.id]?.length"
            class="activity-section"
          >
            <div class="activity-title">
              秒杀活动
            </div>

            <div
              v-for="activity in productActivities[product.id]"
              :key="activity.activityProductId"
              class="activity-item"
            >
              <div class="activity-name">
                {{ activity.title }}
              </div>

              <div class="activity-price">
                秒杀价：
                <span>¥{{ activity.seckillPrice }}</span>
              </div>

              <div class="activity-status">
                <span>活动状态：</span>

                <el-tag
                  :type="getActivityStatusType(activity.actualStatus)"
                  size="small"
                >
                  {{ getActivityStatusText(activity.actualStatus) }}
                </el-tag>
              </div>

              <div class="activity-time">
                <div>
                  开始时间：{{ formatTime(activity.startTime) }}
                </div>

                <div>
                  结束时间：{{ formatTime(activity.endTime) }}
                </div>
              </div>

              <div class="activity-stock">
                活动库存：
                {{ activity.availableStock ?? 0 }}
                /
                {{ activity.totalStock ?? 0 }}
              </div>
            </div>
          </div>

          <div v-else class="no-activity">
            暂无秒杀活动
          </div>

          <!-- 查看详情 -->
          <div class="card-footer">
            <el-button
              type="primary"
              class="detail-button"
              @click="viewDetail(product.id)"
            >
              查看详情
            </el-button>
          </div>
        </el-card>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import {
  Goods,
  Loading
} from '@element-plus/icons-vue'

import { getAvailableProducts } from '../api/product'

import {
  getActivityProducts
} from '../api/activityProduct'

import {
  getActivityById
} from '../api/activity'

const router = useRouter()

// 商品列表
const products = ref([])

// 商品关联的秒杀活动
const productActivities = ref({})

// 加载状态
const loading = ref(false)

// 当前登录用户
const username =
  localStorage.getItem('nickname') ||
  localStorage.getItem('username') ||
  '用户'


/**
 * 图片地址处理
 *
 * 本地开发：
 * http://localhost:8080/uploads/xxx.webp
 *
 * 云端生产：
 * /uploads/xxx.webp
 *
 * 生产环境使用相对路径，由当前网站域名提供图片。
 */
const getImageUrl = (image) => {
  if (!image) {
    return ''
  }

  const imageUrl = String(image).trim()

  if (!imageUrl) {
    return ''
  }

  // 如果数据库保存的是 localhost 完整地址
  // 提取图片路径，避免手机访问自己的 localhost
  const localhostPattern = /^https?:\/\/localhost:8080(\/.*)?$/i

  const localhostMatch = imageUrl.match(localhostPattern)

  if (localhostMatch) {
    const imagePath = localhostMatch[1] || ''

    // 生产环境：使用当前网站域名
    if (import.meta.env.PROD) {
      return imagePath || '/'
    }

    // 本地开发环境：使用本地后端
    return `http://localhost:8080${imagePath}`
  }

  // 已经是其他完整 URL，保持原样
  if (/^https?:\/\//i.test(imageUrl)) {
    return imageUrl
  }

  // 相对路径
  const normalizedPath = imageUrl.startsWith('/')
    ? imageUrl
    : `/${imageUrl}`

  // 本地开发环境需要访问本地后端
  if (import.meta.env.DEV) {
    return `http://localhost:8080${normalizedPath}`
  }

  // 云端生产环境使用相对路径
  return normalizedPath
}


/**
 * 加载用户端商品
 *
 * 只查询上架商品
 */
const loadProducts = async () => {
  loading.value = true

  try {
    const res = await getAvailableProducts()

    if (res.code === 200) {
      products.value = res.data || []
    } else {
      ElMessage.error(res.message || '商品加载失败')
    }
  } catch (error) {
    console.error('加载商品失败：', error)
    ElMessage.error('商品加载失败，请检查网络或登录状态')
  } finally {
    loading.value = false
  }
}


/**
 * 加载商品关联的秒杀活动
 */
const loadProductActivities = async () => {
  try {
    const res = await getActivityProducts()

    if (res.code !== 200 || !Array.isArray(res.data)) {
      console.error('活动商品关联数据格式异常：', res)
      return
    }

    const activityProducts = res.data

    // 提取活动ID并去重
    const activityIds = [
      ...new Set(
        activityProducts
          .map(item => item.activityId)
          .filter(id => id !== null && id !== undefined)
      )
    ]

    // 查询活动详情
    const activityResults = await Promise.all(
      activityIds.map(async id => {
        try {
          const activityRes = await getActivityById(id)

          if (activityRes.code === 200 && activityRes.data) {
            return {
              id,
              ...activityRes.data
            }
          }

          return null
        } catch (error) {
          console.error(`查询活动 ${id} 失败：`, error)
          return null
        }
      })
    )

    // 建立活动ID映射
    const activityMap = {}

    activityResults.forEach(activity => {
      if (activity) {
        activityMap[activity.id] = activity
      }
    })

    // 按商品ID聚合活动
    const result = {}

    activityProducts.forEach(item => {
      const productId = Number(item.productId)
      const activity = activityMap[item.activityId]

      if (!activity) {
        return
      }

      if (!result[productId]) {
        result[productId] = []
      }

      result[productId].push({
        ...activity,

        // 活动商品关联信息
        activityProductId: item.id,
        seckillPrice: item.seckillPrice,
        totalStock: item.totalStock,
        availableStock: item.availableStock
      })
    })

    productActivities.value = result

    console.log('商品关联活动加载成功：', result)

  } catch (error) {
    console.error('加载秒杀活动失败：', error)
  }
}


/**
 * 活动状态文字
 *
 * 0：已停用
 * 1：未开始
 * 2：进行中
 * 3：已结束
 * 4：时间配置异常
 */
const getActivityStatusText = (status) => {
  const statusMap = {
    0: '已停用',
    1: '即将开始',
    2: '进行中',
    3: '已结束',
    4: '时间配置异常'
  }

  return statusMap[Number(status)] ?? '未知状态'
}


/**
 * 活动状态标签颜色
 */
const getActivityStatusType = (status) => {
  const typeMap = {
    0: 'info',
    1: 'warning',
    2: 'success',
    3: 'info',
    4: 'danger'
  }

  return typeMap[Number(status)] ?? 'info'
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
 * 跳转商品详情
 */
const viewDetail = (id) => {
  router.push(`/products/${id}`)
}


/**
 * 跳转我的订单
 */
const viewOrders = () => {
  router.push('/orders')
}


/**
 * 退出登录
 */
const handleLogout = () => {
  localStorage.removeItem('token')
  localStorage.removeItem('userId')
  localStorage.removeItem('username')
  localStorage.removeItem('nickname')

  ElMessage.success('已退出登录')

  router.push('/login')
}


// 页面初始化
onMounted(async () => {
  await loadProducts()
  await loadProductActivities()
})
</script>

<style scoped>
.product-page {
  min-height: 100vh;
  background: #f5f7fa;
}

/* 顶部导航 */
.header {
  height: 64px;
  padding: 0 40px;
  background: #ffffff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.header-left h2 {
  margin: 0;
  color: #409eff;
  font-size: 23px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.welcome {
  color: #606266;
  font-size: 14px;
}

/* 页面主体 */
.main-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 35px 20px;
}

.page-title {
  margin-bottom: 25px;
}

.page-title h2 {
  margin: 0 0 10px;
  font-size: 25px;
  color: #303133;
}

.page-title p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

/* 加载状态 */
.loading {
  padding: 80px 0;
  text-align: center;
  color: #909399;
}

.loading p {
  margin-top: 12px;
}

/* 商品列表 */
.product-list {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 22px;
}

/* 商品卡片 */
.product-card {
  border-radius: 10px;
  overflow: hidden;
}

.product-image {
  height: 180px;
  margin: -20px -20px 15px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
}

.image-content {
  width: 100%;
  height: 180px;
}

.image-placeholder,
.image-error {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #c0c4cc;
}

/* 商品基本信息 */
.product-info {
  padding: 0 2px;
}

.product-name {
  margin: 0 0 10px;
  font-size: 18px;
  color: #303133;
}

.product-description {
  min-height: 40px;
  margin: 0 0 15px;
  color: #909399;
  font-size: 13px;
  line-height: 1.6;
}

.product-price {
  margin-bottom: 8px;
}

.price-label {
  color: #606266;
  font-size: 13px;
}

.price-value {
  color: #f56c6c;
  font-size: 20px;
  font-weight: bold;
}

.product-stock {
  color: #606266;
  font-size: 13px;
}

.product-stock span {
  color: #409eff;
  font-weight: bold;
}

/* 秒杀活动 */
.activity-section {
  margin-top: 18px;
  padding: 12px;
  background: #fff7f0;
  border: 1px solid #fde2c8;
  border-radius: 6px;
}

.activity-title {
  margin-bottom: 10px;
  color: #e6a23c;
  font-size: 15px;
  font-weight: bold;
}

.activity-item {
  padding: 10px 0;
  border-top: 1px dashed #e6d5c5;
}

.activity-item:first-of-type {
  border-top: none;
}

.activity-name {
  margin-bottom: 8px;
  color: #303133;
  font-size: 14px;
  font-weight: bold;
}

.activity-price {
  margin-bottom: 8px;
  color: #606266;
  font-size: 13px;
}

.activity-price span {
  color: #f56c6c;
  font-size: 18px;
  font-weight: bold;
}

.activity-status {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
  color: #606266;
  font-size: 13px;
}

.activity-time {
  color: #909399;
  font-size: 12px;
  line-height: 1.8;
}

.activity-stock {
  margin-top: 6px;
  color: #606266;
  font-size: 12px;
}

.no-activity {
  margin-top: 18px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 6px;
  color: #909399;
  font-size: 13px;
  text-align: center;
}

/* 卡片底部 */
.card-footer {
  margin-top: 18px;
}

.detail-button {
  width: 100%;
}

/* 小屏幕适配 */
@media screen and (max-width: 900px) {
  .product-list {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .header {
    padding: 0 20px;
  }
}

@media screen and (max-width: 600px) {
  .product-list {
    grid-template-columns: 1fr;
  }

  .header {
    height: auto;
    min-height: 64px;
    padding: 12px 15px;
    flex-wrap: wrap;
    gap: 12px;
  }

  .header-right {
    flex-wrap: wrap;
  }

  .welcome {
    width: 100%;
  }
}
</style>
```