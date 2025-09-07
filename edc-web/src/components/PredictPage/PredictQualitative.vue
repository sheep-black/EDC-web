<template>
  <!-- 加载提示文本 -->
  <div v-if="loading" style="display: flex; justify-content: center; align-items: center; height: 100vh;">
    <el-icon>
      <Loading />
    </el-icon>
    <span style="margin-left: 8px; font-size: 16px;">Loading...</span>
  </div>  <div v-else>
    <el-row :gutter="20"
            style="display: flex;justify-content: center; /* 水平居中 */align-items: flex-start; /* 垂直居中 */">
      <el-col :span="12" style="display: flex;justify-content: center;align-items: center;">
        <el-card style="width: 80%;height: 100%">
          <template #header>
            <div style="position: relative; height: 15px;">
              <strong>Input Smiles: </strong> {{ smiles }}
              <el-popover
                  placement="right-start"
                  title="Tips"
                  :width="350"
                  trigger="hover"
              >
                <template #reference>
                  <el-icon style="font-size: 20px; position: absolute; right: 0; top: 0; cursor: pointer;">
                    <InfoFilled />
                  </el-icon>
                </template>

                <div>
                  Click on the node to view detailed information.<br />
                  The detailed information on <strong>sensitive pathways</strong> can be downloaded and viewed in an <strong>Excel file</strong>.
                </div>
              </el-popover>

            </div>
          </template>
          <div ref="cyContainer" style="width: 100%;height:450px;"></div>
          <template #footer>
            <div style="display: flex;justify-content: center; /* 水平居中 */">
              <el-button @click="saveAsPNG">Save As PNG</el-button>
              <el-button @click="resultExport('runs.json')">Save As JSON</el-button>
              <el-button @click="resultExport('runs.xlsx')">Export Xlsx</el-button>
            </div>
          </template>
        </el-card>
      </el-col>
      <el-col :span="12" >
        <el-card style="width: 80%;height: 100%">
          <template #header>
            <div style="position: relative;">
                  <span>
                    <strong>
                      Information
                    </strong>
                    <el-popover
                        placement="right-start"
                        title="About Node"
                        :width="300"
                        trigger="hover"
                        content="Detailed information of predicted nodes">
                      <template #reference>
                        <el-icon style="font-size: 20px; position: absolute; right: 0; top: 0; cursor: pointer;">
                          <InfoFilled />
                        </el-icon>
                      </template>
                    </el-popover>
                  </span>

            </div>
          </template>
          <div>
            <p>
              <strong>
                Name:
              </strong>
              {{ clickNode ? clickNode.data().name  : ' ' }}
            </p>
            <p>
              <strong>
                Type:
              </strong>
              {{ clickNode ? clickNode.data().type : ' ' }}
            </p>
            <p>
              <strong>
                Node_id:
              </strong>
              {{ clickNode ? clickNode.data().id : ' ' }}
            </p>
            <p>
              <strong>
                MOA:
              </strong>
              {{ clickNode ? clickNode.data().moa  : ' ' }}
            </p>
            <p>
              <strong>
                Node-Type:
              </strong>
              {{ clickNode ? clickNode.data().nodetype  : ' ' }}
            </p>
            <p>
              <strong>
                Qualitative Activity:
              </strong>
              {{ clickNode ? clickNode.data().activity : ' ' }}
            </p>
            <p>
              <strong>Qualitative AD:</strong>
              {{ clickNode ? clickNode.data().qualitativeAD  : ' ' }}
            </p>
            <p v-if="clickNode && clickNode.data().quantitativeActivity !== undefined">
              <strong>Quantitative Activity:</strong>
              {{ Number(clickNode.data().quantitativeActivity).toFixed(4) }} NOAEL values (mg/kg bw/day)
            </p>
            <p v-if="clickNode && clickNode.data().quantitativeAD !== undefined">
              <strong>Quantitative AD:</strong>
              {{ clickNode.data().quantitativeAD }}
            </p>
            <el-divider v-if="ifAD === 'AD'">
              <p>Application domain (image)</p>
            </el-divider>
            <div v-if="ifAD === 'AD'" style="display: flex; gap: 20px; justify-content: center; align-items: center;">
              <el-image
                  v-if="eventImageSrcDX"
                  :src="eventImageSrcDX"
                  :fit="'fill'"
                  class="event-image"
                  style="width: 200px; height: 200px;"
              />
              <el-image
                  v-if="eventImageSrcDL"
                  :src="eventImageSrcDL"
                  :fit="'fill'"
                  class="event-image"
                  style="width: 200px; height: 200px;"
              />
            </div>
          </div>
          <template #footer>
            <strong style="display: grid;place-items: center start; /* 水平和垂直居中 */">
              Predict Result :  {{ PreReslut }}<br>
              Sensitive AO :  {{sEvent}}({{sEventName}})
            </strong>
          </template>
        </el-card>
      </el-col>
    </el-row>
    <el-tooltip class="item" effect="dark" content="Click to view detailed introduction document" placement="left">
      <el-button
          type="info"
          :icon="Document"
          circle
          size="large"
          style="position: fixed; right: 15px; bottom: 20%;box-shadow: 0 8px 12px rgba(0, 0, 0, 0.2);font-size: 20px;"
          @click="openDrawer"
      />
    </el-tooltip>
    <el-drawer
        v-model="drawer"
        title="Introduction"
        size="400px"
    >
      <div>
        <p>
          <strong>
            Pink Diamond Shaped:
          </strong>
          <p>
            Node type is MIE
          </p>
        </p>
        <p>
          <strong>
            Light Blue Circular Shaped:
          </strong>
          <p>
            Node type is AO
          </p>
        </p>
        <p>
          <strong>
            Deep Blue Rectangle Shaped:
          </strong>
          <p>
            Node type is KE
          </p>
        </p>
        <p>
          <strong>
            Red Highlight:
          </strong>
          <p>
            The node is active
          </p>
        </p>
        <p>
          <strong>
            Black Solid Line:
          </strong>
          <p>
            Biological plausibility is High
          </p>
        </p>
        <p>
          <strong>
            Gray Dashed Line:
          </strong>
          <p>
            Biological plausibility is Moderate
          </p>
        </p>
      </div>
    </el-drawer>
  </div>

</template>

<script  setup>

import {computed, nextTick, onMounted, ref, watch} from 'vue'
import {useRoute} from 'vue-router';
import axios from "axios";
import cytoscape from "cytoscape";
import {ElMessage} from "element-plus";
import {Document} from "@element-plus/icons-vue";
const AOP_Data = ref([]);
const loading = ref(true); // 用于控制加载状态
const smiles = ref('');
const encodedSmiles = computed(() => encodeURIComponent(smiles.value));
const cyContainer = ref(null);
const elements = ref([]);
const Node_Info=ref('0');
const cySucess=ref(true)
const clickNode = ref(null);
const PreReslut=ref('');
const cy = ref(null); // 用于存储 Cytoscape 实例
const drawer=ref(false);
const sEvent=ref('');
const sEventName=ref('');
const eventImageSrcDX = ref('');
const eventImageSrcDL = ref('');
const encodedSmilesRef = ref('');
const props = defineProps({
  taskId: {
    type: String,
    required: true
  }
})
const ifAD = ref('');

const getEdgeWidth = (WOE) => {
  switch (WOE) {
    case 'high':
      return 6;
    case 'moderate':
      return 3;
    case 'low':
      return 1;
    default:
      return 1;
  }
};
const openDrawer = () => {
  drawer.value=true
};

const saveAsPNG = () => {
  const pngData = cy.value.png({quality:1,full:true,bg:'white' }); // 设置 scale 参数来提高分辨率
  const link = document.createElement('a');
  link.href = pngData; // 将 PNG 数据作为链接
  link.download = 'graph.png'; // 设置文件名
  document.body.appendChild(link);
  link.click(); // 触发下载
  document.body.removeChild(link); // 下载后移除链接
};
const resultExport = async (fileName) => {
  const PreType = 'DX'; // 设置当前预测类型
  const url = `/downloadPredict?PreType=${PreType}&smiles=${encodedSmiles.value}&fileName=${fileName}`;
  try {
    const response = await axios.get(url, { responseType: 'blob' });
    const downloadUrl = window.URL.createObjectURL(new Blob([response.data]));
    const link = document.createElement('a');
    link.href = downloadUrl;
    link.setAttribute('download', fileName); // 设置下载文件名
    document.body.appendChild(link);
    link.click(); // 触发下载
    link.remove(); // 移除链接元素
    window.URL.revokeObjectURL(downloadUrl);
  } catch (error) {
    console.error('Error downloading file:', error);
  }

};
const getEventImage = async (id) => {
  if (ifAD.value === 'AD' && clickNode.value) {

    const hasQuantitativeAD = clickNode.value.data().quantitativeAD;
    if (hasQuantitativeAD) {
      const PreTypes = ['DX', 'DL'];
      const urls = await Promise.all(PreTypes.map(async (preType) => {
        const getImageUrl = `/getEventImage?PreType=${preType}&smiles=${encodedSmiles.value}&id=${id}`;
        const response = await axios.get(getImageUrl, { responseType: 'blob' });
        return URL.createObjectURL(response.data);
      }));
      eventImageSrcDX.value = urls[0];
      eventImageSrcDL.value = urls[1];
      console.log('DX image URL:', urls[0]);
      console.log('DL image URL:', urls[1]);
    } else {
      const getImageUrl = `/getEventImage?PreType=DX&smiles=${encodedSmiles.value}&id=${id}`;
      const response = await axios.get(getImageUrl, { responseType: 'blob' });
      eventImageSrcDX.value = URL.createObjectURL(response.data);
      eventImageSrcDL.value = '';
    }
  }
};



const fetchPredictionResult = async () => {
  loading.value = true
  try {
    const response = await axios.get(`/predict/task/${props.taskId}`, {
      headers: {
        Authorization: `Bearer ${localStorage.getItem('token')}`
      }
    })
    if (response.data.success) {
      const task = response.data.task
      if (task.status !== 'completed') {
        ElMessage.warning('Prediction task is not completed yet, please wait.')
        loading.value = false
        return
      }
      smiles.value = task.smiles
      ifAD.value = task.ifAD

      const resultObject = JSON.parse(task.resultData)
      AOP_Data.value = resultObject.gcnAOPData
      Node_Info.value = resultObject.info
      sEvent.value = resultObject.sEvent
      sEventName.value = Node_Info.value[sEvent.value]?.Name || ''
      PreReslut.value = resultObject.EDCs === 1 ? 'EDC' : 'no-EDC'

      fetchData()

    } else {
      ElMessage.error(response.data.message || 'Failed to fetch prediction result')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('Error fetching prediction result')
  } finally {
    loading.value = false
  }
}

watch(() => props.taskId, (newVal) => {
  if (newVal) {
    fetchPredictionResult()
  }
})

// 转换数据格式并设置元素
const fetchData = () => {
  const nodes = [];
  const edges = [];
  const nodeSet = new Set();
  const outgoingEdges = new Map(); // 记录每个节点的出度
  const incomingEdges = new Map(); // 记录每个节点的入度

  // 初始化节点和边
  AOP_Data.value.forEach(row => {
    if (!nodeSet.has(row.source)) {
      if(row.source !== "EDCs"){//跳过EDCs
        nodes.push({ data: { id: row.source } });
        nodeSet.add(row.source);
        outgoingEdges.set(row.source, 0);
        incomingEdges.set(row.source, 0);
      }

    }
    if (!nodeSet.has(row.target)) {
      nodes.push({ data: { id: row.target } });
      nodeSet.add(row.target);
      outgoingEdges.set(row.target, 0);
      incomingEdges.set(row.target, 0);
    }
    const width = getEdgeWidth(row.WOE);
    if (row.source !== "EDCs" && row.value === 1) {
      edges.push({
        data: {
          value: row.value,
          source: row.source,
          target: row.target,
          width: width
        }
      });
    }

  });

  // 根据 Node_Act 设置节点的活性
  nodes.forEach(node => {
    const activityStatus = Node_Info.value[node.data.id].qualitativeActivity;
    node.data.activity = activityStatus === 0 ? 'inactive' : 'active';
    node.data.moa = Node_Info.value[node.data.id].MOA;
    node.data.name = Node_Info.value[node.data.id].Name;
    node.data.nodetype = Node_Info.value[node.data.id]['Node-type'];
    node.data.type = Node_Info.value[node.data.id].Type;
    // 新增字段
    // node.data.qualitativeActivity = Node_Info.value[node.data.id].qualitativeActivity;
    node.data.qualitativeAD = Node_Info.value[node.data.id].qualitativeAD;
    if ('quantitativeActivity' in Node_Info.value[node.data.id]) {
      node.data.quantitativeActivity = Node_Info.value[node.data.id].quantitativeActivity;
    }
    if ('quantitativeAD' in Node_Info.value[node.data.id]) {
      node.data.quantitativeAD = Node_Info.value[node.data.id].quantitativeAD;
    }
  });

  elements.value = [...nodes, ...edges];
};

onMounted(async () => {

  try {
    if (props.taskId) {
      await fetchPredictionResult()
    }

    // 等待DOM更新后初始化cytoscape
    await nextTick();

    cy.value = cytoscape({
      container: cyContainer.value, // 使用 ref 引用的容器
      elements: elements.value,
      style: [
        {
          selector: 'node[type="AO"][activity="active"]', // 选择 type 为 AO且活性 的节点
          style: {
            'shape': 'ellipse',
            'background-color': '#ff8e8e',
            'label': 'data(id)',
            'text-valign': 'center',
            'text-halign': 'center',
            'color': '#2c2c2c',
            'font-size': '30px',
            'font-weight': 'bold',
            'width': '200px',
            'height': '100px',
            'text-wrap': 'wrap',
            'text-max-width': '140px',
            'border-width': '8px',
            'border-color': '#2c2c2c',
          }
        },
        {
          selector: 'node[type="AO"][activity="inactive"]', // 选择 type 为 AO且活性 的节点
          style: {
            'shape': 'ellipse',
            'background-color': '#73cfff',
            'label': 'data(id)',
            'text-valign': 'center',
            'text-halign': 'center',
            'color': '#2c2c2c',
            'font-size': '30px',
            'font-weight': 'bold',
            'width': '200px',
            'height': '100px',
            'text-wrap': 'wrap',
            'text-max-width': '140px',
            'border-width': '8px',
            'border-color': '#2c2c2c', // 根据活性设置边框颜色
          }
        },

        {
          selector: 'node[type="MIE"][activity="active"]', // 选择 type 为 start 的节点
          style: {
            'shape': 'diamond',  //
            'background-color': '#ff8e8e',
            'label': 'data(id)',
            'text-valign': 'center',
            'text-halign': 'center',
            'color': '#2c2c2c',  // 黑色文本
            'font-size': '30px', // 增大字体大小
            'font-weight': 'bold', // 加粗字体
            'width': '320px',
            'height': '150px',
            'text-wrap': 'wrap',
            'text-max-width': '120px', // 限制文本最大宽度
            'border-width': '8px',  // 设置边框宽度
            'border-color': '#2c2c2c',
          }
        },
        {
          selector: 'node[type="MIE"][activity="inactive"]', // 选择 type 为 start 的节点
          style: {
            'shape': 'diamond',  //
            'background-color': '#f5d6ff',
            'label': 'data(id)',
            'text-valign': 'center',
            'text-halign': 'center',
            'color': '#2c2c2c',  // 黑色文本
            'font-size': '30px', // 增大字体大小
            'font-weight': 'bold', // 加粗字体
            'width': '320px',
            'height': '150px',
            'text-wrap': 'wrap',
            'text-max-width': '120px', // 限制文本最大宽度
            'border-width': '8px',  // 设置边框宽度
            'border-color': '#2c2c2c',
          }
        },
        {
          selector: 'node[type="KE"][activity="active"]', // 选择 type 为 KE 的节点
          style: {
            'background-color': '#ff8e8e',
            'label': 'data(id)',
            'text-valign': 'center',
            'text-halign': 'center',
            'color': '#2c2c2c',  // 黑色文本
            'font-size': '30px', // 增大字体大小
            'font-weight': 'bold', // 加粗字体
            'width': '180px',
            'height': '100px',
            'shape': 'round-rectangle', // 设置为圆角矩形
            'text-wrap': 'wrap',
            'text-max-width': '140px', // 限制文本最大宽度
            'border-width': '8px',  // 设置边框宽度
            'border-color': '#2c2c2c',
            'border-radius': '20px', // 设置圆角半径
          }
        },
        {
          selector: 'node[type="KE"][activity="inactive"]', // 选择 type 为 KE 的节点
          style: {
            'background-color': '#7eabd2',
            'label': 'data(id)',
            'text-valign': 'center',
            'text-halign': 'center',
            'color': '#2c2c2c',  // 黑色文本
            'font-size': '30px', // 增大字体大小
            'font-weight': 'bold', // 加粗字体
            'width': '180px',
            'height': '100px',
            'shape': 'round-rectangle', // 设置为圆角矩形
            'text-wrap': 'wrap',
            'text-max-width': '140px', // 限制文本最大宽度
            'border-width': '8px',  // 设置边框宽度
            'border-color': '#2c2c2c',
            'border-radius': '20px', // 设置圆角半径
          }
        },
        {
          selector: `node[id="${sEvent.value}"]`,
          style: {
            'background-color': '#d4f155',
            'label': 'data(id)',
            'text-valign': 'center',
            'text-halign': 'center',
            'color': '#2c2c2c',
            'font-size': '30px',
            'font-weight': 'bold',
            'width': '210px',
            'height': '170px',
            'shape': 'star',
            'text-wrap': 'wrap',
            'text-max-width': '140px',
            'border-width': '8px',
            'border-color': '#2c2c2c',
            'border-radius': '20px',
          }
        },
        {
          selector: 'edge',
          style: {
            'width': 'data(width)',
            'line-color': '#464646',
            'target-arrow-shape': 'triangle', // 添加箭头
            'target-arrow-color': '#424242', // 箭头颜色
            'curve-style': 'bezier', // 使用贝塞尔曲线
            'line-style': function(ele) {
              const value = ele.data('value');
              return value === 0 ? 'dotted' :
                  value === 0.5 ? 'dashed' :
                      'solid'; // 默认实线
            },
            'dash-pattern':'10 1',
            'opacity': 'data(value)',
          }
        }
      ],
      wheelSensitivity: 0.2 // 调整滚轮缩放的灵敏度
    });
    const defaultNode = cy.value.getElementById(sEvent.value);
    if (defaultNode && defaultNode.nonempty()) {
      clickNode.value = defaultNode; // 赋值选中节点
      getEventImage(sEvent.value);   // 加载对应图片
    }
    // 添加节点点击事件监听器
    cy.value.on('tap', 'node', function(evt){
      clickNode.value = evt.target;
      getEventImage(clickNode.value.data().id)
    });
// 根据节点类型分组
    const keNodes = cy.value.nodes('[type="KE"]');
    const mieNodes = cy.value.nodes('[type="MIE"]');
    const aoNodes = cy.value.nodes('[type="AO"]');

// 定义统一圆心坐标（你可以根据容器大小调整）
    const centerX = 800; // 画布中心X坐标（示例）
    const centerY = 600; // 画布中心Y坐标（示例）
    const center = { x: centerX, y: centerY };

// 定义不同类别节点的半径，形成同心圆
    const radiusKE = 400;
    const radiusMIE = 600;
    const radiusAO = 1600;
    // 对 KE 节点布局
    keNodes.layout({
      name: 'circle',
      fit: false,
      radius: radiusKE,
      center: center,
      avoidOverlap: true,
      animate: false,
      animationDuration: 1000,
    }).run();

    // 对 MIE 节点布局
    mieNodes.layout({
      name: 'circle',
      fit: false,
      radius: radiusMIE,
      center: center,
      avoidOverlap: true,
      animate: false,
      animationDuration: 1000,
    }).run();

    // 对 AO 节点布局
    aoNodes.layout({
      name: 'circle',
      fit: false,
      radius: radiusAO,
      center: center,
      avoidOverlap: true,
      animate: false,
      animationDuration: 1000,
    }).run();

    // 调整视图以适应所有节点
    cy.value.fit();

    cySucess.value = true;
  } catch (error) {
    console.error('获取数据失败:', error);
    ElMessage({
      showClose: true,
      message: 'Oops! Prediction error, please try again later.',
      type: 'error',
      duration: 0,
    });
  }
});

</script>

<style>
.el-loading-spinner .el-loading-text {
  color: var(--el-color-primary);
  font-size: 14px;
  margin: 3px 0;
}
.el-carousel__item:nth-child(2n) {
  background-color: #c1d8f6;
}

.el-carousel__item:nth-child(2n + 1) {
  background-color: #f3f3f3;
}
.event-image{
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2); /* 设置阴影 */
  border-radius: 8px; /* 可选：设置圆角 */
  object-fit: fill; /* 适应容器 */
}

</style>
