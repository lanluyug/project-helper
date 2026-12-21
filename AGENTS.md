# Repository Guidelines

## Project Structure & Module Organization

This workspace contains two independent applications:

- `project-helper/`: Spring Boot 2.6 backend (Java 8, Maven). REST endpoints live in `web/`, tool implementations in `function/impl/`, shared utilities in `core/util/`, models in `model/`, templates in `resources/vm/`, and tests under `src/test/`.
- `project-helper-vue3/`: Vue 3 + TypeScript + Vite frontend. The application shell is `src/App.vue`; feature pages are under `src/views/`; global CSS is under `src/assets/css/`.

The backend serves from context path `/api`; the frontend communicates with it only over HTTP.

## Build, Test, and Development Commands

Backend, from `project-helper/` (Maven wrapper is not available):

```bash
mvn spring-boot:run          # run API on port 8737
mvn package                  # build the executable JAR
mvn test                     # run JUnit tests
mvn test -Dtest=TextUtilsTest # run one test class
```

Frontend, from `project-helper-vue3/`:

```bash
npm run dev     # start Vite on port 7999 and open the browser
npm run build   # type-check with vue-tsc, then create a production build
npm run serve   # preview the production build
```

## Coding Style & Naming Conventions

- Java uses four-space indentation, PascalCase class names, lowerCamelCase methods and variables, and uppercase enum constants. Avoid broad reformatting.
- Vue/TypeScript/CSS use two-space indentation, `<script setup lang="ts">`, lower-kebab-case view filenames, and PascalCase component identifiers.
- No formatter or linter is configured. Keep changes focused, preserve existing encoding, and run `npm run build` for frontend type safety.

## Testing Guidelines

Backend tests use JUnit 4 and PowerMock. Place real tests in packages matching the code and end class names with `Test`, such as `NamingUtilsTest`. Some files under `src/test/` are ad-hoc experiment scripts rather than assertion-based suites; do not rely on them as coverage. The frontend has no automated test suite; verify changes with `npm run build` and manual UI/API checks.

## Commit & Pull Request Guidelines

The existing backend history uses short descriptive subjects such as `全局时间格式化`, `jexl`, and `fix`; some commits contain only dates. Use a concise, meaningful subject, preferably scoped to the change—for example, `Fix file conversion error handling`. Pull requests should explain the behavior change, list verification performed, link related issues, and include screenshots for visible UI changes.

## Agent-Specific Instructions

- Append new `FunctionEnum` constants only at the end; frontend IDs are ordinals, so insertion shifts existing tools.
- If a tool exports files, add its ID to `exportList` in `src/views/dashboard.vue`.
- Preserve API paths, request/response shapes, and the `/api` proxy behavior unless a change explicitly includes both sides.
- Do not commit credentials, generated build output, or local environment-specific configuration.
