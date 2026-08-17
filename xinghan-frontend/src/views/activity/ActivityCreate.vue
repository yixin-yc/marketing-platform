<template>
  <div class="activity-create">
    <el-card class="form-card">
      <template #header>
        <div class="card-header">
          <span>{{ isEdit ? '编辑活动' : '创建活动' }}</span>
          <el-button @click="router.back()">返回</el-button>
        </div>
      </template>
      
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        label-position="right"
        size="default"
      >
        <el-form-item label="活动名称" prop="activityName">
          <el-input v-model="form.activityName" placeholder="请输入活动名称" maxlength="50" show-word-limit />
        </el-form-item>
        
        <el-form-item label="活动描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            placeholder="请输入活动描述"
            :rows="4"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        
        <el-form-item label="活动类型" prop="activityType">
          <el-radio-group v-model="form.activityType">
            <el-radio :value="1">满减</el-radio>
            <el-radio :value="2">折扣</el-radio>
            <el-radio :value="3">赠品</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="关联优惠券" prop="couponId">
          <el-select v-model="form.couponId" placeholder="请选择关联优惠券" clearable filterable>
            <el-option
              v-for="item in couponOptions"
              :key="item.id"
              :label="item.couponName"
              :value="item.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="总库存" prop="totalStock">
          <el-input-number
            v-model="form.totalStock"
            :min="1"
            :max="99999999"
            placeholder="请输入总库存"
          />
        </el-form-item>
        
        <el-form-item label="每人限领" prop="userLimit">
          <el-input-number
            v-model="form.userLimit"
            :min="1"
            :max="100"
            placeholder="请输入每人限领数量"
          />
        </el-form-item>
        
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="form.startTime"
            type="datetime"
            placeholder="请选择开始时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="form.endTime"
            type="datetime"
            placeholder="请选择结束时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">提交</el-button>
          <el-button @click="resetForm">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createActivity, updateActivity, getActivity } from '@/api/activity'

const router = useRouter()
const route = useRoute()
const formRef = ref()
const submitting = ref(false)
const isEdit = ref(false)
const couponOptions = ref([])

const form = reactive({
  activityName: '',
  description: '',
  activityType: 1,
  couponId: null,
  totalStock: 100,
  userLimit: 1,
  startTime: '',
  endTime: ''
})

const rules = {
  activityName: [
    { required: true, message: '请输入活动名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在2到50个字符', trigger: 'blur' }
  ],
  activityType: [
    { required: true, message: '请选择活动类型', trigger: 'change' }
  ],
  totalStock: [
    { required: true, message: '请输入总库存', trigger: 'blur' },
    { type: 'number', min: 1, message: '总库存必须大于0', trigger: 'blur' }
  ],
  userLimit: [
    { required: true, message: '请输入每人限领数量', trigger: 'blur' },
    { type: 'number', min: 1, message: '每人限领数量必须大于0', trigger: 'blur' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ]
}

const loadActivityDetail = async (id) => {
  try {
    const res = await getActivity(id)
    if (res.code === 200) {
      const data = res.data
      Object.keys(form).forEach(key => {
        if (data[key] !== undefined) {
          form[key] = data[key]
        }
      })
    }
  } catch (error) {
    console.error('加载活动详情失败:', error)
    ElMessage.error('加载活动详情失败')
  }
}

const loadCoupons = async () => {
  // 模拟加载优惠券列表
  couponOptions.value = [
    { id: 1, couponName: '满100减20优惠券' },
    { id: 2, couponName: '8折优惠券' },
    { id: 3, couponName: '50元代金券' }
  ]
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        let res
        if (isEdit.value) {
          res = await updateActivity(form)
        } else {
          res = await createActivity(form)
        }
        
        if (res.code === 200) {
          ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
          router.push('/activities')
        } else {
          ElMessage.error(res.message)
        }
      } catch (error) {
        console.error('提交失败:', error)
        ElMessage.error('提交失败，请稍后重试')
      } finally {
        submitting.value = false
      }
    }
  })
}

const resetForm = () => {
  if (formRef.value) {
    formRef.value.resetFields()
  }
}

onMounted(() => {
  const id = route.params.id
  if (id) {
    isEdit.value = true
    loadActivityDetail(id)
  }
  loadCoupons()
})
</script>

<style scoped>
.activity-create {
  padding: 4px;
}

.form-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

:deep(.el-form-item) {
  margin-bottom: 22px;
}

:deep(.el-input) {
  max-width: 500px;
}

:deep(.el-textarea) {
  max-width: 500px;
}

:deep(.el-input-number) {
  width: 200px;
}

:deep(.el-date-editor) {
  width: 300px;
}
</style>