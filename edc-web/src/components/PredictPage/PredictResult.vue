<template>
  <div class="common-layout">
    <div class="page-container">
      <HeaderNav />
      <el-main class="PredictResult-main">
        <p style="font-size: 35px; font-weight: bold; color: #1e1a1a; text-shadow: 2px 2px 2px #ffcc66; display: flex; justify-content: center; margin-top: -5px;">
          EDC-Predict Result
        </p>
        <!-- 推荐说明：警示图标 + 文本，悬浮时显示详细提示 -->
        <div class="recommend-note" style="display:flex; justify-content:center; margin-bottom: 12px;">
          <el-tooltip placement="top" effect="dark">
            <template #content>
              <div class="tooltip-content">
                <p class="tooltip-title">Important Usage Instructions</p>
                <p class="tooltip-paragraph">
                  Please note that the overall prediction provided in the <b>Predict Result</b> column is derived from a model trained using 81 known endocrine-disrupting chemicals (EDCs).
                  Therefore, the learned perturbation patterns may not cover all possible modes of endocrine disruption.
                  The final assessment of a chemical should be based on an integrated interpretation of both the <b>knowledge graph</b> on the left and the <b>Predict Result</b> on the right.
                </p>
                <p class="tooltip-subtitle">When a chemical is predicted as an EDC:</p>
                <p class="tooltip-paragraph">
                  It indicates that the chemical is likely to exhibit endocrine-disrupting effects and that its perturbation pattern is similar to those observed among known EDCs.
                </p>
                <p class="tooltip-subtitle">When a chemical is predicted as a non-EDC:</p>
                <p class="tooltip-paragraph">
                  Users are strongly encouraged to carefully examine the perturbation pattern shown in the knowledge graph. If the chemical simultaneously perturbs molecular initiating events (MIEs), key events (KEs)
                  and adverse outcomes (AOs), and these events are connected through explicit causal relationships, the chemical may still be considered a potential EDC.
                  In such cases, the non-EDC prediction may indicate that the perturbation pattern of this chemical differs from those of known EDCs,
                  suggesting a potentially novel mode of endocrine disruption.
                </p>
              </div>
            </template>

            <div class="note-trigger" style="display:flex; align-items:center; gap:8px; cursor:default;">
              <el-icon><WarningFilled style="font-size:24px;"/></el-icon>
              <span class="note-text" style="font-weight:600; color:#333;">Recommended note for users</span>
            </div>
          </el-tooltip>
        </div>
        <el-divider />
        <!-- 传递 taskId 给子组件 -->
        <component :is="selectedComponent" :taskId="taskId" />
      </el-main>
    </div>
    <FooterNav />
  </div>
</template>

<script lang="ts" setup>


import { computed } from 'vue'
import PredictQualitative from "./PredictQualitative.vue";
import HeaderNav from "../HeaderNav.vue";
import FooterNav from "../FooterNav.vue";
import { WarningFilled } from '@element-plus/icons-vue';
import { useRoute } from 'vue-router'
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

/* 推荐说明样式 */
.recommend-note .note-trigger:hover .note-text {
  text-decoration: underline;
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
/* 添加到您的样式部分 */
.tooltip-content {
  max-width: 500px;
  padding: 10px;
  line-height: 1.5;
}

.tooltip-title {
  font-weight: bold;
  font-size: 14px;
  margin: 0 0 10px 0;
  color: #f5a623;
  border-bottom: 1px solid #eee;
  padding-bottom: 5px;
}

.tooltip-subtitle {
  font-weight: bold;
  font-size: 13px;
  margin: 12px 0 6px 0;
  color: #409eff;
}

.tooltip-paragraph {
  font-size: 12px;
  margin: 8px 0;
  line-height: 1.4;
  text-align: left;
}

.note-trigger:hover .note-text {
  color: #f5a623;
  text-decoration: underline;
}

</style>
