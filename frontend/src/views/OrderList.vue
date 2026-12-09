<template>
    <div class="order-page">
        <el-card shadow="never">
            <template #header>
                <div class="header">
                    <h2>我的订单</h2>

                    <div class="header-actions">
                        <el-button @click="goProducts">
                            返回商品中心
                        </el-button>

                        <el-button type="primary" @click="loadOrders" :loading="loading">
                            刷新订单
                        </el-button>
                    </div>
                </div>
            </template>

            <el-table
                v-loading="loading"
                :data="orders"
                border
                stripe
                style="width: 100%"
                :empty-text="loadError ? '订单加载失败，请点击刷新重试' : '暂无订单'"
            >
                <!-- 订单编号 -->
                <el-table-column label="订单编号" min-width="220">
                    <template #default="{ row }">
                        <el-link
                            type="primary"
                            :underline="true"
                            @click="viewOrderDetail(row.id)"
                        >
                            {{ row.orderNo }}
                        </el-link>
                    </template>
                </el-table-column>

                <!-- 商品名称 -->
                <el-table-column
                    prop="productName"
                    label="商品名称"
                    min-width="160"
                    show-overflow-tooltip
                >
                    <template #default="{ row }">
                        {{ row.productName || '未知商品' }}
                    </template>
                </el-table-column>

                <!-- 秒杀价格 -->
                <el-table-column label="秒杀价格" width="120">
                    <template #default="{ row }">
                        ¥{{ row.seckillPrice }}
                    </template>
                </el-table-column>

                <!-- 购买数量 -->
                <el-table-column prop="quantity" label="购买数量" width="100" />

                <!-- 订单状态 -->
                <el-table-column label="订单状态" width="120">
                    <template #default="{ row }">
                        <el-tag :type="getStatusType(row.status)">
                            {{ getStatusText(row.status) }}
                        </el-tag>
                    </template>
                </el-table-column>

                <!-- 创建时间 -->
                <el-table-column label="创建时间" min-width="180">
                    <template #default="{ row }">
                        {{ formatTime(row.createdAt) }}
                    </template>
                </el-table-column>

                <!-- 支付时间 -->
                <el-table-column label="支付时间" min-width="180">
                    <template #default="{ row }">
                        {{ row.paidAt ? formatTime(row.paidAt) : '-' }}
                    </template>
                </el-table-column>

                <!-- 操作列 -->
                <el-table-column label="操作" width="120" fixed="right">
                    <template #default="{ row }">
                        <el-button
                            v-if="Number(row.status) === 0"
                            type="danger"
                            link
                            :loading="cancelingOrderId === row.id"
                            @click="handleCancelOrder(row)"
                        >
                            取消订单
                        </el-button>

                        <span v-else style="color: #999;">-</span>
                    </template>
                </el-table-column>
            </el-table>
        </el-card>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyOrders, cancelOrder } from '../api/order'

const router = useRouter()

const orders = ref([])
const loading = ref(false)
const loadError = ref(false)
const cancelingOrderId = ref(null)

// 返回商品中心
const goProducts = () => {
    router.push('/products')
}

// 查看订单详情
const viewOrderDetail = (id) => {
    router.push(`/orders/${id}`)
}

// 加载当前用户订单
const loadOrders = async () => {
    loading.value = true
    loadError.value = false

    try {
        const res = await getMyOrders()

        if (res.code === 200) {
            orders.value = res.data || []
        } else {
            orders.value = []
            loadError.value = true
            ElMessage.error(res.message || '获取订单失败')
        }
    } catch (error) {
        orders.value = []
        loadError.value = true

        console.error('获取订单失败：', error)
        ElMessage.error('获取订单失败，请检查登录状态或后端服务')
    } finally {
        loading.value = false
    }
}

// 取消订单
const handleCancelOrder = async (row) => {
    try {
        await ElMessageBox.confirm(
            `确定取消订单 ${row.orderNo} 吗？取消后库存将会恢复。`,
            '取消订单',
            {
                confirmButtonText: '确定取消',
                cancelButtonText: '暂不取消',
                type: 'warning'
            }
        )

        cancelingOrderId.value = row.id

        const res = await cancelOrder(row.id)

        if (res.code === 200) {
            ElMessage.success('订单取消成功')
            await loadOrders()
        } else {
            ElMessage.error(res.message || '订单取消失败')
        }
    } catch (error) {
        if (error !== 'cancel' && error !== 'close') {
            console.error('取消订单失败：', error)
            ElMessage.error(error.response?.data?.message || '取消订单失败，请稍后重试')
        }
    } finally {
        cancelingOrderId.value = null
    }
}

// 获取订单状态文字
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

// 获取订单状态标签类型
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

// 格式化时间
const formatTime = (time) => {
    if (!time) return '-'
    return String(time).replace('T', ' ')
}

onMounted(() => {
    loadOrders()
})
</script>

<style scoped>
.order-page {
    padding: 20px;
}

.header-actions {
    display: flex;
    align-items: center;
    gap: 10px;
}

.header {
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.header h2 {
    margin: 0;
    font-size: 20px;
}
</style>