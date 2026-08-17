<!-- src/views/Dashboard.vue - 补充完整 -->
<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-cards">
      <el-col :xs="24" :sm="12" :lg="6" v-for="stat in stats" :key="stat.title">
        <el-card class="stat-card" shadow="hover">
          <div class="stat-content">
            <div class="stat-info">
              <div class="stat-title">{{ stat.title }}</div>
              <div class="stat-value">{{ stat.value }}</div>
              <div class="stat-change">
                <span :class="stat.changeType">{{ stat.change }}</span>
                <span class="stat-sub">{{ stat.sub }}</span>
              </div>
            </div>
            <div class="stat-icon" :style="{ background: stat.color }">
              <el-icon :size="24" color="#fff">
                <component :is="stat.icon" />
              </el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 图表区域 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="16">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>活动趋势</span>
              <el-radio-group v-model="trendType" size="small" @change="updateTrendChart">
                <el-radio-button value="week">周</el-radio-button>
                <el-radio-button value="month">月</el-radio-button>
              </el-radio-group>
            </div>
          </template>
          <div ref="trendChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card class="chart-card">
          <template #header>
            <span>活动类型分布</span>
          </template>
          <div ref="pieChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 最新活动 -->
    <el-row>
      <el-col :span="24">
        <el-card class="table-card">
          <template #header>
            <div class="card-header">
              <span>最新活动</span>
              <el-button type="primary" size="small" @click="router.push('/activities')">
                查看全部
              </el-button>
            </div>
          </template>
          <el-table :data="recentActivities" style="width: 100%" v-loading="loading">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="activityName" label="活动名称" min-width="150" />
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
            <el-table-column prop="startTime" label="开始时间" width="180" />
            <el-table-column label="操作" width="120" fixed="right">
              <template #default="{ row }">
                <el-button type="link" @click="router.push(`/activities/${row.id}`)">
                  查看
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick, reactive } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { listActivities } from '@/api/activity'
import { Collection, DataLine, Ticket, User } from '@element-plus/icons-vue'

const router = useRouter()
const loading = ref(false)
const trendType = ref('week')
const recentActivities = ref([])
const trendChartRef = ref(null)
const pieChartRef = ref(null)

let trendChart = null
let pieChart = null

const stats = reactive([
  { title: '总活动数', value: 0, change: '+12%', changeType: 'up', sub: '较上月', color: '#667eea', icon: 'Collection' },
  { title: '进行中活动', value: 0, change: '+5%', changeType: 'up', sub: '较上月', color: '#67c23a', icon: 'DataLine' },
  { title: '优惠券发放', value: 0, change: '+8%', changeType: 'up', sub: '较上月', color: '#e6a23c', icon: 'Ticket' },
  { title: '用户总数', value: 0, change: '+15%', changeType: 'up', sub: '较上月', color: '#f56c6c', icon: 'User' }
])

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

const initTrendChart = () => {
  if (!trendChartRef.value) return
  trendChart = echarts.init(trendChartRef.value)
  
  const option = getTrendOption('week')
  trendChart.setOption(option)
  
  window.addEventListener('resize', () => {
    trendChart?.resize()
  })
}

const getTrendOption = (type) => {
  const dataMap = {
    week: { x: ['周一', '周二', '周三', '周四', '周五', '周六', '周日'], data: [3, 5, 2, 8, 6, 4, 7] },
    month: { x: ['第1周', '第2周', '第3周', '第4周'], data: [12, 18, 15, 22] }
  }
  
  const trendData = dataMap[type] || dataMap.week
  
  return {
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: trendData.x,
      boundaryGap: false
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        name: '活动数',
        type: 'line',
        data: trendData.data,
        smooth: true,
        lineStyle: {
          color: '#667eea',
          width: 3
        },
        areaStyle: {
          color: {
            type: 'linear',
            x: 0,
            y: 0,
            x2: 0,
            y2: 1,
            colorStops: [
              { offset: 0, color: 'rgba(102, 126, 234, 0.3)' },
              { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
            ]
          }
        },
        symbol: 'circle',
        symbolSize: 8,
        itemStyle: {
          color: '#667eea'
        }
      }
    ]
  }
}

const updateTrendChart = () => {
  if (trendChart) {
    trendChart.setOption(getTrendOption(trendType.value))
  }
}

const initPieChart = () => {
  if (!pieChartRef.value) return
  pieChart = echarts.init(pieChartRef.value)
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center'
    },
    series: [
      {
        name: '活动类型',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        data: [
          { value: 15, name: '满减', itemStyle: { color: '#667eea' } },
          { value: 10, name: '折扣', itemStyle: { color: '#67c23a' } },
          { value: 8, name: '赠品', itemStyle: { color: '#e6a23c' } }
        ]
      }
    ]
  }
  
  pieChart.setOption(option)
  
  window.addEventListener('resize', () => {
    pieChart?.resize()
  })
}

const loadDashboardData = async () => {
  loading.value = true
  try {
    const res = await listActivities({ current: 1, size: 10 }, {})
    if (res.code === 200) {
      const data = res.data
      recentActivities.value = data.records || []
      
      // 更新统计数据
      stats[0].value = data.total || 0
      const activeCount = (data.records || []).filter(item => item.status === 1).length
      stats[1].value = activeCount
    }
  } catch (error) {
    console.error('加载仪表盘数据失败:', error)
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadDashboardData()
  nextTick(() => {
    initTrendChart()
    initPieChart()
  })
})
</script>

<style scoped>
.dashboard {
  padding: 4px;
}

.stat-cards {
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 12px;
}

.stat-card :deep(.el-card__body) {
  padding: 20px;
}

.stat-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stat-info {
  flex: 1;
}

.stat-title {
  font-size: 14px;
  color: #999;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}

.stat-change {
  font-size: 12px;
}

.stat-change .up {
  color: #67c23a;
}

.stat-change .down {
  color: #f56c6c;
}

.stat-change .stat-sub {
  color: #999;
  margin-left: 4px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.chart-container {
  width: 100%;
  height: 300px;
}

.table-card {
  border-radius: 12px;
}

:deep(.el-table) {
  border-radius: 8px;
}

:deep(.el-table th.el-table__cell) {
  background: #f5f7fa;
}
</style>