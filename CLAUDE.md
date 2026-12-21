# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Workspace Layout

Two independent projects side by side (no git repo at the root; `project-helper` has its own `.git`):

- `project-helper/` — Spring Boot 2.6.11 backend (Java 8, Maven). A "toolbox" web app: each tool is a text-in/text-out (or file-export) function exposed through a single REST controller.
- `project-helper-vue3/` — Vue 3 + TypeScript + Vite frontend for that backend.

The backend and frontend communicate only over HTTP: the frontend calls `GET /api/web/listMode`, `POST /api/web/run`, `POST /api/web/export`, plus the file-conversion endpoints `GET /api/web/convertSupport` and `POST /api/web/convert` (multipart: `file`, `sourceType`, `targetType`; dispatches to `FileConvertServiceImpl` which wraps `cn.wisewe:docx4j-wisewe-convert` — Word/Excel/PPT/PDF → HTML/PDF/DOC/DOCX per its support matrix; conversion errors are returned as JSON while success streams the file).

## Commands

### Backend (`project-helper/`, no Maven wrapper — use system `mvn`)

```bash
mvn spring-boot:run                  # run app on port 8737 with context-path /api
mvn package                          # build executable jar (spring-boot repackage)
mvn test                             # run tests (JUnit 4)
mvn test -Dtest=TextUtilsTest        # run a single test class
```

`src/main/resources/windows/kill_port.cmd` kills whatever process holds a port (usage: `kill_port <port>`).

### Frontend (`project-helper-vue3/`)

```bash
npm run dev       # Vite dev server on port 7999, opens browser
npm run build     # vue-tsc --noEmit type-check, then production build
npm run serve     # preview the production build
```

The dev server proxies `/api` → `http://192.168.168.11:8737` (the `rewrite` in `vite.config.ts` uses a string replace of `'^/api'`, which does NOT actually strip the prefix — this is intentional because the backend's `server.servlet.context-path` is `/api`).

## Backend Architecture

The core is a **function-plugin pattern** built around `FunctionEnum` — everything else is plumbing:

1. **`function/FunctionEnum.java`** — the registry. Each enum constant is one tool: display name, usage description (`desc` shown as tooltip in the UI), `isDelete` flag (deleted tools stay in the enum but are filtered out of `listMode`), and an instance of either `HpExecutor` (text-in → `RunVo` out) or `HpExporter` (writes a file to `HttpServletResponse`, e.g. HTML→PDF download).
2. **`function/HpExecutorContext.java`** — static dispatcher. Maps `FunctionEnum.ordinal()` → enum, and routes `run()`/`export()` calls to the right executor instance. **IDs exchanged with the frontend are enum ordinals** — inserting a new constant anywhere but the end silently shifts every existing tool's ID.
3. **`web/WebController.java`** → `WebServiceImpl` → `HpExecutorContext`. Only these three endpoints exist.

**To add a new tool**: implement `HpExecutor` (or `HpExporter`) in `function/impl/`, add an enum constant at the END of `FunctionEnum`, and the frontend picks it up automatically from `listMode`. If the tool is a file download, also add its ID to the hardcoded `exportList` array in `project-helper-vue3/src/views/dashboard.vue` so the frontend calls `/web/export` instead of `/web/run`.

Other backend packages:
- `core/` — shared response envelope (`CommonResponse`), enums, exceptions, and utilities: Velocity code-generation (templates in `src/main/resources/vm/`), JEXL expression evaluation, EasyExcel, ip2region (xdb in `static/`), HTML→PDF (iText), AES, naming/text helpers.
- `web/` also contains standalone one-off scripts (`SqlGenerator`, `ExcelToSqlGenerator`, `InfoBreed3`, etc.) that are not part of the REST API.
- `model/temp/` — demo entities used by the Excel-related tools.

**Caveat on tests**: most classes under `src/test/` are ad-hoc utility/experiment scripts (file IO helpers, DataGrip inserts, Excel demos), not assertions-based suites. Only some (`TextUtilsTest`, `NamingUtilsTest`, `Html2PdfUtilsTest`, ...) are real unit tests. JUnit 4 + PowerMock are the test stack.

Persistence is H2 in-memory (`MODE=MySQL`, config in `application.properties`, console at `/h2-console`) via JPA; the active profile is `dev` (`application-dev.yml` is currently empty).

## Frontend Architecture

Small app, **no router and no state management**:

- `src/App.vue` is the entire shell: sidebar + header, and a `menus` array mapping menu entries to view components via a `currentView` computed + dynamic `<component>`. **To add a page, append to `menus` in App.vue** — there is no route config.
- `src/views/dashboard.vue` is the main page: loads the tool list from `listMode`, renders tool cards, a CodeMirror editor (Java syntax + oneDark theme) for input, and a result panel. "Run" posts `{id, text}` to `/web/run`; for IDs in `exportList` it posts to `/web/export` with `responseType: 'arraybuffer'` and triggers a Blob download.
- Element Plus components/icons are auto-imported (`unplugin-auto-import` + `unplugin-vue-components` with `ElementPlusResolver`) — do not add manual Element Plus imports.
- Clipboard is `vue3-clipboard` (`v-copy` directive + `copyText`), registered in `main.ts`.
- UI text is Chinese; keep it that way.

## Conventions

- Backend uses Lombok (`@Data`, `@Slf4j`, `@RequiredArgsConstructor`) — fields via builders/getters, no manual accessors.
- Java source level is 8 — no `var`, no `List.of`, no text blocks.
- Javadoc author headers (`@author zzh`, `@date`) appear on most classes; keep the pattern for new classes.
