import request from '../utils/request'

// ==================== 商品查询 ====================

// 查询全部商品（管理端）
export function getProducts() {
  return request({
    url: '/products',
    method: 'get'
  })
}

// 查询所有上架商品（用户端）
export function getAvailableProducts() {
  return request({
    url: '/products/user',
    method: 'get'
  })
}

// 根据 ID 查询商品详情
export function getProductById(id) {
  return request({
    url: `/products/${id}`,
    method: 'get'
  })
}

// ==================== 商品管理 ====================

// 新增商品
export function addProduct(data) {
  return request({
    url: '/products',
    method: 'post',
    data
  })
}

// 修改商品
export function updateProduct(id, data) {
  return request({
    url: `/products/${id}`,
    method: 'put',
    data
  })
}

// 修改商品上架/下架状态
export function updateProductStatus(id, status) {
  return request({
    url: `/products/${id}/status`,
    method: 'put',
    data: {
      status
    }
  })
}

// 上传商品图片
export function uploadProductImage(file) {
  const formData = new FormData()
  formData.append('file', file)

  return request({
    url: '/products/upload',
    method: 'post',
    data: formData
  })
}

// 兼容旧接口：逻辑下架，不允许物理删除
export function deleteProduct(id) {
  return request({
    url: `/products/${id}`,
    method: 'delete'
  })
}