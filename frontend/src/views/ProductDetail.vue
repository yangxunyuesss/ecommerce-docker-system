<template>
  <div class="product-detail" v-loading="loading">
    <el-card>
      <template #header>
        <div class="header">
          <el-button @click="$router.back()">
            <el-icon><ArrowLeft /></el-icon>
            返回
          </el-button>
          <h2>商品详情</h2>
        </div>
      </template>

      <div class="detail-content" v-if="product">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-image
              :src="product.imageUrl || 'https://via.placeholder.com/400'"
              fit="cover"
              style="width: 100%; border-radius: 8px"
            />
          </el-col>
          <el-col :span="16">
            <h3>{{ product.name }}</h3>
            <el-divider />
            <el-descriptions :column="2" border>
              <el-descriptions-item label="商品ID">{{ product.id }}</el-descriptions-item>
              <el-descriptions-item label="分类">{{ product.category }}</el-descriptions-item>
              <el-descriptions-item label="价格">
                <span style="color: #f56c6c; font-size: 20px; font-weight: bold">
                  ¥{{ product.price }}
                </span>
              </el-descriptions-item>
              <el-descriptions-item label="库存">{{ product.stock }}</el-descriptions-item>
              <el-descriptions-item label="创建时间" :span="2">
                {{ product.createdAt }}
              </el-descriptions-item>
              <el-descriptions-item label="商品描述" :span="2">
                {{ product.description || '暂无描述' }}
              </el-descriptions-item>
            </el-descriptions>
          </el-col>
        </el-row>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import { getProductById } from '../api/product'

const route = useRoute()
const loading = ref(false)
const product = ref(null)

const loadProduct = async () => {
  loading.value = true
  try {
    const res = await getProductById(route.params.id)
    product.value = res
  } catch (error) {
    ElMessage.error('加载商品详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadProduct()
})
</script>

<style scoped>
.product-detail {
  padding: 20px;
}

.header {
  display: flex;
  align-items: center;
  gap: 20px;
}

.detail-content h3 {
  margin: 0 0 20px 0;
  font-size: 24px;
  color: #333;
}
</style>
