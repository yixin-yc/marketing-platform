<template>
  <div class="activity-detail">
    <el-card class="detail-card">
      <template #header>
        <div class="card-header">
          <span>活动详情</span>
          <el-button @click="router.back()">返回</el-button>
        </div>
      </template>
      
      <div v-loading="loading" class="detail-content">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="ID">{{ activity.id }}</el-descriptions-item>
          <el-descriptions-item label="活动名称">{{ activity.activityName }}</el-descriptions-item>
          <el-descriptions-item label="活动类型">
            <el-tag :type="getActivityTypeTag(activity.activityType)">
              {{ getActivityTypeLabel(activity.activityType) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusTag(activity.status)">
              {{ getStatusLabel(activity.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="总库存">{{ activity.totalStock }}</el-descriptions-item>
          <el-descriptions-item label="剩余库存">{{ activity.remainingStock }}</el-descriptions-item>
          <el-descriptions-item label="每人限领">{{ activity.userLimit }}</el-descriptions-item>
          <el-descriptions-item label="租户ID">{{ activity.tenantId }}</el-descriptions-item>
          <el-descriptions-item label="开始时间">{{ activity.startTime }}</el-descriptions-item>
          <el-descriptions-item label="结束时间">{{ activity.endTime }}</el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="2">{{ activity.createTime }}</el-descriptions-item>
          <el-descriptions-item label="更新时间" :span="2">{{ activity.updateTime }}</el-descriptions-item>
          <el-descriptions-item label="描述" :span="2">
            <div class="description-content">{{ activity.description || '-' }}</div>
          </el-descriptions-item>
        </el-descriptions>
        
        <!-- 操作按钮 -->
        <div class="action-buttons">
          <el-button v-if="activity.status === 0" type="primary" @click="startActivity">开始活动</el-button>
          <el-button v-if="activity.status === 1" type="warning" @click="pauseActivity">暂停活动</el-button>
          <el-button v-if="activity.status === 3" type="success" @click="resumeActivity">恢复活动</el-button>
          <el-button v-if="activity.status !== 2" type="danger" @click="endActivity">结束活动</el-button>
          <el-button v-if="activity.status === 0" @click="editActivity">编辑</el-button>
        </div>
        
        <!-- 统计信息 -->
        <el-divider>统计信息</el-divider>
        <el-row :gutter="20" class="stat-row">
          <el-col :span="8">
            <el-card shadow="hover">
              <div class="stat-item">
                <div class="stat-label">已领取</div>
                <div class="stat-value">{{ activity.totalStock - activity.remainingStock }}</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover">
              <div class="stat-item">
                <div class="stat-label">领取率</div>
                <div class="stat-value">
                  {{ activity.totalStock > 0 ? ((activity.totalStock - activity.remainingStock) / activity.totalStock * 100).toFixed(1) : 0 }}%
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover">
              <div class="stat-item">
                <div class="stat-label">活动时长</div>
                <div class="stat-value">{{ activityDuration }} 天</div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getActivity, updateActivityStatus } from '@/api/activity'
import dayjs from 'dayjs'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const activity = ref({})

const activityDuration = computed(() => {
  if (!activity.value.startTime || !activity.value.endTime) return 0
  const start = dayjs(activity.value.startTime)
  const end = dayjs(activity.value.endTime)
  return end.diff(start, 'day')
})

const getActivityTypeLabel = (type) => {
  const map = { 1: '满减', 2: '折扣', 3: '赠品' }
  return map[type] || '未知'
}

const getActivityTypeTag = (type) => {
  const map = { 1: 'primary', 2: 'success', 3: 'warning' }
  return map[type] || ''
}

const getStatusLabel = (status) => {
  const map = { 0: '草稿', 1: '进行中', 2: '已结束', 3: '已暂停' }
  return map[status] || '未知'
}

const getStatusTag = (status) => {
  const map = { 0: 'info', 1: 'success', 2: '', 3: 'warning' }
  return map[status] || ''
}

const loadActivity = async () => {
  const id = route.params.id
  if (!id) {
    ElMessage.error('活动ID不存在')
    router.back()
    return
  }
  
  loading.value = true
  try {
    const res = await getActivity(id)
    if (res.code === 200) {
      activity.value = res.data
    } else {
      ElMessage.error(res.message)
      router.back()
    }
  } catch (error) {
    console.error('加载活动详情失败:', error)
    ElMessage.error('加载活动详情失败')
  } finally {
    loading.value = false
  }
}

const updateStatus = async (status, message) => {
  ElMessageBox.confirm(`确认${message}该活动吗？`, '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await updateActivityStatus(activity.value.id, status)
    if (res.code === 200) {
      ElMessage.success(`活动已${message}`)
      loadActivity()
    } else {
      ElMessage.error(res.message)
    }
  }).catch(() => {})
}

const startActivity = () => updateStatus(1, '开始')
const pauseActivity = () => updateStatus(3, '暂停')
const resumeActivity = () => updateStatus(1, '恢复')
const endActivity = () => updateStatus(2, '结束')

const editActivity = () => {
  router.push(`/activities/edit/${activity.value.id}`)
}

onMounted(() => {
  loadActivity()
})
</script>

<style scoped>
.activity-detail {
  padding: 4px;
}

.detail-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.detail-content {
  padding: 10px 0;
}

.description-content {
  white-space: pre-wrap;
  word-break: break-all;
}

.action-buttons {
  margin-top: 20px;
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.stat-row {
  margin-top: 10px;
}

.stat-item {
  text-align: center;
}

.stat-label {
  font-size: 14px;
  color: #999;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: 600;
  color: #333;
}
</style>