/**
 * 处理商品图片地址
 * 本地开发：相对路径转换为 localhost:8080
 * 生产部署：使用当前网站域名
 */
export function getImageUrl(url) {
  if (!url) {
    return ''
  }

  const imageUrl = String(url).trim()

  if (!imageUrl) {
    return ''
  }

  // 生产环境：将历史 localhost 地址转换为相对路径
  if (import.meta.env.PROD) {
    return imageUrl.replace(
      /^https?:\/\/localhost:8080/i,
      ''
    )
  }

  // 本地开发：相对路径补充后端地址
  if (imageUrl.startsWith('/')) {
    return `http://localhost:8080${imageUrl}`
  }

  return imageUrl
}