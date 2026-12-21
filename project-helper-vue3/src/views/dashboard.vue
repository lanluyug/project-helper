<template>
    <div class="dashboard-content">
    <!-- 常用工具 -->
    <div class="section-card section-card--tools">
      <div class="card-header">
        <div class="card-header-left">
          <el-icon class="header-icon"><Tools /></el-icon>
          <span class="card-title">常用工具</span>
        </div>
      </div>
      <div class="card-body">
        <div class="choise1">
          <div class="mode-cards">
            <div
              v-for="item in options"
              :key="item.value"
              class="mode-card"
              :class="{ active: choiseValue === item.value }"
              @click="choiseValue = item.value; optionChange(item.value)"
            >
              <el-tooltip :content="item.desc" placement="top" :show-after="300">
                <div class="mode-card-label">{{ item.label }}</div>
              </el-tooltip>
              <el-icon v-if="choiseValue === item.value" class="mode-card-check">
                <CircleCheckFilled />
              </el-icon>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 输入内容 -->
    <div class="section-card section-card--input">
      <div class="card-header">
        <div class="card-header-left">
          <el-icon class="header-icon header-icon-code"><EditPen /></el-icon>
          <span class="card-title">输入内容</span>
        </div>
        <button class="run-btn" @click="run">
          <el-icon class="run-btn-icon"><CaretRight /></el-icon>
          <span>运行</span>
        </button>
      </div>
      <div class="card-body card-body--fill">
        <div class="box">
          <Codemirror
            v-model="code"
            :style="{ height: '100%' }"
            :extensions="extensions"
            :autofocus="true"
            :disabled="false"
            @ready="handleClick('ready')"
            @change="handleClick('change')"
            @focus="handleClick('focus')"
            @blur="handleClick('blur')"
          />
        </div>
      </div>
    </div>

    <!-- 输出结果 -->
    <div class="section-card section-card--output">
      <div class="card-header">
        <div class="card-header-left">
          <el-icon class="header-icon header-icon-output"><Document /></el-icon>
          <span class="card-title">输出结果</span>
        </div>
        <el-button plain size="small" class="header-copy-btn"
                   @click="handleCopy"
                   v-copy="result">复制</el-button>
      </div>
      <div class="card-body">
        <div class="console">{{ result || '运行结果将显示在这里...' }}</div>
      </div>
    </div>
    </div>
  </template>
<script setup lang="ts" name="dashboard">
  import { onMounted, ref } from "vue";
  import { Codemirror } from "vue-codemirror";
  import { java } from "@codemirror/lang-java";
  import { oneDark } from "@codemirror/theme-one-dark";
  import axios from 'axios';
  import {copyText} from 'vue3-clipboard'
  import {ElMessage} from 'element-plus'
import { CircleCheckFilled, Tools, EditPen, Document, CaretRight } from '@element-plus/icons-vue'
  const code = ref(``);
  const options = ref([]);
  const result = ref(``)
  const optionDesc = ref(``)
  const choiseValue = ref(``);
  const extensions = [java(), oneDark];
  const handleClick = (type: string) => {
    console.log(type);
  };
  const optionChange = val => {
    console.log(val)
    optionDesc.value = options.value.filter(o => o.value === val)[0].desc
    console.log( options.value)
  }
  onMounted(() => {
    axios.get('/api/web/listMode')
      .then(response => {
        options.value = response.data.data
      })
      .catch(error => {
        console.error(error);
      });
  });
  const handleCopy = () => {
    if (result.value === '') {
      ElMessage.warning('请输入文本再复制');
      return
    }
    copyText(result.value, undefined, (error) => {
      if (error) {
        ElMessage.error(`复制失败: ${error} ！`);
      } else {
        ElMessage.success(`复制成功！`);
      }
    });
  }
  const exportList = [6]
  const run = () =>{
    if(choiseValue.value === ''){
      ElMessage.warning(`请选择运行模式！`);
      return
    }
    if(code.value === ''){
      ElMessage.warning(`请输入需要处理的内容！`);
      return
    }
    let param = {id: choiseValue.value, text: code.value};
    if(exportList.includes(Number(choiseValue.value))){
      axios({
        method: 'POST',
        url: '/api/web/export',
        // 设置 header 参数, 可以添加token
        // headers: {
        //   'Access-Control-Expose-Headers': 'Content-Disposition'
        // },
        responseType: 'arraybuffer', // 一定要设置响应类型，否则不能正确处理响应的数据
        data: param
      }).then(function (res) {
        let blob = new Blob([res.data], {
             type: 'application/pdf;charset=utf-8'
        })
        let downloadElement = document.createElement('a')
        let href = window.URL.createObjectURL(blob) // 创建下载的链接
        downloadElement.href = href
        downloadElement.download = res.headers["content-disposition"].split('filename=')[1] // 下载后文件名
        document.body.appendChild(downloadElement)
        downloadElement.click() // 点击下载
        document.body.removeChild(downloadElement) // 下载完成移除元素
        window.URL.revokeObjectURL(href) // 释放blob对象
      })
      return;
    }
    axios.post('/api/web/run', param)
      .then(response => {
        result.value = response.data.data.result
        console.log(response.data)
        copyText(result.value);
      })
      .catch(error => {
        console.error(error);
      });
    
  }
</script>
  <style>
  .dashboard-content {
    display: flex;
    flex-direction: column;
    height: 100%;
    gap: 14px;
  }

  /* ========== 分区卡片 ========== */
  .section-card {
    background: #fff;
    border-radius: 14px;
    box-shadow:
      0 1px 2px rgba(0, 0, 0, 0.04),
      0 4px 12px rgba(0, 0, 0, 0.05),
      0 8px 28px rgba(0, 0, 0, 0.04);
    overflow: hidden;
    transition: box-shadow 0.3s ease;
  }
  .section-card--tools {
    flex: none;
    height: fit-content;
    display: flex;
    flex-direction: column;
    min-height: 0;
  }
  .section-card--input {
    flex: 1;
    display: flex;
    flex-direction: column;
    min-height: 0;
  }
  .section-card--output {
    flex: 1;
    display: flex;
    flex-direction: column;
    min-height: 0;
  }
  .section-card:hover {
    box-shadow:
      0 1px 3px rgba(0, 0, 0, 0.05),
      0 6px 18px rgba(0, 0, 0, 0.07),
      0 12px 36px rgba(0, 0, 0, 0.05);
  }

  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 20px;
    background: linear-gradient(135deg, #f8fafc 0%, #eef1f5 100%);
    border-bottom: 1px solid #e8ecf1;
    flex-shrink: 0;
  }
  .card-header-left {
    display: flex;
    align-items: center;
    gap: 8px;
  }
  .header-icon {
    font-size: 18px;
    color: #409eff;
  }
  .header-icon-code {
    color: #7c3aed;
  }
  .header-icon-output {
    color: #059669;
  }
  .card-title {
    font-size: 14px;
    font-weight: 700;
    color: #1f2937;
    letter-spacing: 0.3px;
  }

  .card-body {
    padding: 20px;
  }
  .section-card--output .card-body {
    flex: 1;
    display: flex;
    flex-direction: column;
    min-height: 0;
  }
  .section-card--tools .card-body {
    flex: 0 0 auto;
    display: flex;
    flex-direction: column;
    min-height: 0;
  }
  .card-body--fill {
    padding: 0;
    flex: 1;
    display: flex;
    flex-direction: column;
    min-height: 0;
    overflow: hidden;
  }

  .header-copy-btn {
    font-size: 12px;
  }

  /* ========== 常用工具 ========== */
  .choise1 {
    display: flex;
    align-items: center;
    width: 100%;
    flex: 0 0 auto;
    min-height: 0;
  }
  .mode-cards {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
    flex: 0 0 auto;
    align-content: center;
  }
  .mode-card {
    position: relative;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    width: 110px;
    height: 46px;
    padding: 10px 8px;
    border: 2px solid #dcdfe6;
    border-radius: 10px;
    cursor: pointer;
    background: linear-gradient(135deg, #ffffff 0%, #f8fafc 100%);
    transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
    text-align: center;
    user-select: none;
  }
  .mode-card:hover {
    border-color: #409eff;
    background: linear-gradient(135deg, #ecf5ff 0%, #d9ecff 100%);
    box-shadow: 0 4px 20px rgba(64, 158, 255, 0.25);
    transform: translateY(-2px) scale(1.03);
  }
  .mode-card:active {
    transform: translateY(-2px) scale(0.97);
  }
  .mode-card.active {
    border-color: #409eff;
    background: linear-gradient(135deg, #ecf5ff 0%, #d9ecff 100%);
    box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.2), 0 4px 16px rgba(64, 158, 255, 0.3);
  }
  .mode-card-label {
    font-size: 13px;
    font-weight: 600;
    color: #303133;
  }
  .mode-card-check {
    position: absolute;
    top: 4px;
    right: 4px;
    font-size: 14px;
    color: #409eff;
  }

  /* ========== 运行按钮 ========== */
  .run-btn {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 8px 22px;
    border: none;
    border-radius: 24px;
    cursor: pointer;
    font-size: 14px;
    font-weight: 600;
    color: #fff;
    background: linear-gradient(135deg, #409eff 0%, #6366f1 100%);
    box-shadow: 0 2px 8px rgba(64, 158, 255, 0.35);
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
    user-select: none;
    outline: none;
    position: relative;
    overflow: hidden;
  }
  .run-btn::after {
    content: '';
    position: absolute;
    inset: 0;
    border-radius: 24px;
    background: linear-gradient(135deg, rgba(255,255,255,0.15) 0%, rgba(255,255,255,0) 100%);
    opacity: 0;
    transition: opacity 0.3s ease;
  }
  .run-btn:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 24px rgba(64, 158, 255, 0.45);
  }
  .run-btn:hover::after {
    opacity: 1;
  }
  .run-btn:active {
    transform: translateY(0) scale(0.96);
    box-shadow: 0 2px 6px rgba(64, 158, 255, 0.3);
  }
  .run-btn-icon {
    font-size: 14px;
    transition: transform 0.3s ease;
  }
  .run-btn:hover .run-btn-icon {
    transform: translateX(2px);
  }

  /* ========== 输入内容 ========== */
  .box {
    flex: 1;
    min-height: 0;
    border: none;
    border-radius: 0 0 14px 14px;
    overflow: hidden;
  }

  /* ========== 输出结果 ========== */
  .console {
    min-height: 0;
    height: 100%;
    overflow-y: auto;
    padding: 14px 16px;
    background: linear-gradient(135deg, #f9fafb 0%, #f3f4f6 100%);
    border: 1px solid #e5e7eb;
    border-radius: 8px;
    font-size: 13px;
    line-height: 1.6;
    color: #374151;
    word-break: break-all;
    white-space: pre-wrap;
    font-family: 'SF Mono', 'Fira Code', 'Menlo', monospace;
  }
  </style>
  
