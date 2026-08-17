<template>
  <div class="coupon-create">
    <el-card class="form-card">
      <template #header>
        <div class="card-header">
          <span>创建优惠券</span>
          <el-button @click="router.back()">返回</el-button>
        </div>
      </template>
      
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="120px"
        label-position="right"
      >
        <el-form-item label="优惠券名称" prop="couponName">
          <el-input v-model="form.couponName" placeholder="请输入优惠券名称" maxlength="50" show-word-limit />
        </el-form-item>
        
        <el-form-item label="优惠券类型" prop="couponType">
          <el-radio-group v-model="form.couponType">
            <el-radio :value="1">满减</el-radio>
            <el-radio :value="2">折扣</el-radio>
            <el-radio :value="3">代金券</el-radio>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item v-if="form.couponType === 1" label="优惠金额" prop="discountAmount">
          <el-input-number
            v-model="form.discountAmount"
            :min="0.01"
            :precision="2"
            :step="0.5"
            placeholder="请输入优惠金额"
          />
          <span style="margin-left: 10px;">元</span>
        </el-form-item>
        
        <el-form-item v-if="form.couponType === 1" label="最低消费" prop="minAmount">
          <el-input-number
            v-model="form.minAmount"
            :min="0"
            :precision="2"
            :step="1"
            placeholder="请输入最低消费金额"
          />
          <span style="margin-left: 10px;">元</span>
        </el-form-item>
        
        <el-form-item v-if="form.couponType === 2" label="折扣率" prop="discountRate">
          <el-input-number
            v-model="form.discountRate"
            :min="0.01"
            :max="0.99"
            :precision="2"
            :step="0.01"
            placeholder="请输入折扣率"
          />
          <span style="margin-left: 10px;">折</span>
        </el-form-item>
        
        <el-form-item label="关联活动" prop="activityId">
          <el-select
            v-model="form.activityId"
            placeholder="请选择关联活动（可选）"
            clearable
            filterable
            :loading="activityLoading"
            style="width: 400px"
          >
            <el-option
              v-for="item in activityOptions"
              :key="item.id"
              :label="item.activityName"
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
        
        <el-form-item label="有效期开始" prop="validStart">
          <el-date-picker
            v-model="form.validStart"
            type="datetime"
            placeholder="请选择有效期开始"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DDTHH:mm:ss"
          />
        </el-form-item>
        
        <el-form-item label="有效期结束" prop="validEnd">
          <el-date-picker
            v-model="form.validEnd"
            type="datetime"
            placeholder="请选择有效期结束"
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
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { generateCoupon } from '@/api/coupon'
import { listActivities } from '@/api/activity'

const router = useRouter()
const formRef = ref()
const submitting = ref(false)
const activityLoading = ref(false)
const activityOptions = ref([])

const form = reactive({
  couponName: '',
  couponType: 1,
  discountAmount: null,
  minAmount: null,
  discountRate: null,
  activityId: null,
  totalStock: 100,
  validStart: '',
  validEnd: ''
})

const rules = {
  couponName: [
    { required: true, message: '请输入优惠券名称', trigger: 'blur' },
    { min: 2, max: 50, message: '长度在2到50个字符', trigger: 'blur' }
  ],
  couponType: [
    { required: true, message: '请选择优惠券类型', trigger: 'change' }
  ],
  discountAmount: [
    { required: true, message: '请输入优惠金额', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '优惠金额必须大于0', trigger: 'blur' }
  ],
  minAmount: [
    { type: 'number', min: 0, message: '最低消费金额不能小于0', trigger: 'blur' }
  ],
  discountRate: [
    { required: true, message: '请输入折扣率', trigger: 'blur' },
    { type: 'number', min: 0.01, max: 0.99, message: '折扣率在0.01到0.99之间', trigger: 'blur' }
  ],
  totalStock: [
    { required: true, message: '请输入总库存', trigger: 'blur' },
    { type: 'number', min: 1, message: '总库存必须大于0', trigger: 'blur' }
  ],
  validStart: [
    { required: true, message: '请选择有效期开始', trigger: 'change' }
  ],
  validEnd: [
    { required: true, message: '请选择有效期结束', trigger: 'change' }
  ]
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const res = await generateCoupon(form)
        if (res.code === 200) {
          ElMessage.success('创建成功')
          router.push('/coupons')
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

// 加载活动列表作为关联选项
const loadActivityOptions = async () => {
  activityLoading.value = true
  try {
    const res = await listActivities({ current: 1, size: 100 }, {})
    if (res.code === 200 && res.data) {
      activityOptions.value = res.data.records || []
    }
  } catch (error) {
    console.error('加载活动列表失败:', error)
    ElMessage.warning('加载活动列表失败，关联活动功能暂不可用')
  } finally {
    activityLoading.value = false
  }
}

onMounted(() => {
  loadActivityOptions()
})
</script>

<style scoped>
.coupon-create {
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
  max-width: 400px;
}

:deep(.el-input-number) {
  width: 200px;
}

:deep(.el-date-editor) {
  width: 300px;
}
</style>