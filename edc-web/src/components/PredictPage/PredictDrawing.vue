<script setup>
import { ref, onMounted } from 'vue';
import axios from "axios";
import router from '../../router/index.js';
import { ElMessage } from "element-plus";

const loading = ref(false);
const ifAD = ref('noAD');

const Predict = async () => {
  if (loading.value) return; // 防止重复点击

  const ketcherFrame = document.getElementById("katcher");
  if (!ketcherFrame) {
    ElMessage.error('Ketcher frame not found');
    return;
  }

  const ketcher = ketcherFrame.contentWindow?.ketcher;
  if (!ketcher || typeof ketcher.getSmiles !== 'function') {
    ElMessage.error('Ketcher is not ready');
    return;
  }

  loading.value = true;

  try {
    const smiles = await ketcher.getSmiles();
    if (!smiles || smiles.trim() === '') {
      ElMessage.warning('Please draw a valid structure');
      loading.value = false;
      return;
    }

    // 调用后端接口提交任务
    const res = await axios.post('/predict/task/submit', {
      smiles,
      ifAD: ifAD.value
    }, {
      timeout: 10000 // 10秒超时
    });

    if (res.data.success) {
      ElMessage.success('Prediction task submitted successfully!');
      router.push('/UserCount'); // 跳转任务列表页
    } else {
      ElMessage.error(res.data.message || 'Failed to submit prediction');
    }
  } catch (error) {
    if (error.code === 'ECONNABORTED') {
      ElMessage.error('Request timed out, please try again.');
    } else {
      ElMessage.error('Failed to submit prediction');
    }
    console.error(error);
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  const ketcherFrame = document.getElementById("katcher");
  if (!ketcherFrame) return;

  ketcherFrame.onload = () => {
    const checkKetcherLoaded = setInterval(() => {
      const ketcher = ketcherFrame.contentWindow?.ketcher;
      if (ketcher && typeof ketcher.getSmiles === 'function') {
        clearInterval(checkKetcherLoaded);
        window.scrollTo(0, 0);
      }
    }, 100);
  };
});
</script>

<template>
  <div v-loading="loading" style="justify-content: center;display: flex;">
    <iframe id="katcher" src="/ketcher/standalone/index.html"
            style="width: 60%; min-height: 500px; border: none;"></iframe>
  </div>
  <div style="display: flex;justify-content: center;margin-top: 5px;">
    <el-popover
        placement="top"
        title="Tips:"
        :width="400"
        trigger="hover"
        content="Before making predictions, please ensure the structure is correct by using the 'Check Structure' button in the menu bar above."
    >
      <template #reference>
        <el-button
            type="primary"
            round
            size="large"
            :loading="loading"
            :disabled="loading"
            @click="Predict"
        >
          <p style="font-size: 16px">Click to predict</p>
        </el-button>
      </template>
    </el-popover>
  </div>
  <div style="justify-content: center;display: flex; margin-top: 5px;">
    <el-radio-group v-model="ifAD">
      <el-radio label="AD">With AD image</el-radio>
      <el-radio label="noAD">No AD image</el-radio>
    </el-radio-group>
  </div>
</template>

<style scoped>
html, body {
  height: 100%;
  overflow: hidden;
}
</style>
