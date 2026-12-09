<template>
    <div class="order-detail-page">
        <el-card shadow="never" class="detail-card">
            <template #header>
                <div class="header">
                    <div class="header-title">
                        <h2>订单详情</h2>
                        <span>查看订单信息及处理状态</span>
                    </div>

                    <div class="header-actions">
                        <el-button @click="goBack">
                            返回我的订单
                        </el-button>

                        <el-button
                            type="primary"
                            @click="loadOrder"
                            :loading="loading"
                        >
                            刷新详情
                        </el-button>
                    </div>
                </div>
            </template>

            <div v-loading="loading" class="detail-content">
                <el-empty
                    v-if="!loading && !order"
                    description="订单不存在或无法查询"
                />

                <template v-if="order">
                    <!-- 订单状态 -->
                    <div class="status-section">
                        <div>
                            <div class="status-label">当前订单状态</div>

                            <el-tag
                                :type="getStatusType(order.status)"
                                size="large"
                                effect="light"
                            >
                                {{ getStatusText(order.status) }}
                            </el-tag>
                        </div>

                        <div class="price-section">
                            <div class="price-label">秒杀价格</div>
                            <div class="price">
                                ¥{{ order.seckillPrice }}
                            </div>
                        </div>
                    </div>

                    <!-- 订单基本信息 -->
                    <div class="section">
                        <h3>订单信息</h3>

                        <el-descriptions :column="2" border>
                            <el-descriptions-item label="订单编号" :span="2">
                                <span class="order-no">
                                    {{ order.orderNo }}
                                </span>
                            </el-descriptions-item>

                            <el-descriptions-item label="商品名称">
                                {{ order.productName || '未知商品' }}
                            </el-descriptions-item>

                            <el-descriptions-item label="购买数量">
                                {{ order.quantity }}
                            </el-descriptions-item>

                            <el-descriptions-item label="创建时间">
                                {{ formatTime(order.createdAt) }}
                            </el-descriptions-item>

                            <el-descriptions-item label="支付时间">
                                {{ order.paidAt
                                    ? formatTime(order.paidAt)
                                    : '-' }}
                            </el-descriptions-item>
                        </el-descriptions>
                    </div>

                    <!-- 订单状态说明 -->
                    <el-alert
                        :title="getStatusDescription(order.status)"
                        :type="getStatusType(order.status)"
                        :closable="false"
                        show-icon
                        class="status-alert"
                    />
                </template>
            </div>
        </el-card>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getOrderById } from '../api/order'

const router = useRouter()
const route = useRoute()

const order = ref(null)
const loading = ref(false)

// 查询订单详情
const loadOrder = async () => {
    loading.value = true

    try {
        const res = await getOrderById(route.params.id)

        if (res.code === 200 && res.data) {
            order.value = res.data
        } else {
            order.value = null
            ElMessage.warning(res.message || '订单不存在或无权查看')
        }
    } catch (error) {
        order.value = null
        console.error('获取订单详情失败：', error)
        ElMessage.error('获取订单详情失败，请检查订单 ID 或登录状态')
    } finally {
        loading.value = false
    }
}

// 返回我的订单
const goBack = () => {
    router.push('/orders')
}

// 订单状态文字
// 0待支付，1已支付，2已取消
const getStatusText = (status) => {
    switch (Number(status)) {
        case 0:
            return '待支付'
        case 1:
            return '已支付'
        case 2:
            return '已取消'
        default:
            return '未知状态'
    }
}

// 订单状态标签
const getStatusType = (status) => {
    switch (Number(status)) {
        case 0:
            return 'warning'
        case 1:
            return 'success'
        case 2:
            return 'info'
        default:
            return 'danger'
    }
}

// 订单状态说明
const getStatusDescription = (status) => {
    switch (Number(status)) {
        case 0:
            return '订单已创建，当前处于待支付状态。'
        case 1:
            return '订单已完成支付。'
        case 2:
            return '订单已取消，不能继续支付。'
        default:
            return '暂时无法识别当前订单状态。'
    }
}

// 格式化时间
const formatTime = (time) => {
    if (!time) return '-'
    return String(time).replace('T', ' ')
}

onMounted(() => {
    loadOrder()
})
</script>

<style scoped>
.order-detail-page {
    padding: 24px;
    min-height: calc(100vh - 60px);
    background-color: #f5f7fa;
}

.detail-card {
    border-radius: 8px;
}

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    gap: 20px;
}

.header-title h2 {
    margin: 0 0 6px;
    font-size: 20px;
    color: #303133;
}

.header-title span {
    font-size: 13px;
    color: #909399;
}

.header-actions {
    display: flex;
    align-items: center;
    gap: 10px;
}

.detail-content {
    min-height: 200px;
}

.status-section {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 24px;
    margin-bottom: 28px;
    background: #f8faff;
    border-radius: 8px;
}

.status-label,
.price-label {
    margin-bottom: 12px;
    color: #909399;
    font-size: 14px;
}

.price-section {
    text-align: right;
}

.price {
    color: #f56c6c;
    font-size: 28px;
    font-weight: bold;
}

.section h3 {
    margin: 0 0 18px;
    font-size: 17px;
    color: #303133;
}

.order-no {
    word-break: break-all;
    color: #606266;
}

.status-alert {
    margin-top: 24px;
}

@media (max-width: 768px) {
    .order-detail-page {
        padding: 12px;
    }

    .header {
        align-items: flex-start;
        flex-direction: column;
    }

    .header-actions {
        width: 100%;
    }

    .status-section {
        padding: 18px;
    }

    .price {
        font-size: 23px;
    }
}
</style>