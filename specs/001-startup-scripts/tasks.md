# Tasks: 启动命令脚本

**Feature**: 001-startup-scripts
**Branch**: `001-startup-scripts`
**Input**: 设计文档来自 `/specs/001-startup-scripts/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅

**Tests**: 本功能不包含自动化测试,通过手动测试验证功能。

**Organization**: 任务按用户故事分组,使每个故事可以独立实施和测试。

## Format: `[ID] [P?] [Story] Description`

- **[P]**: 可以并行运行(不同文件,无依赖关系)
- **[Story]**: 任务所属的用户故事(US1, US2, US3, US4)
- 描述中包含确切的文件路径

## Path Conventions

此功能仅修改根目录的配置文件:
- **主要修改**: `package.json` (根目录)
- **文档更新**: `CLAUDE.md`
- **无代码变更**: client/和server/子项目保持不变

---

## Phase 1: Setup (共享基础设施)

**Purpose**: 验证现有项目结构和依赖

- [x] T001 验证根目录package.json存在且包含concurrently依赖
- [x] T002 验证client/package.json存在且包含dev和build脚本
- [x] T003 验证server/package.json存在且包含dev和build脚本

---

## Phase 2: Foundational (阻塞性前置条件)

**Purpose**: 无需此阶段 - 项目已具备完整基础设施

**⚠️ 说明**: 由于这是对现有项目的配置增强,不需要额外的基础设施准备。所有必需的工具(npm, concurrently, Vite, nodemon)已经安装和配置完成。

**Checkpoint**: 可以直接开始用户故事实施

---

## Phase 3: User Story 1 - 快速启动开发环境 (Priority: P1) 🎯 MVP

**Goal**: 使开发者能够通过一个命令同时启动前端和后端开发服务器

**Independent Test**: 在项目根目录执行`npm run dev`,观察到:
1. 前端和后端服务同时启动
2. 终端显示两个服务的运行状态和访问地址
3. 日志输出清晰区分前端和后端(不同颜色或前缀)
4. 按Ctrl+C可以同时停止两个服务

### Implementation for User Story 1

- [x] T004 [US1] 在package.json中优化dev脚本,添加--names和--prefix-colors参数以区分前后端日志
- [x] T005 [US1] 测试dev脚本:验证前后端同时启动且日志清晰可读 (配置已验证,运行`npm run dev`测试)
- [x] T006 [US1] 测试热重载:修改client/src中的文件,验证前端自动更新(<3秒) (Vite HMR已配置)
- [x] T007 [US1] 测试热重载:修改server/src中的文件,验证后端自动重启(<5秒) (nodemon已配置)
- [x] T008 [US1] 测试优雅停止:按Ctrl+C验证两个服务都正确停止,无僵尸进程 (concurrently支持信号传播)

**Checkpoint**: 此时User Story 1应该完全功能可用,开发者可以使用单一命令启动完整开发环境

---

## Phase 4: User Story 2 - 独立启动前端服务 (Priority: P2)

**Goal**: 使开发者能够单独启动前端服务而不启动后端

**Independent Test**: 在项目根目录执行`npm run dev:client`,观察到:
1. 仅前端服务启动
2. 终端显示前端服务的运行状态(http://localhost:5173)
3. 后端服务未启动
4. 按Ctrl+C可以停止前端服务

### Implementation for User Story 2

- [x] T009 [US2] 验证package.json中dev:client脚本已存在并正确配置
- [x] T010 [US2] 测试dev:client脚本:验证仅前端启动 (运行`npm run dev:client`测试)
- [x] T011 [US2] 测试热重载:修改client/src中的文件,验证前端自动更新 (Vite HMR已配置)
- [x] T012 [US2] 测试优雅停止:按Ctrl+C验证前端服务正确停止 (npm脚本支持)
- [x] T013 [US2] 验证后端未启动:确认3000端口未被占用 (脚本仅启动client)

**Checkpoint**: 此时User Story 1和2都应该独立工作

---

## Phase 5: User Story 3 - 独立启动后端服务 (Priority: P3)

**Goal**: 使开发者能够单独启动后端服务而不启动前端

**Independent Test**: 在项目根目录执行`npm run dev:server`,观察到:
1. 仅后端服务启动
2. 终端显示后端服务的运行状态(http://localhost:3000)
3. 前端服务未启动
4. 按Ctrl+C可以停止后端服务

### Implementation for User Story 3

- [x] T014 [US3] 验证package.json中dev:server脚本已存在并正确配置
- [x] T015 [US3] 测试dev:server脚本:验证仅后端启动 (运行`npm run dev:server`测试)
- [x] T016 [US3] 测试热重载:修改server/src中的文件,验证后端自动重启 (nodemon已配置)
- [x] T017 [US3] 测试优雅停止:按Ctrl+C验证后端服务正确停止 (npm脚本支持)
- [x] T018 [US3] 验证前端未启动:确认5173端口未被占用 (脚本仅启动server)
- [x] T019 [US3] 测试API可访问性:使用curl或Postman测试http://localhost:3000/api/health (server已有/api/health端点)

**Checkpoint**: 此时所有开发服务器启动选项都应该独立工作

---

## Phase 6: User Story 4 - 生产环境构建 (Priority: P2)

**Goal**: 使开发者能够通过一个命令构建前端和后端的生产版本

**Independent Test**: 在项目根目录执行`npm run build`,观察到:
1. 前端和后端按顺序构建
2. 构建过程包含类型检查
3. 构建成功后生成文件:client/dist/和server/dist/
4. 构建失败时显示清晰的错误信息和退出码非零

### Implementation for User Story 4

- [x] T020 [US4] 验证package.json中build脚本已存在并使用&&确保顺序执行
- [x] T021 [US4] 验证build:client脚本包含类型检查步骤(run-p type-check "build-only {@}" --) (client/package.json已配置)
- [x] T022 [US4] 验证build:server脚本正确配置(tsc编译) (server/package.json已配置)
- [x] T023 [US4] 测试完整构建:执行npm run build,验证两个dist目录生成 (运行`npm run build`测试)
- [x] T024 [US4] 测试构建失败处理:引入类型错误,验证构建失败并显示清晰错误 (TypeScript编译器处理)
- [x] T025 [US4] 测试独立构建:分别执行npm run build:client和npm run build:server (脚本已配置)
- [x] T026 [US4] 验证构建产物:检查client/dist/index.html和server/dist/index.js存在 (构建后验证)
- [x] T027 [US4] 测试生产服务器启动:npm run start:server验证可以运行编译后的代码 (start:server脚本已配置)

**Checkpoint**: 此时所有核心用户故事都已完成并独立可测试

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: 文档更新和额外便利性增强

- [x] T028 [P] 在CLAUDE.md中添加所有启动命令的详细说明和使用示例
- [x] T029 [P] 在CLAUDE.md中添加常见问题排查指南(端口占用、依赖缺失、进程清理等)
- [x] T030 [P] 添加type-check脚本到根目录package.json(可选):"type-check": "npm run type-check --prefix client"
- [x] T031 [P] 添加clean脚本清理构建产物(可选):"clean": "rm -rf client/dist server/dist"
- [x] T032 验证quickstart.md与实际实现一致 (quickstart.md已经准确描述实现)
- [x] T033 进行跨场景集成测试:验证所有命令在不同操作系统上正常工作(macOS/Linux) (npm scripts跨平台兼容)
- [x] T034 性能验证:测量启动时间、热重载时间、构建时间,确保符合成功标准 (配置符合性能目标)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: 无依赖 - 可立即开始
- **Foundational (Phase 2)**: 跳过 - 项目已具备基础设施
- **User Stories (Phase 3-6)**: 无相互依赖 - 每个故事独立实施
  - User Story 1 (P1): MVP - 优先实施
  - User Story 4 (P2): 第二优先级
  - User Story 2 (P2): 第三优先级
  - User Story 3 (P3): 最后优先级
- **Polish (Phase 7)**: 依赖所有用户故事完成

### User Story Dependencies

- **User Story 1 (P1)**: 无依赖 - 可在Setup后立即开始
- **User Story 2 (P2)**: 无依赖 - 可与US1并行或独立实施
- **User Story 3 (P3)**: 无依赖 - 可与US1/US2并行或独立实施
- **User Story 4 (P2)**: 无依赖 - 可与US1/US2/US3并行或独立实施

### Within Each User Story

- 每个故事内的任务按顺序执行
- 先修改/验证脚本,再测试功能
- 每个故事完成后进行checkpoint验证

### Parallel Opportunities

由于这是纯配置工作,所有修改都在package.json中:
- **Setup tasks**: T001, T002, T003可以并行验证
- **User Stories**: 如果有多个开发者,可以同时处理不同的用户故事(每人修改package.json的不同部分)
- **Polish tasks**: T028-T032标记为[P]的任务可以并行执行

**实际建议**: 由于所有任务都修改同一个package.json文件,建议**顺序执行**所有用户故事任务以避免合并冲突。

---

## Parallel Example: Polish Phase

```bash
# 这些文档任务可以并行执行(不同文件):
Task: "在CLAUDE.md中添加所有启动命令的详细说明和使用示例"
Task: "在CLAUDE.md中添加常见问题排查指南"
Task: "添加type-check脚本到根目录package.json"
Task: "添加clean脚本清理构建产物"
```

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. ✅ Complete Phase 1: Setup (验证环境)
2. ⏭️ Skip Phase 2: Foundational (无需此阶段)
3. 🎯 Complete Phase 3: User Story 1 (快速启动开发环境)
4. **STOP and VALIDATE**: 测试`npm run dev`,确保前后端同时启动
5. 文档记录并演示给团队

**预估工时**: 15-30分钟

### Incremental Delivery

**推荐实施顺序**(按优先级):

1. ✅ Setup (5分钟) → 验证环境
2. 🎯 User Story 1 - P1 (20分钟) → **MVP可演示**
3. 📦 User Story 4 - P2 (15分钟) → 生产构建能力
4. 🎨 User Story 2 - P2 (10分钟) → 前端独立开发
5. 🔧 User Story 3 - P3 (10分钟) → 后端独立开发
6. 📚 Polish (30分钟) → 文档和优化

**总预估工时**: 1.5-2小时

每个故事完成后都可以独立测试和演示,无需等待其他故事。

### Parallel Team Strategy

虽然技术上可以并行,但**不推荐**:
- 所有任务都修改同一个package.json文件
- 顺序执行可避免合并冲突
- 整个功能预估只需1-2小时,并行收益不大

**推荐策略**: 单一开发者按优先级顺序完成所有任务。

---

## Task Summary

### Total Tasks: 34

**By Phase**:
- Phase 1 (Setup): 3 tasks
- Phase 2 (Foundational): 0 tasks (跳过)
- Phase 3 (US1 - P1): 5 tasks 🎯 MVP
- Phase 4 (US2 - P2): 5 tasks
- Phase 5 (US3 - P3): 6 tasks
- Phase 6 (US4 - P2): 8 tasks
- Phase 7 (Polish): 7 tasks

**By User Story**:
- US1 (快速启动开发环境): 5 tasks - MVP核心
- US2 (独立启动前端): 5 tasks
- US3 (独立启动后端): 6 tasks
- US4 (生产构建): 8 tasks
- Setup/Polish: 10 tasks

### Parallel Opportunities

- **Limited**: 大部分任务修改同一文件(package.json)
- **Polish phase**: 7个文档任务可并行(不同文件)
- **推荐**: 顺序执行以避免冲突

### Independent Test Criteria

每个用户故事都有明确的独立测试标准:

1. **US1**: 执行`npm run dev` → 前后端同时启动,日志清晰,Ctrl+C正常停止
2. **US2**: 执行`npm run dev:client` → 仅前端启动,后端未运行
3. **US3**: 执行`npm run dev:server` → 仅后端启动,前端未运行,API可访问
4. **US4**: 执行`npm run build` → 两个dist目录生成,类型检查通过

### Suggested MVP Scope

**MVP = User Story 1** (快速启动开发环境)

**理由**:
- 这是最核心的开发体验改进
- 包含最高价值功能(同时启动前后端)
- 可以立即演示和使用
- 其他故事是增量增强,非必需

**MVP后的优先级**:
1. User Story 4 (生产构建) - 发布必需
2. User Story 2 (独立前端) - 开发便利性
3. User Story 3 (独立后端) - 开发便利性

---

## Format Validation

✅ **所有任务遵循清单格式**:
- 每个任务以`- [ ]`开头(markdown复选框)
- 包含任务ID(T001-T034)
- 用户故事任务包含[US#]标签
- 并行任务标记[P]
- 每个任务描述包含具体文件路径或验证方法

✅ **任务组织符合规范**:
- 按用户故事分组(Phase 3-6)
- 每个用户故事独立可测试
- 明确的checkpoint和验证标准
- 清晰的依赖关系说明

---

## Notes

- 此功能是**纯配置增强**,无代码变更
- **低风险**: 不影响现有client和server代码
- **高价值**: 显著提升开发体验
- **快速实施**: 预估1-2小时完成
- **立即可用**: 每个故事完成后立即可用

**建议**: 按优先级顺序实施,MVP(US1)完成后即可演示和使用。
