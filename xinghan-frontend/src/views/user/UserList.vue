<template>
  <div class="user-list">
    <el-card class="search-card">
      <el-form :model="searchForm" inline>
        <el-form-item label="用户名">
          <el-input v-model="searchForm.username" placeholder="请输入用户名" clearable />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="searchForm.phone" placeholder="请输入手机号" clearable />
        </el-form-item>
        <el-form-item label="会员等级">
          <el-select v-model="searchForm.userLevel" placeholder="请选择会员等级" clearable>
            <el-option label="普通" :value="1" />
            <el-option label="白银" :value="2" />
            <el-option label="黄金" :value="3" />
            <el-option label="钻石" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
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
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="150" />
        <el-table-column prop="userLevel" label="会员等级" width="100">
          <template #default="{ row }">
            <el-tag :type="getLevelTag(row.userLevel)">
              {{ getLevelLabel(row.userLevel) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="totalPoints" label="积分" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastLoginTime" label="最后登录时间" width="180" />
        <el-table-column prop="createTime" label="注册时间" width="180" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="text" @click="viewUser(row.id)">查看</el-button>
            <el-button type="text" @click="editUser(row.id)">编辑</el-button>
            <el-button type="text" style="color: #67c23a" @click="addPoints(row.id)">加积分</el-button>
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
    
    <!-- 加积分对话框 -->
    <el-dialog v-model="showPointsDialog" title="增加积分" width="400px">
      <el-form :model="pointsForm" label-width="80px">
        <el-form-item label="用户ID">
          <span>{{ pointsForm.userId }}</span>
        </el-form-item>
        <el-form-item label="积分数量">
          <el-input-number
            v-model="pointsForm.points"
            :min="1"
            :max="10000"
            placeholder="请输入积分"
          />
        </el-form-item>
        <el-form-item label="业务类型">
          <el-select v-model="pointsForm.businessType" placeholder="请选择业务类型">
            <el-option label="手动调整" value="MANUAL" />
            <el-option label="活动奖励" value="ACTIVITY" />
            <el-option label="系统补偿" value="SYSTEM" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showPointsDialog = false">取消</el-button>
        <el-button type="primary" :loading="pointsLoading" @click="handleAddPoints">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { listUsers, addPoints as addPointsApi } from '@/api/user'

const loading = ref(false)
const tableData = ref([])
const showPointsDialog = ref(false)
const pointsLoading = ref(false)

const page = reactive({
  current: 1,
  size: 10,
  total: 0
})

const searchForm = reactive({
  username: '',
  phone: '',
  userLevel: null
})

const pointsForm = reactive({
  userId: null,
  points: 100,
  businessType: 'MANUAL'
})

const getLevelLabel = (level) => {
  const map = { 1: '普通', 2: '白银', 3: '黄金', 4: '钻石' }
  return map[level] || '未知'
}

const getLevelTag = (level) => {
  const map = { 1: 'info', 2: 'primary', 3: 'warning', 4: 'danger' }
  return map[level] || ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await listUsers(page, searchForm)
    if (res.code === 200) {
      tableData.value = res.data.records || []
      page.total = res.data.total || 0
    }
  } catch (error) {
    console.error('加载用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  page.current = 1
  loadData()
}

const resetSearch = () => {
  searchForm.username = ''
  searchForm.phone = ''
  searchForm.userLevel = null
  handleSearch()
}

const viewUser = (id) => {
  ElMessage.info('查看用户详情')
}

const editUser = (id) => {
  ElMessage.info('编辑用户信息')
}

const addPoints = (userId) => {
  pointsForm.userId = userId
  pointsForm.points = 100
  showPointsDialog.value = true
}

const handleAddPoints = async () => {
  pointsLoading.value = true
  try {
    const res = await addPoints(
      pointsForm.userId,
      pointsForm.points,
      pointsForm.businessType
    )
    if (res.code === 200) {
      ElMessage.success('增加积分成功')
      showPointsDialog.value = false
      loadData()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    console.error('增加积分失败:', error)
    ElMessage.error('增加积分失败')
  } finally {
    pointsLoading.value = false
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.user-list {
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