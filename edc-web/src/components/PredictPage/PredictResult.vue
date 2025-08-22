<template>
  <div class="common-layout">
    <div class="page-container">
      <HeaderNav />
      <el-main class="PredictResult-main">
        <p style="font-size: 35px; font-weight: bold; color: #1e1a1a; text-shadow: 2px 2px 2px #ffcc66; display: flex; justify-content: center; margin-top: -5px;">
          EDC-Predict Result
        </p>
        <el-divider />
        <!-- 传递 taskId 给子组件 -->
        <component :is="selectedComponent" :taskId="taskId" />
      </el-main>
    </div>
    <FooterNav />
  </div>
</template>

<script lang="ts" setup>


import { ref ,computed} from 'vue'
import router from '../../router'
import PredictQualitative from "./PredictQualitative.vue";
import HeaderNav from "../HeaderNav.vue";
import FooterNav from "../FooterNav.vue";
import { useRoute } from 'vue-router'
const activeIndex = ref('2')
const selected = ref('Qualitative-Analysis')
const route = useRoute()
const rawTaskId = route.query.taskId;
const taskId = Array.isArray(rawTaskId) ? rawTaskId[0] : rawTaskId ?? '';

const selectedComponent = computed(() => PredictQualitative)
</script>

<style>
.flex-grow {
  flex-grow: 1;
}

.PredictResult-main{
  /* 设置图片作为背景 */
  background-image: url('../../assets/back-none.png');
  /* 背景设置为覆盖整个容器 */
  min-height: 80vh;
  min-width: 1080px;
  background-size: cover;
  background-position: center;
  /* //height: 500px; 根据需要设置高度 */
}

.footer {
  min-width: 1080px;
  margin-left: -8px;
  margin-right: -8px;
  margin-bottom: -8px;
  background-color: #2b5e8d;
  padding: 15px 0;
  text-align: center;
}

.footer-content {
  display: flex;
  justify-content: space-around;
  max-width: 1200px;
  margin: 0 auto;
}

.footer-section {
  flex: 1;
}

.footer-section h3 {
  font-size: 18px;
  margin-bottom: 10px;
}

.footer-section p {
  margin: 5px 0;
}

.footer-section ul {
  list-style-type: none;
  padding: 0;
}

.footer-section ul li {
  margin-bottom: 5px;
}

.footer-section ul li a {
  color: #ffffff;
  text-decoration: none;
}

.footer-section ul li a:hover {
  text-decoration: underline;
}


</style>
