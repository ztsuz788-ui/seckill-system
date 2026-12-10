<template>
  <div class="product-manage">
    <div class="page-header">
  <div>
    <h2>商品管理</h2>
    <p>管理商品信息、库存和上架状态</p>
  </div>

  <div class="header-actions">
    <el-button
      type="success"
      @click="goActivityManage"
    >
      活动管理
    </el-button>

    <el-button
      type="primary"
      :icon="Plus"
      @click="openAddDialog"
    >
      添加商品
    </el-button>
  </div>
</div>

    <!-- 商品列表 -->
    <el-card shadow="never">
      <el-table
        :data="products"
        v-loading="loading"
        border
        stripe
        style="width: 100%"
      >
        <el-table-column prop="id" label="ID" width="70" />

        <el-table-column label="商品图片" width="110" align="center">
          <template #default="{ row }">
            <el-image
              v-if="row.image"
              :src="getImageUrl(row.image)"
              :preview-src-list="[getImageUrl(row.image)]"
              fit="contain"
              style="width: 65px; height: 65px"
            />
            <span v-else class="no-image">暂无图片</span>
          </template>
        </el-table-column>

        <el-table-column
          prop="name"
          label="商品名称"
          min-width="140"
          show-overflow-tooltip
        />

        <el-table-column
          prop="description"
          label="商品描述"
          min-width="180"
          show-overflow-tooltip
        />

        <el-table-column label="原价" width="110">
          <template #default="{ row }">
            ¥{{ row.originalPrice }}
          </template>
        </el-table-column>

        <el-table-column label="总库存" width="90" align="center">
          <template #default="{ row }">
            {{ row.totalStock }}
          </template>
        </el-table-column>

        <el-table-column label="可用库存" width="100" align="center">
          <template #default="{ row }">
            {{ row.availableStock }}
          </template>
        </el-table-column>

        <el-table-column label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-tag v-if="row.status === 1" type="success">
              已上架
            </el-tag>
            <el-tag v-else type="info">
              已下架
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column
          prop="createdAt"
          label="创建时间"
          min-width="170"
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
              @click="openEditDialog(row)"
            >
              编辑
            </el-button>

            <el-button
              v-if="row.status === 1"
              type="warning"
              link
              @click="handleStatusChange(row, 0)"
            >
              下架
            </el-button>

            <el-button
              v-else
              type="success"
              link
              @click="handleStatusChange(row, 1)"
            >
              上架
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div v-if="!loading && products.length === 0" class="empty-tip">
        暂无商品数据
      </div>
    </el-card>

    <!-- 添加/编辑商品弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑商品' : '添加商品'"
      width="600px"
      destroy-on-close
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="商品名称" prop="name">
          <el-input
            v-model="form.name"
            placeholder="请输入商品名称"
            maxlength="100"
          />
        </el-form-item>

        <el-form-item label="商品描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入商品描述"
          />
        </el-form-item>

        <el-form-item label="商品原价" prop="originalPrice">
          <el-input-number
            v-model="form.originalPrice"
            :min="0.01"
            :precision="2"
            :step="1"
            style="width: 100%"
          />
        </el-form-item>

        <!-- 只有新增商品时才允许设置库存 -->
        <el-form-item v-if="!isEdit" label="商品库存" prop="totalStock">
          <el-input-number
            v-model="form.totalStock"
            :min="0"
            :precision="0"
            :step="1"
            style="width: 100%"
          />
        </el-form-item>

        <!-- 编辑时只展示库存，不允许修改 -->
        <el-form-item v-else label="当前库存">
          <div class="stock-info">
            <span>总库存：{{ form.totalStock }}</span>
            <span>可用库存：{{ form.availableStock }}</span>
          </div>
          <div class="form-tip">
            编辑商品不会修改库存，避免影响已有秒杀记录。
          </div>
        </el-form-item>

        <el-form-item label="商品图片">
          <div class="image-upload-area">
            <el-upload
              accept=".jpg,.jpeg,.png,.webp"
              :show-file-list="false"
              :http-request="handleImageUpload"
              :before-upload="beforeImageUpload"
            >
              <el-button :icon="Upload" :loading="uploading">
                上传图片
              </el-button>
            </el-upload>

            <el-image
              v-if="form.image"
              :src="getImageUrl(form.image)"
              fit="contain"
              :preview-src-list="[getImageUrl(form.image)]"
              class="preview-image"
            />

            <span v-else class="no-image">
              暂未上传图片
            </span>
          </div>
        </el-form-item>

        <el-form-item label="商品状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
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
          {{ isEdit ? '保存修改' : '创建商品' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Upload } from '@element-plus/icons-vue'

import {
  getProducts,
  addProduct,
  updateProduct,
  updateProductStatus,
  uploadProductImage
} from '../api/product'

import { useRouter } from 'vue-router'

const router = useRouter()

// 跳转到活动管理页面
function goActivityManage() {
  router.push('/admin/activities')
}


// 商品列表
const products = ref([])

// 加载状态
const loading = ref(false)

// 弹窗状态
const dialogVisible = ref(false)

// 是否编辑模式
const isEdit = ref(false)

// 表单引用
const formRef = ref(null)

// 提交状态
const submitting = ref(false)

// 图片上传状态
const uploading = ref(false)

// 表单数据
const form = reactive({
  id: null,
  name: '',
  description: '',
  originalPrice: 0,
  totalStock: 0,
  availableStock: 0,
  status: 1,
  image: ''
})

// 表单验证规则
const rules = {
  name: [
    { required: true, message: '请输入商品名称', trigger: 'blur' }
  ],
  description: [
    { required: true, message: '请输入商品描述', trigger: 'blur' }
  ],
  originalPrice: [
    { required: true, message: '请输入商品原价', trigger: 'change' }
  ],
  totalStock: [
    { required: true, message: '请输入商品库存', trigger: 'change' }
  ]
}

// 获取图片地址：兼容本地开发和生产部署
function getImageUrl(image) {
  if (!image) {
    return ''
  }

  const imageUrl = String(image).trim()

  if (!imageUrl) {
    return ''
  }

  if (/^https?:\/\//i.test(imageUrl)) {
    if (import.meta.env.PROD) {
      return imageUrl.replace(
        /^https?:\/\/localhost:8080/i,
        ''
      )
    }

    return imageUrl
  }

  const normalizedPath = imageUrl.startsWith('/')
    ? imageUrl
    : `/${imageUrl}`

  if (import.meta.env.DEV) {
    return `http://localhost:8080${normalizedPath}`
  }

  return normalizedPath
}

// 加载商品列表
async function loadProducts() {
  loading.value = true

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
  } finally {
    loading.value = false
  }
}

// 打开新增弹窗
function openAddDialog() {
  isEdit.value = false

  Object.assign(form, {
    id: null,
    name: '',
    description: '',
    originalPrice: 0,
    totalStock: 0,
    availableStock: 0,
    status: 1,
    image: ''
  })

  dialogVisible.value = true
}

// 打开编辑弹窗
function openEditDialog(row) {
  isEdit.value = true

  Object.assign(form, {
    id: row.id,
    name: row.name,
    description: row.description || '',
    originalPrice: Number(row.originalPrice),
    totalStock: row.totalStock,
    availableStock: row.availableStock,
    status: row.status,
    image: row.image || ''
  })

  dialogVisible.value = true
}

// 上传前检查
function beforeImageUpload(file) {
  const allowedTypes = [
    'image/jpeg',
    'image/png',
    'image/webp'
  ]

  if (!allowedTypes.includes(file.type)) {
    ElMessage.error('只支持 JPG、PNG、WEBP 格式图片')
    return false
  }

  if (file.size > 5 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }

  return true
}

// 图片上传
async function handleImageUpload(options) {
  uploading.value = true

  try {
    const res = await uploadProductImage(options.file)

    if (res.code === 200) {
      form.image = res.data
      ElMessage.success('图片上传成功')
      options.onSuccess(res)
    } else {
      ElMessage.error(res.message || '图片上传失败')
      options.onError(new Error(res.message || '图片上传失败'))
    }
  } catch (error) {
    console.error('图片上传失败：', error)
    ElMessage.error('图片上传失败')
    options.onError(error)
  } finally {
    uploading.value = false
  }
}

// 新增或编辑商品
async function submitForm() {
  if (!formRef.value) {
    return
  }

  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitting.value = true

  try {
    let res

    if (isEdit.value) {
      // 编辑商品：不提交库存字段
      const data = {
        name: form.name,
        description: form.description,
        originalPrice: form.originalPrice,
        status: form.status,
        image: form.image
      }

      res = await updateProduct(form.id, data)
    } else {
      // 新增商品：初始可用库存等于总库存
      const data = {
        name: form.name,
        description: form.description,
        originalPrice: form.originalPrice,
        totalStock: form.totalStock,
        availableStock: form.totalStock,
        status: form.status,
        image: form.image
      }

      res = await addProduct(data)
    }

    if (res.code === 200) {
      ElMessage.success(isEdit.value ? '商品修改成功' : '商品创建成功')

      dialogVisible.value = false

      await loadProducts()
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (error) {
    console.error('商品保存失败：', error)
    ElMessage.error('商品保存失败')
  } finally {
    submitting.value = false
  }
}

// 商品上架/下架
async function handleStatusChange(row, status) {
  const action = status === 1 ? '上架' : '下架'

  try {
    await ElMessageBox.confirm(
      `确定要${action}商品「${row.name}」吗？`,
      `${action}确认`,
      {
        confirmButtonText: `确定${action}`,
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const res = await updateProductStatus(row.id, status)

    if (res.code === 200) {
      ElMessage.success(`商品${action}成功`)
      await loadProducts()
    } else {
      ElMessage.error(res.message || `商品${action}失败`)
    }
  } catch (error) {
    if (error !== 'cancel' && error !== 'close') {
      console.error(`商品${action}失败：`, error)
      ElMessage.error(`商品${action}失败`)
    }
  }
}

// 重置表单
function resetForm() {
  formRef.value?.resetFields()

  Object.assign(form, {
    id: null,
    name: '',
    description: '',
    originalPrice: 0,
    totalStock: 0,
    availableStock: 0,
    status: 1,
    image: ''
  })

  isEdit.value = false
}

// 页面初始化
onMounted(() => {
  loadProducts()
})
</script>

<style scoped>
.product-manage {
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

.header-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.page-header p {
  margin: 0;
  color: #909399;
  font-size: 14px;
}

.no-image {
  color: #999;
  font-size: 12px;
}

.empty-tip {
  padding: 30px;
  text-align: center;
  color: #909399;
}

.image-upload-area {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 12px;
}

.preview-image {
  width: 120px;
  height: 120px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}

.stock-info {
  display: flex;
  gap: 20px;
  color: #606266;
}

.form-tip {
  margin-top: 5px;
  color: #909399;
  font-size: 12px;
}
</style>