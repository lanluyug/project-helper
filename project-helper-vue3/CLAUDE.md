# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

Vue 3 + TypeScript + Vite 3 + Element Plus frontend for the `project-helper` Spring Boot backend (sibling directory `../project-helper`). It is a single-purpose "toolbox" UI: pick a tool, paste text, run it, copy/download the result. See the parent `../CLAUDE.md` for the full-stack picture.

## Commands

```bash
npm run dev       # Vite dev server on port 7999, opens browser
npm run build     # vue-tsc --noEmit type-check, then production build
npm run serve     # preview the production build
```

Requires Node.js >= 14.18 (Vite 3).

## Architecture

**No router, no state management.** `src/App.vue` is the whole shell (sidebar + header) and switches views itself:

- A `menus` array maps menu entries to view components (`markRaw`); `currentView` is a computed from `activeMenu`. **To add a page, append to `menus` in App.vue** — there is no route config to touch.
- `src/views/dashboard.vue` is the main page:
  - Loads the tool list from `GET /api/web/listMode` (backend `FunctionEnum` ordinals + labels + descriptions).
  - Input is a CodeMirror 6 editor (`vue-codemirror` with `@codemirror/lang-java` + oneDark).
  - "Run" posts `{id, text}` to `POST /api/web/run` and shows `data.data.result`; results are auto-copied to clipboard.
  - Tool IDs in the hardcoded `exportList` array (`[6]`, HTML→PDF) instead POST to `/api/web/export` with `responseType: 'arraybuffer'` and trigger a Blob download.
- `src/views/file-convert.vue` is the file-conversion page: fetches the source→target conversion matrix from `GET /api/web/convertSupport`, lets the user pick source/target types (source auto-detected from the uploaded file's extension via `EXT_SOURCE_MAP`), and POSTs multipart form data to `/api/web/convert`. On JSON content-type in the response it decodes the backend's error message; otherwise it triggers a Blob download using the `filename*=UTF-8''` header.
- `main.ts` registers `vue3-clipboard` (`v-copy` directive + `copyText`) globally; `dashboard.vue` uses both.
- Styling is plain scoped/global CSS using a shared "section-card" pattern (header + body cards); keep new pages consistent with `dashboard.vue`/`file-convert.vue`.

## Key Patterns

- Element Plus components and icons are auto-imported via `unplugin-auto-import` / `unplugin-vue-components` with `ElementPlusResolver` — never add manual `import { ElXxx } from 'element-plus'` (except `ElMessage`-style API utilities, which are imported explicitly).
- `@` alias → `src/`.
- Dev proxy: `/api` → `http://192.168.168.11:8737` (`vite.config.ts`). The `rewrite`'s `path.replace('^/api', '')` is a string replace that does NOT strip the prefix — intentional, since the backend's context-path is `/api`. Point this at your backend's host when running locally.
- UI text is Chinese; keep it that way.
