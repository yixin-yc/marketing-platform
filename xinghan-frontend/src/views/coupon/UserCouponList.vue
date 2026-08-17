<template>
  <div class="user-coupon-list">
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>我的优惠券</span>
          <el-radio-group v-model="filterStatus" @change="loadData">
            <el-radio-button :value="null">全部</el-radio-button>
            <el-radio-button :value="0">未使用</el-radio-button>
            <el-radio-button :value="1">已使用</el-radio-button>
            <el-radio-button :value="2">已过期</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      
      <div v-loading="loading">
        <el-empty v-if="tableData.length === 0" description="暂无优惠券" />
        
        <el-row :gutter="20" v-else>
          <el-col :span="8" v-for="item in tableData" :key="item.id">
            <el-card class="coupon-card" shadow="hover" :class="{
              'coupon-used': item.status === 1,
              'coupon-expired': item.status === 2
            }">
              <div class="coupon-content">
                <div class="coupon-left">
                  <div class="coupon-type">
                    {{ getCouponTypeLabel(item.couponType) }}
                  </div>
                  <div class="coupon-value">
                    <span class="value-number">
                      {{ item.couponType === 2 ? (item.discountRate * 10).toFixed(0) : item.discountAmount }}
                    </span>
                    <span class="value-unit">
                      {{ item.couponType === 2 ? '折' : '元' }}
                    </span>
                  </div>
                  <div class="coupon-min">
                    {{ item.minAmount ? `满${item.minAmount}元可用` : '无门槛' }}
                  </div>
                </div>
                
                <div class="coupon-right">
                  <div class="coupon-name">{{ item.couponName }}</div>
                  <div class="coupon-code">编号：{{ item.couponCode }}</div>
                  <div class="coupon-status">
                    <el-tag :type="getStatusTag(item.status)" size="small">
                      {{ getStatusLabel(item.status) }}
                    </el-tag>
                  </div>
                  <div class="coupon-expire">
                    有效期至：{{ dayjs(item.expireTime).format('YYYY-MM-DD') }}
                  </div>
                </div>
              </div>
              
              <template #footer>
                <div class="coupon-footer">
                  <span>领取时间：{{ dayjs(item.receivedTime).format('YYYY-MM-DD HH:mm') }}</span>
                  <el-button
                    v-if="item.status === 0"
                    type="primary"
                    size="small"
                    @click="handleUseCoupon(item.id)"
                  >
                    立即使用
                  </el-button>
                </div>
              </template>
            </el-card>
          </el-col>
        </el-row>
        
        <div class="pagination">
          <el-pagination
            v-model:current-page="page.current"
            v-model:page-size="page.size"
            :page-sizes="[6, 12, 18, 24]"
            :total="page.total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadData"
            @current-change="loadData"
          />
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store'
import { getUserCoupons, useCoupon } from '@/api/coupon'
import dayjs from 'dayjs'

const userStore = useUserStore()
const loading = ref(false)
const filterStatus = ref(null)
const tableData = ref([])

const page = reactive({
  current: 1,
  size: 6,
  total: 0
})

const getCouponTypeLabel = (type) => {
  const map = { 1: '满减券', 2: '折扣券', 3: '代金券' }
  return map[type] || '优惠券'
}

const getStatusLabel = (status) => {
  const map = { 0: '未使用', 1: '已使用', 2: '已过期', 3: '已锁定' }
  return map[status] || '未知'
}

const getStatusTag = (status) => {
  const map = { 0: 'success', 1: 'info', 2: 'danger', 3: 'warning' }
  return map[status] || ''
}

const loadData = async () => {
  if (!userStore.userId) {
    try {
      const res = await userStore.getUserInfo()
      if (res.code !== 200) {
        ElMessage.warning('请先登录')
        return
      }
    } catch (e) {
      ElMessage.warning('请先登录')
      return
    }
  }
  
  loading.value = true
  try {
    const res = await getUserCoupons(userStore.userId, filterStatus.value, page)
    if (res.code === 200) {
      tableData.value = res.data.records || []
      page.total = res.data.total || 0
    }
  } catch (error) {
    console.error('加载用户优惠券失败:', error)
  } finally {
    loading.value = false
  }
}

const handleUseCoupon = async (userCouponId) => {
  try {
    const res = await useCoupon(userCouponId, Date.now())
    if (res.code === 200) {
      ElMessage.success('使用成功')
      loadData()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    console.error('使用优惠券失败:', error)
    ElMessage.error('使用失败，请稍后重试')
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.user-coupon-list {
  padding: 4px;
}

.table-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.coupon-card {
  margin-bottom: 20px;
  border-radius: 12px;
  transition: transform 0.3s;
}

.coupon-card:hover {
  transform: translateY(-4px);
}

.coupon-card.coupon-used {
  opacity: 0.6;
}

.coupon-card.coupon-expired {
  opacity: 0.5;
}

.coupon-content {
  display: flex;
  padding: 10px 0;
}

.coupon-left {
  flex: 0 0 120px;
  text-align: center;
  border-right: 1px dashed #e8ecf1;
  padding-right: 16px;
}

.coupon-type {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}

.coupon-value {
  display: flex;
  align-items: baseline;
  justify-content: center;
}

.value-number {
  font-size: 36px;
  font-weight: 700;
  color: #f56c6c;
}

.value-unit {
  font-size: 16px;
  color: #f56c6c;
  margin-left: 2px;
}

.coupon-min {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.coupon-right {
  flex: 1;
  padding-left: 16px;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.coupon-name {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  margin-bottom: 6px;
}

.coupon-code {
  font-size: 12px;
  color: #999;
  margin-bottom: 6px;
}

.coupon-status {
  margin-bottom: 6px;
}

.coupon-expire {
  font-size: 12px;
  color: #999;
}

.coupon-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #999;
  border-top: 1px solid #f0f2f5;
  padding-top: 10px;
}

.pagination {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}
</style>