<template>
  <div class="user-profile">
    <el-card class="profile-card">
      <template #header>
        <div class="card-header">
          <span>个人中心</span>
        </div>
      </template>

      <div v-loading="profileLoading" class="profile-content">
        <!-- 头像区域 -->
        <div class="avatar-section">
          <el-avatar :size="72" :src="userInfo.avatar || defaultAvatar" />
          <div class="avatar-info">
            <h3>{{ userInfo.username || '-' }}</h3>
            <div class="avatar-tags">
              <el-tag :type="getLevelTag(userInfo.userLevel)" effect="dark" round>
                {{ getLevelLabel(userInfo.userLevel) }}
              </el-tag>
              <el-tag v-if="userInfo.status === 1" type="success" size="small" effect="plain" round>正常</el-tag>
              <el-tag v-else type="danger" size="small" effect="plain" round>已禁用</el-tag>
            </div>
          </div>
        </div>

        <el-divider />

        <!-- 基本信息表格 -->
        <el-descriptions :column="2" border size="default">
          <el-descriptions-item label="用户名">{{ userInfo.username || '-' }}</el-descriptions-item>
          <el-descriptions-item label="手机号">{{ userInfo.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="邮箱">{{ userInfo.email || '-' }}</el-descriptions-item>
          <el-descriptions-item label="用户等级">
            <el-tag :type="getLevelTag(userInfo.userLevel)" size="small">{{ getLevelLabel(userInfo.userLevel) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="当前积分">
            <span class="points-value">{{ userInfo.totalPoints || 0 }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="账号状态">
            <el-tag v-if="userInfo.status === 1" type="success" size="small">正常</el-tag>
            <el-tag v-else type="danger" size="small">已禁用</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="注册时间">{{ formatDateTime(userInfo.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="最后登录">{{ formatDateTime(userInfo.lastLoginTime) }}</el-descriptions-item>
        </el-descriptions>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store'
import { getUserInfo as fetchUserInfoApi } from '@/api/user'

const userStore = useUserStore()
const defaultAvatar = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png'

const userInfo = ref({})
const profileLoading = ref(false)

// 格式化日期时间（兼容后端LocalDateTime数组格式）
const formatDateTime = (value) => {
  if (!value) return '-'
  if (Array.isArray(value)) {
    const [year, month, day, hour, minute, second] = value
    const pad = (n) => String(n || 0).padStart(2, '0')
    return `${year}-${pad(month)}-${pad(day)} ${pad(hour)}:${pad(minute)}:${pad(second)}`
  }
  if (typeof value === 'string') {
    return value.replace('T', ' ').substring(0, 19)
  }
  return '-'
}

const getLevelLabel = (level) => {
  const map = { 1: '普通', 2: '白银', 3: '黄金', 4: '钻石' }
  return map[level] || '未知'
}

const getLevelTag = (level) => {
  const map = { 1: 'info', 2: 'primary', 3: 'warning', 4: 'danger' }
  return map[level] || 'info'
}

const loadUserInfo = async () => {
  let userId = userStore.userId
  if (!userId) {
    try {
      const res = await userStore.getUserInfo()
      if (res.code !== 200) {
        ElMessage.error('用户信息加载失败，请重新登录')
        return
      }
      userId = userStore.userId
    } catch (e) {
      ElMessage.error('用户信息加载失败，请重新登录')
      return
    }
  }
  if (!userId) {
    ElMessage.error('用户信息加载失败，请重新登录')
    return
  }
  profileLoading.value = true
  try {
    const res = await fetchUserInfoApi(userId)
    if (res && res.code === 200 && res.data) {
      userInfo.value = res.data
      userStore.userInfo = res.data
    } else {
      ElMessage.error('获取用户信息失败')
    }
  } catch (error) {
    console.error('[UserProfile] 获取用户信息异常:', error)
    ElMessage.error('获取用户信息失败，请检查网络')
  } finally {
    profileLoading.value = false
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.user-profile {
  padding: 4px;
}

.profile-card {
  border-radius: 12px;
}

.card-header {
  font-size: 16px;
  font-weight: 600;
}

.profile-content {
  min-height: 200px;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 8px 0;
}

.avatar-info h3 {
  margin: 0 0 8px;
  font-size: 20px;
  color: #303133;
}

.avatar-tags {
  display: flex;
  gap: 8px;
}

.points-value {
  color: #e6a23c;
  font-weight: 600;
  font-size: 15px;
}

:deep(.el-descriptions) {
  margin-top: 4px;
}

:deep(.el-descriptions__label) {
  width: 120px;
  font-weight: 500;
  color: #606266;
}

:deep(.el-descriptions__content) {
  color: #303133;
}
</style>
