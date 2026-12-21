<template>
  <div class="markdown-editor">
    <div class="section-card">
      <div class="card-header">
        <div class="card-header-left">
          <el-icon class="header-icon"><EditPen /></el-icon>
          <span class="card-title">Markdown编辑器</span>
        </div>
        <div class="card-header-right">
          <el-input v-model="fileName" placeholder="文件名" size="small" class="name-input" clearable />
          <button class="tool-btn" @click="saveMd" title="保存为 .md 文件">
            <el-icon><Download /></el-icon>
            <span>保存.md</span>
          </button>
          <button class="tool-btn" :disabled="exporting" @click="exportFile('pdf')" title="Markdown转PDF">
            <el-icon><Document /></el-icon>
            <span>{{ exporting === 'pdf' ? '转换中...' : '转PDF' }}</span>
          </button>
          <button class="tool-btn" :disabled="!!exporting" @click="exportFile('word')" title="Markdown转Word">
            <el-icon><Document /></el-icon>
            <span>{{ exporting === 'word' ? '转换中...' : '转Word' }}</span>
          </button>
        </div>
      </div>
      <div class="card-body">
        <!-- 编辑区 -->
        <div class="editor-pane">
          <Codemirror v-model="content" :extensions="extensions" class="code-editor" />
        </div>
        <!-- 预览区 -->
        <div class="preview-pane">
          <div class="markdown-body" v-html="renderedHtml"></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts" name="markdown-editor">
import { computed, onMounted, ref, watch } from 'vue';
import { Codemirror } from 'vue-codemirror';
import { markdown } from '@codemirror/lang-markdown';
import { oneDark } from '@codemirror/theme-one-dark';
import { marked } from 'marked';
import axios from 'axios';
import { ElMessage } from 'element-plus';
import { EditPen, Download, Document } from '@element-plus/icons-vue';

const DEFAULT_CONTENT = `# Markdown 编辑器

支持 **加粗**、*斜体*、\`行内代码\`、[链接](https://example.com) 等常用语法。

## 代码块

\`\`\`java
public static void main(String[] args) {
    System.out.println("Hello, Markdown!");
}
\`\`\`

## 列表

- 无序列表项一
- 无序列表项二

1. 有序列表项一
2. 有序列表项二

## 引用与表格

> 这是一段引用文字

| 列一 | 列二 | 列三 |
| ---- | ---- | ---- |
| a    | b    | c    |

左侧编辑，右侧实时预览；工具栏支持保存 .md、导出 PDF 与 Word。
`;

// 本地草稿持久化，刷新页面不丢内容
const DRAFT_KEY = 'md-editor-draft';

const fileName = ref('');
const content = ref(DEFAULT_CONTENT);
const extensions = [markdown(), oneDark];
// '' 表示空闲，'pdf'/'word' 表示对应导出进行中
const exporting = ref<'' | 'pdf' | 'word'>('');
// HTML转Word已从listMode隐藏，但后端仍保留导出能力；此处使用其稳定枚举序号
const WORD_TOOL_ID = 11;
// 后端工具ID：HTML转PDF从listMode按名称查找，避免硬编码ordinal
const toolIds = ref<Record<string, number>>({});

const renderedHtml = computed(() => {
  try {
    return marked.parse(content.value, { async: false }) as string;
  } catch (e) {
    console.error(e);
    return '<p style="color:#f56c6c">渲染出错，请检查Markdown语法</p>';
  }
});

watch(content, value => {
  localStorage.setItem(DRAFT_KEY, value);
});

onMounted(() => {
  const draft = localStorage.getItem(DRAFT_KEY);
  if (draft !== null && draft.trim() !== '') {
    content.value = draft;
  }
  axios.get('/api/web/listMode')
    .then(response => {
      const list: { value: number; label: string }[] = response.data.data || [];
      const map: Record<string, number> = {};
      list.forEach(item => { map[item.label] = item.value; });
      toolIds.value = map;
    })
    .catch(error => {
      console.error(error);
      ElMessage.error('获取后端工具列表失败，导出功能不可用');
    });
});

/**
 * 导出文档使用的内嵌样式（同时约束PDF与Word的排版）
 */
const DOC_CSS = `
body { font-family: "Microsoft YaHei", "PingFang SC", Arial, sans-serif; line-height: 1.8; color: #333; padding: 24px; }
h1, h2, h3, h4 { margin: 1.2em 0 0.6em; }
h1 { font-size: 1.8em; border-bottom: 2px solid #409eff; padding-bottom: 8px; }
h2 { font-size: 1.4em; border-bottom: 1px solid #e8e8e8; padding-bottom: 6px; }
p { margin: 0.6em 0; }
pre { background: #f6f8fa; padding: 12px; border-radius: 6px; overflow-x: auto; }
code { background: #f6f8fa; padding: 2px 4px; border-radius: 3px; font-family: Consolas, "Courier New", monospace; }
pre code { background: none; padding: 0; }
blockquote { border-left: 4px solid #409eff; margin: 0.8em 0; padding: 4px 16px; color: #666; background: #f8f8f8; }
table { border-collapse: collapse; margin: 0.8em 0; }
th, td { border: 1px solid #ddd; padding: 6px 12px; }
th { background: #f6f8fa; }
img { max-width: 100%; }
a { color: #409eff; }
`;

/**
 * 拼装带样式的完整HTML文档，作为后端PDF/Word转换的输入
 */
const buildHtml = () => {
  const title = fileName.value || 'document';
  return `<!DOCTYPE html>\n<html>\n<head>\n<meta charset="utf-8"/>\n<title>${escapeHtml(title)}</title>\n`
    + `<style>${DOC_CSS}</style>\n</head>\n<body>\n${renderedHtml.value}\n</body>\n</html>`;
};

const escapeHtml = (s: string) => s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');

/**
 * 触发浏览器下载
 */
const downloadBlob = (data: ArrayBuffer, contentType: string, fileName: string) => {
  const blob = new Blob([data], { type: contentType });
  const downloadElement = document.createElement('a');
  const href = window.URL.createObjectURL(blob);
  downloadElement.href = href;
  downloadElement.download = fileName;
  document.body.appendChild(downloadElement);
  downloadElement.click();
  document.body.removeChild(downloadElement);
  window.URL.revokeObjectURL(href);
};

/**
 * 保存为本地 .md 文件（纯前端Blob下载）
 */
const saveMd = () => {
  if (!content.value.trim()) {
    ElMessage.warning('编辑器内容为空');
    return;
  }
  const name = (fileName.value || 'document').replace(/[\\/:*?"<>|]/g, '_');
  downloadBlob(new TextEncoder().encode(content.value), 'text/markdown;charset=utf-8', `${name}.md`);
  ElMessage.success('已保存为Markdown文件！');
};

/**
 * 导出PDF/Word：渲染后的HTML交给后端 /web/export 处理
 */
const exportFile = (kind: 'pdf' | 'word') => {
  if (!content.value.trim()) {
    ElMessage.warning('编辑器内容为空');
    return;
  }
  const label = kind === 'pdf' ? 'HTML转PDF' : 'HTML转Word';
  const id = kind === 'pdf' ? toolIds.value[label] : WORD_TOOL_ID;
  if (id === undefined) {
    ElMessage.error(`后端未提供「${label}」功能`);
    return;
  }
  const param = { id, fileName: fileName.value || 'document', text: buildHtml() };
  exporting.value = kind;
  axios({
    method: 'POST',
    url: '/api/web/export',
    data: param,
    responseType: 'arraybuffer',
    timeout: 300000,
  })
    .then(res => {
      const contentType: string = res.headers['content-type'] || '';
      // 转换失败时后端返回JSON错误信息
      if (contentType.includes('application/json')) {
        const text = new TextDecoder('utf-8').decode(new Uint8Array(res.data));
        let message = '导出失败';
        try {
          message = JSON.parse(text).message || message;
        } catch (e) {
          console.error(e);
        }
        ElMessage.error(message);
        return;
      }
      let name = kind === 'pdf' ? 'document.pdf' : 'document.doc';
      const disposition: string = res.headers['content-disposition'] || '';
      const match = disposition.match(/filename=([^;]+)/);
      if (match) {
        try {
          name = decodeURIComponent(match[1]);
        } catch (e) {
          name = match[1];
        }
      }
      downloadBlob(res.data, contentType, name);
      ElMessage.success('导出成功，已开始下载！');
    })
    .catch(error => {
      console.error(error);
      ElMessage.error('导出失败，请检查后端服务是否可用');
    })
    .finally(() => {
      exporting.value = '';
    });
};
</script>

<style>
.markdown-editor {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.section-card {
  flex: 1;
  display: flex;
  flex-direction: column;
  background: #fff;
  border-radius: 14px;
  box-shadow:
    0 1px 2px rgba(0, 0, 0, 0.04),
    0 4px 12px rgba(0, 0, 0, 0.05),
    0 8px 28px rgba(0, 0, 0, 0.04);
  overflow: hidden;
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

.card-title {
  font-size: 14px;
  font-weight: 700;
  color: #1f2937;
  letter-spacing: 0.3px;
}

.card-header-right {
  display: flex;
  align-items: center;
  gap: 10px;
}

.name-input {
  width: 180px;
}

.tool-btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 7px 16px;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  background: linear-gradient(135deg, #409eff 0%, #6366f1 100%);
  box-shadow: 0 2px 6px rgba(64, 158, 255, 0.3);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  user-select: none;
  outline: none;
}

.tool-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(64, 158, 255, 0.4);
}

.tool-btn:active:not(:disabled) {
  transform: translateY(0) scale(0.96);
}

.tool-btn:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

.card-body {
  flex: 1;
  display: flex;
  min-height: 0;
}

.editor-pane {
  width: 50%;
  display: flex;
  flex-direction: column;
  border-right: 1px solid #e8ecf1;
  min-width: 0;
}

.code-editor {
  flex: 1;
  font-size: 14px;
}

.code-editor .cm-editor {
  height: 100%;
}

.code-editor .cm-scroller {
  font-family: Consolas, "Courier New", monospace;
}

.preview-pane {
  width: 50%;
  overflow-y: auto;
  background: #fff;
  min-width: 0;
}

/* ========== Markdown预览（v-html内容，不能用scoped） ========== */
.markdown-body {
  padding: 20px 24px;
  font-family: "Microsoft YaHei", "PingFang SC", Arial, sans-serif;
  line-height: 1.8;
  color: #333;
  word-wrap: break-word;
}

.markdown-body h1,
.markdown-body h2,
.markdown-body h3,
.markdown-body h4 {
  margin: 1.2em 0 0.6em;
}

.markdown-body h1 {
  font-size: 1.8em;
  border-bottom: 2px solid #409eff;
  padding-bottom: 8px;
}

.markdown-body h2 {
  font-size: 1.4em;
  border-bottom: 1px solid #e8e8e8;
  padding-bottom: 6px;
}

.markdown-body p {
  margin: 0.6em 0;
}

.markdown-body pre {
  background: #f6f8fa;
  padding: 12px;
  border-radius: 6px;
  overflow-x: auto;
}

.markdown-body code {
  background: #f6f8fa;
  padding: 2px 4px;
  border-radius: 3px;
  font-family: Consolas, "Courier New", monospace;
  color: #c7254e;
}

.markdown-body pre code {
  background: none;
  padding: 0;
  color: inherit;
}

.markdown-body blockquote {
  border-left: 4px solid #409eff;
  margin: 0.8em 0;
  padding: 4px 16px;
  color: #666;
  background: #f8f8f8;
}

.markdown-body table {
  border-collapse: collapse;
  margin: 0.8em 0;
}

.markdown-body th,
.markdown-body td {
  border: 1px solid #ddd;
  padding: 6px 12px;
}

.markdown-body th {
  background: #f6f8fa;
}

.markdown-body img {
  max-width: 100%;
}

.markdown-body a {
  color: #409eff;
}
</style>
