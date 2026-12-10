# 第一阶段：构建 Vue 前端
FROM node:24-alpine AS build

WORKDIR /app

# 先复制依赖清单
COPY frontend/package*.json ./

# 安装依赖
RUN npm ci

# 复制前端源代码
COPY frontend/ ./

# 构建生产环境静态文件
RUN npm run build


# 第二阶段：使用 Nginx 提供静态文件
FROM nginx:alpine

# 复制 Vue 构建结果
COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80

CMD ["nginx", "-g", "daemon off;"]