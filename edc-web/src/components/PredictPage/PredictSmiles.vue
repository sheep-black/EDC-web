<script setup>
import { ref } from 'vue';
import axios from "axios";
const SearchText = ref('');
const ifAD = ref('noAD');
import router from "@/router/index.js";
import {InfoFilled, Search, Warning} from "@element-plus/icons-vue";
import { ElMessage } from "element-plus";

const handleSearch = async () => {
  const smiles = SearchText.value.trim();
  if (!smiles) {
    ElMessage.warning('Please input smiles');
    return;
  }

  try {
    const res = await axios.post('/predict/task/submit', {
      smiles,
      ifAD: ifAD.value
    });

    if (res.data.success) {
      router.push('/UserCount'); // 跳转用户任务页
    } else {
      ElMessage.error(res.data.message || 'Failed to submit prediction');
    }
  } catch (error) {
    console.error(error);
    ElMessage.error('Failed to submit prediction');
  }
}


</script>

<template>
  <div style="justify-content: center;display: flex;">
    <el-popover
        placement="bottom-start"
        title="Tips"
        :width="300"
        offset="20"
        trigger="hover"
        content="This platform uses kernel functions to calculate the Application Domains (ADs) of compounds and therefore takes a long time to draw graphs. If you want to get the prediction results quickly and do not need the AD images, please select the 'no AD image' option."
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
        <el-select v-model="ifAD" placeholder="Options" style="width: 170px" size="large">
          <el-option label="with AD image" value="AD" />
          <el-option label="no AD image" value="noAD" />
        </el-select>
      </template>
      <template #append>
        <el-button :icon="Search" @click="handleSearch" />
      </template>
    </el-input>
  </div>

</template>

<style scoped>

</style>
