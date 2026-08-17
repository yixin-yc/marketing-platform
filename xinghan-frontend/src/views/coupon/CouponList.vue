<template>
  <div class="coupon-list">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="优惠券名称">
          <el-input v-model="searchForm.couponName" placeholder="请输入优惠券名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="未开始" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已结束" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="success" @click="router.push('/coupons/create')">
            <el-icon><Plus /></el-icon> 创建优惠券
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="tableData"
        style="width: 100%"
        stripe
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="couponName" label="优惠券名称" min-width="150" />
        <el-table-column prop="couponCode" label="优惠券编码" width="180" />
        <el-table-column prop="couponType" label="优惠券类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getCouponTypeTag(row.couponType)">
              {{ getCouponTypeLabel(row.couponType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="discountAmount" label="优惠金额" width="120">
          <template #default="{ row }">
            {{ row.discountAmount ? `¥${row.discountAmount}` : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="minAmount" label="最低消费" width="120">
          <template #default="{ row }">
            {{ row.minAmount ? `¥${row.minAmount}` : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="totalStock" label="总库存" width="100" />
        <el-table-column prop="remainingStock" label="剩余库存" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="validStart" label="有效期开始" width="180" />
        <el-table-column prop="validEnd" label="有效期结束" width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="text" @click="viewCoupon(row.id)">查看</el-button>
            <el-button type="text" @click="receiveCoupon(row.id)">领取</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination">
        <el-pagination
          v-model:current-page="page.current"
          v-model:page-size="page.size"
          :page-sizes="[10, 20, 50, 100]"
          :total="page.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/store'
import { listCoupons, receiveCoupon as receiveCouponApi } from '@/api/coupon'

const router = useRouter()
const userStore = useUserStore()
const loading = ref(false)
const tableData = ref([])

const page = reactive({
  current: 1,
  size: 10,
  total: 0
})

const searchForm = reactive({
  couponName: '',
  status: null
})

const getCouponTypeLabel = (type) => {
  const map = { 1: '满减', 2: '折扣', 3: '代金券' }
  return map[type] || '未知'
}

const getCouponTypeTag = (type) => {
  const map = { 1: 'primary', 2: 'success', 3: 'warning' }
  return map[type] || ''
}

const getStatusLabel = (status) => {
  const map = { 0: '未开始', 1: '进行中', 2: '已结束' }
  return map[status] || '未知'
}

const getStatusTag = (status) => {
  const map = { 0: 'info', 1: 'success', 2: '' }
  return map[status] || ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await listCoupons(page, searchForm)
    if (res.code === 200) {
      tableData.value = res.data.records || []
      page.total = res.data.total || 0
    }
  } catch (error) {
    console.error('加载优惠券列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.current = 1
  loadData()
}

const resetSearch = () => {
  searchForm.couponName = ''
  searchForm.status = null
  handleSearch()
}

const viewCoupon = (id) => {
  // 跳转到优惠券详情页
  ElMessage.info('查看优惠券详情')
}

const receiveCoupon = async (couponId) => {
  try {
    const res = await receiveCoupon(couponId, userStore.userId)
    if (res.code === 200) {
      ElMessage.success('领取成功')
      loadData()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    console.error('领取优惠券失败:', error)
    ElMessage.error('领取失败，请稍后重试')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.coupon-list {
  padding: 4px;
}

.search-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.search-card :deep(.el-card__body) {
  padding: 20px;
}

.table-card {
  border-radius: 12px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

:deep(.el-table) {
  border-radius: 8px;
}

:deep(.el-table th.el-table__cell) {
  background: #f5f7fa;
}
</style>