#!/bin/bash

echo "=== 测试轮播图完整上传流程 ==="

# 创建测试图片
echo "1. 创建测试图片..."
echo "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9awAAAABJRU5ErkJggg==" | base64 -d > /tmp/test_upload.png

# 第一步：上传文件到文件服务
echo "2. 上传文件到文件服务..."
UPLOAD_RESPONSE=$(curl -s -X POST "http://localhost:8080/api/v1/files/upload" \
  -F "file=@/tmp/test_upload.png" \
  -F "category=SHOP_CAROUSEL" \
  -F "description=测试完整上传流程")

echo "上传响应: $UPLOAD_RESPONSE"

# 提取图片ID（简单的文本处理）
IMAGE_ID=$(echo "$UPLOAD_RESPONSE" | grep -o '"id":[0-9]*' | grep -o '[0-9]*')
echo "提取的图片ID: $IMAGE_ID"

if [ -z "$IMAGE_ID" ]; then
  echo "❌ 文件上传失败，无法获取图片ID"
  exit 1
fi

# 第二步：添加到轮播图
echo "3. 添加到轮播图..."
IMAGE_URL="/api/v1/files/$IMAGE_ID/view"
ADD_RESPONSE=$(curl -s -X POST "http://localhost:8080/api/v1/shop/addCarouselImage?imageUrl=$IMAGE_URL")

echo "添加轮播图响应: $ADD_RESPONSE"

# 第三步：验证图片可以访问
echo "4. 验证图片可以访问..."
IMAGE_STATUS=$(curl -s -I "http://localhost:8080$IMAGE_URL" | head -n 1)
echo "图片访问状态: $IMAGE_STATUS"

# 第四步：验证轮播图列表已更新
echo "5. 验证轮播图列表..."
SHOP_INFO=$(curl -s "http://localhost:8080/api/v1/shop/info")
echo "店铺信息: $SHOP_INFO"

echo "=== 测试完成 ==="