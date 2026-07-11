<script setup>
import { ref } from 'vue';
import axios from "axios";
import router from "@/router/index.js";
import { QuestionFilled, Search } from "@element-plus/icons-vue";
import { ElMessage, ElMessageBox } from "element-plus";

const SearchText = ref('');
const ifAD = ref('noAD');
const loading = ref(false);
const previousIfAD = ref(ifAD.value); // 记录上一次选项

// 新增推荐化合物数组，只显示名字
const recommendedCompounds = [
  { name: 'DEHP', smiles: 'CCCCC(CC)COC(=O)C1=CC=CC=C1C(=O)OCC(CC)CCCC' },
  { name: 'BPA', smiles: 'CC(C)(C1=CC=C(C=C1)O)C2=CC=C(C=C2)O' },
  { name: 'DINP', smiles: 'CC(C)CCCCCCOC(=O)C1=CC=CC=C1C(=O)OCCCCCCC(C)C' },
  { name: 'DIDP', smiles: 'CC(C)CCCCCCCOC(=O)C1=CC=CC=C1C(=O)OCCCCCCCC(C)C' },
  { name: 'Biphenyl', smiles: 'C1=CC=C(C=C1)C2=CC=CC=C2' },
];

// 点击推荐化合物，只填充输入框，不触发搜索
function fillSearchText(smiles) {
  SearchText.value = smiles;
}

const handleIfADChange = async (value) => {
  if (value === 'AD') {
    try {
      await ElMessageBox.confirm(
          'You have selected the \'with AD image\' option. The prediction will take a significantly longer time. Do you want to continue?',
          'Warning',
          {
            confirmButtonText: 'Confirm',
            cancelButtonText: 'Cancel',
            type: 'warning',
          }
      );
      // 用户点击确定，更新 previousIfAD
      previousIfAD.value = value;
    } catch (err) {
      // 用户点击取消，恢复之前的选项
      ifAD.value = previousIfAD.value;
    }
  } else {
    // 选择了 noAD，正常更新 previousIfAD
    previousIfAD.value = value;
  }
};

const handleSearch = async () => {
  const smiles = SearchText.value.trim();
  if (!smiles) {
    ElMessage.warning('Please input smiles');
    return;
  }

  loading.value = true; // 开始加载
  try {
    const res = await axios.post('/predict/task/submit', {
      smiles,
      ifAD: ifAD.value
    }, {
      timeout: 10000 // 10秒超时
    });

    if (res.data.success) {
      ElMessage.success('Prediction task submitted successfully!');
      router.push('/UserCount'); // 跳转用户任务页
    } else {
      ElMessage.error(res.data.message || 'Failed to submit prediction');
    }
  } catch (error) {
    if (error.code === 'ECONNABORTED') {
      ElMessage.error('Request timed out, please try again.');
    } else {
    if (error.response.data.message === '没有剩余预测次数') {
      ElMessage.error('You have no remaining prediction times.');
    } else {
      ElMessage.error(res.data.message || 'Failed to submit prediction');
    }
  }
    console.error(error);
  } finally {
    loading.value = false; // 结束加载
  }
}
</script>

<template>

  <div style="justify-content: center;display: flex;">
    <el-popover
        placement="bottom-start"
        title="Tips"
        :width="500"
        offset="20"
        trigger="hover"
        content="This platform performs predictions using the CPU. Calculating the Applicability Domain (AD) involves kernel functions, which makes generating AD images time-consuming and may affect the progress of subsequent prediction tasks.
We strongly recommend selecting the No AD Image option.
This can significantly speed up the prediction process while ensuring that the prediction results remain accurate and reliable."
    >
      <template #reference>
        <el-icon style="font-size: 20px;padding-right: 10px;padding-top: 8px">
          <QuestionFilled />
        </el-icon>
      </template>
    </el-popover>
    <el-input
        v-model="SearchText"
        style="max-width: 600px"
        placeholder="Please input smiles"
        size="large"
        @keyup.enter="handleSearch"
    >
      <template #prepend>
        <el-select
            v-model="ifAD"
            placeholder="Options"
            style="width: 170px"
            size="large"
            @change="handleIfADChange"
        >
          <el-option label="with AD image" value="AD" />
          <el-option label="no AD image" value="noAD" />
        </el-select>
      </template>
      <template #append>
        <el-button
            :icon="Search"
            :loading="loading"
            :disabled="loading"
            @click="handleSearch"
        />
      </template>
    </el-input>
  </div>
  <div style="justify-content: center;display: flex;">
    <div
        style="margin-top: 12px; color: #555; font-size: 14px; max-width: 600px; text-align: left;"
    >
      Try:
      <span
          v-for="compound in recommendedCompounds"
          :key="compound.name"
          @click="fillSearchText(compound.smiles)"
          style="cursor: pointer; color: #409EFF; text-decoration: underline; margin: 0 8px;"
          title="Click to fill input"
      >
    {{ compound.name }}
  </span>
    </div>
  </div>

</template>

<style scoped>

</style>
