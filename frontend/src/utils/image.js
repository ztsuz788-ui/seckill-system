/**
 * 处理商品图片地址
 * 本地开发：保留 localhost:8080
 * 生产部署：使用当前网站域名
 */
export function getImageUrl(url) {
  if (!url) {
    return ''
  }

  // 生产环境：将 localhost 地址转换为相对路径
  if (import.meta.env.PROD) {
    return url.replace(/^https?:\/\/localhost:8080/, '')
  }

  // 本地开发环境保持原地址
  return url
}