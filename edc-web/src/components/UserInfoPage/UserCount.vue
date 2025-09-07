<template>
  <div class="common-layout">
    <div class="page-container">
      <HeaderNav />
      <el-main class="UserProfile-main">
        <p class="page-title">User Profile</p>

        <div class="profile-section">
          <div v-if="loading" class="loading-container">
            <el-skeleton :rows="4" animated />
          </div>
          <div v-else-if="error" class="error-container">
            <el-alert
                title="Failed to load user information"
                type="error"
                description="Please try refreshing the page or contact support if the problem persists."
                show-icon
                :closable="false"
            />
          </div>
          <div v-else>
            <el-descriptions title="User Information" :column="1" border>
              <el-descriptions-item label="Username">{{ userInfo.username }}</el-descriptions-item>
              <el-descriptions-item label="Email">{{ userInfo.email }}</el-descriptions-item>
              <el-descriptions-item label="Region">{{ userInfo.region }}</el-descriptions-item>
              <el-descriptions-item label="Remaining Predictions">
                <el-tag type="success" size="large">{{ userInfo.remainingPredictions }}</el-tag>
              </el-descriptions-item>
            </el-descriptions>

            <el-divider />

            <div class="task-list-section">
              <h3>
                Recent Prediction Tasks (Last 10)
                <el-popover
                    placement="right-start"
                    title="Tips"
                    :width="500"
                    offset="20"
                    trigger="hover"
                    content="You can view past prediction results without needing to predict the compounds again!"
                >
                  <template #reference>
                    <el-icon style="font-size: 20px; margin-left: 8px; cursor: pointer">
                      <QuestionFilled />
                    </el-icon>
                  </template>
                </el-popover>
              </h3>
              <div class="table-wrapper">
                <el-table
                    :data="taskList"
                    style="width: 100%"
                    v-loading="tasksLoading"
                    element-loading-text="Loading tasks..."
                    :empty-text="'No tasks found.'"
                >
                  <el-table-column prop="smiles" label="Input Smiles" min-width="400" />
                  <el-table-column prop="ifAD" label="With AD Image" min-width="200">
                    <template #default="{ row }">
                      <span>{{ row.ifAD === 'AD' ? 'Yes' : 'No' }}</span>
                    </template>
                  </el-table-column>
                  <el-table-column prop="status" label="Status" min-width="120">
                    <template #default="{ row }">
    <span :class="getStatusColor(row.status)">
      {{
        row.status === 'pending' ? 'Pending' :
            row.status === 'processing' ? 'Processing' :
                row.status === 'completed' ? 'Completed' :
                    row.status === 'timeout' ? 'Timeout' :
                        row.status === 'failed' ? 'Failed' : row.status
      }}
    </span>
                    </template>
                  </el-table-column>
                  <el-table-column label="Action" width="140">
                    <template #header>
                      <div style="display: flex; align-items: center;">
                        <span style="flex: 1;">Action</span>
                        <el-tooltip content="Refresh tasks" placement="top">
                          <el-button
                              type="text"
                              @click="fetchUserTasks"
                              :loading="tasksLoading"
                              circle
                          >
                            <el-icon style="font-size: 20px;"><Refresh /></el-icon>
                          </el-button>
                        </el-tooltip>
                      </div>
                    </template>
                    <template #default="{ row }">
                      <el-button
                          type="primary"
                          size="small"
                          :disabled="row.status !== 'completed'"
                          @click="viewResult(row.taskId)"
                      >
                        View Result
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </div>
          </div>
        </div>
      </el-main>
    </div>
    <FooterNav />
  </div>
</template>

<script lang="ts" setup>
import { ref, reactive, onMounted } from 'vue'
import router from '../../router'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'
import HeaderNav from '@/components/HeaderNav.vue'
import FooterNav from '@/components/FooterNav.vue'
import {QuestionFilled} from "@element-plus/icons-vue";

const loading = ref(true)
const error = ref(false)
const tasksLoading = ref(false)

const userInfo = reactive({
  username: '',
  email: '',
  region: '',
  remainingPredictions: 0,
})

const taskList = ref([])

const getStatusColor = (status: string) => {
  switch (status) {
    case 'completed':
      return 'status-completed'
    case 'failed':
      return 'status-failed'
    case 'processing':
      return 'status-processing'
    case 'pending':
      return 'status-pending'
    case 'timeout':
      return 'status-timeout'
    default:
      return ''
  }
}
const fetchUserInfo = async () => {
  loading.value = true
  error.value = false
  try {
    // 修改为您后端实际的API端点
    const response = await axios.get('/getUserInfoByToken', {
      headers: {
        Authorization: `Bearer ${localStorage.getItem('token')}`
      }
    })
    const data = response.data
    if (data.success) {
      const user = data.user
      userInfo.username = user.userName
      userInfo.email = user.email
      userInfo.region = user.region
      userInfo.remainingPredictions = user.predicttimes
      loading.value = false
    } else {
      throw new Error(data.message || 'Failed to get user information')
    }
  } catch (err) {
    console.error('Failed to fetch user info:', err)
    error.value = true
    loading.value = false
    ElMessage.error(err.message || 'Failed to load user information')
  }
}

const fetchUserTasks = async () => {
  tasksLoading.value = true
  try {
    // 后端接口路径改成 /predict/task/list
    const response = await axios.get('/predict/task/list')
    if (response.data.success) {
      taskList.value = response.data.tasks.map((t) => ({
        taskId: t.taskId,
        smiles: t.smiles,
        ifAD: t.ifAD,  // 补充ifAD字段映射
        submitTime: new Date(t.submitTime).toLocaleString(),
        status: t.status,
      }))
    } else {
      throw new Error(response.data.message || 'Failed to get tasks')
    }
  } catch (err) {
    console.error('Failed to fetch tasks:', err)
    ElMessage.error(err.message || 'Failed to load tasks')
  } finally {
    tasksLoading.value = false
  }
}

const viewResult = (taskId: number) => {
  router.push({ path: '/predictResult', query: { taskId } })
}

onMounted(async () => {
  await fetchUserInfo()
  await fetchUserTasks()
})
</script>

<style>
.UserProfile-main {
  background-image: url('../../assets/back-none.png');
  min-height: 80vh;
  min-width: 1080px;
  background-size: cover;
  background-position: center;
}

.page-title {
  font-size: 45px;
  margin-left: 6px;
  font-weight: bold;
  justify-content: center;
  display: flex;
  color: #1e1a1a;
  text-shadow: 2px 2px 2px #ffcc66;
}

.profile-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-top: 20px;
  width: 90%;
  max-width: 1200px;
  margin-left: auto;
  margin-right: auto;
}

.table-wrapper {
  overflow-x: auto;
  width: 100%;
  margin-top: 20px;
}

.loading-container,
.error-container {
  background-color: rgba(255, 255, 255, 0.9);
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  padding: 30px;
  width: 100%;
}

.task-list-section {
  margin-top: 30px;
  width: 100%;
}
.status-completed {
  color: #52c41a; /* 绿色 */
  font-weight: bold;
}

.status-failed {
  color: #f5222d; /* 红色 */
  font-weight: bold;
}

.status-processing {
  color: #1890ff; /* 淡蓝色 */
  font-weight: bold;
}

.status-pending {
  color: #faad14; /* 橙色 */
  font-weight: bold;
}

.status-timeout {
  color: #d46b08; /* 深橙色 */
  font-weight: bold;
}

</style>
