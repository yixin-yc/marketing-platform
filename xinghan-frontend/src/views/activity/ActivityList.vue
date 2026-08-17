<template>
  <div class="activity-list">
    <!-- 搜索区域 -->
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="活动名称">
          <el-input v-model="searchForm.activityName" placeholder="请输入活动名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="searchForm.status" placeholder="请选择状态" clearable>
            <el-option label="草稿" :value="0" />
            <el-option label="进行中" :value="1" />
            <el-option label="已结束" :value="2" />
            <el-option label="已暂停" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
          <el-button type="success" @click="router.push('/activities/create')">
            <el-icon><Plus /></el-icon> 创建活动
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    
    <!-- 列表 -->
    <el-card class="table-card">
      <el-table
        v-loading="loading"
        :data="tableData"
        style="width: 100%"
        stripe
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="activityName" label="活动名称" min-width="150" />
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="activityType" label="活动类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getActivityTypeTag(row.activityType)">
              {{ getActivityTypeLabel(row.activityType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalStock" label="总库存" width="100" />
        <el-table-column prop="remainingStock" label="剩余库存" width="100" />
        <el-table-column prop="userLimit" label="每人限领" width="100" />
        <el-table-column prop="startTime" label="开始时间" width="180" />
        <el-table-column prop="endTime" label="结束时间" width="180" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button type="link" @click="viewActivity(row.id)">查看</el-button>
            <el-button v-if="row.status === 0" type="link" @click="editActivity(row.id)">编辑</el-button>
            <el-button v-if="row.status === 0" type="link" @click="startActivity(row.id)">开始</el-button>
            <el-button v-if="row.status === 1" type="link" style="color: #e6a23c" @click="pauseActivity(row.id)">暂停</el-button>
            <el-button v-if="row.status === 3" type="link" @click="resumeActivity(row.id)">恢复</el-button>
            <el-button v-if="row.status !== 2" type="link" style="color: #f56c6c" @click="endActivity(row.id)">结束</el-button>
          </template>
        </el-table-column>
      </el-table>
      
      <!-- 分页 -->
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
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { listActivities, updateActivityStatus } from '@/api/activity'

const router = useRouter()
const loading = ref(false)
const tableData = ref([])

const page = reactive({
  current: 1,
  size: 10,
  total: 0
})

const searchForm = reactive({
  activityName: '',
  status: null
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

const loadData = async () => {
  loading.value = true
  try {
    const res = await listActivities(page, searchForm)
    if (res.code === 200) {
      tableData.value = res.data.records || []
      page.total = res.data.total || 0
    }
  } catch (error) {
    console.error('加载活动列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.current = 1
  loadData()
}

const resetSearch = () => {
  searchForm.activityName = ''
  searchForm.status = null
  handleSearch()
}

const viewActivity = (id) => {
  router.push(`/activities/${id}`)
}

const editActivity = (id) => {
  router.push(`/activities/edit/${id}`)
}

const startActivity = (id) => {
  ElMessageBox.confirm('确认开始该活动吗？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    const res = await updateActivityStatus(id, 1)
    if (res.code === 200) {
      ElMessage.success('活动已开始')
      loadData()
    } else {
      ElMessage.error(res.message)
    }
  }).catch(() => {})
}

const pauseActivity = (id) => {
  ElMessageBox.confirm('确认暂停该活动吗？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await updateActivityStatus(id, 3)
    if (res.code === 200) {
      ElMessage.success('活动已暂停')
      loadData()
    } else {
      ElMessage.error(res.message)
    }
  }).catch(() => {})
}

const resumeActivity = (id) => {
  ElMessageBox.confirm('确认恢复该活动吗？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'info'
  }).then(async () => {
    const res = await updateActivityStatus(id, 1)
    if (res.code === 200) {
      ElMessage.success('活动已恢复')
      loadData()
    } else {
      ElMessage.error(res.message)
    }
  }).catch(() => {})
}

const endActivity = (id) => {
  ElMessageBox.confirm('确认结束该活动吗？', '提示', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    const res = await updateActivityStatus(id, 2)
    if (res.code === 200) {
      ElMessage.success('活动已结束')
      loadData()
    } else {
      ElMessage.error(res.message)
    }
  }).catch(() => {})
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.activity-list {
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