# Implementation Plan: 启动命令脚本

**Branch**: `001-startup-scripts` | **Date**: 2025-11-11 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/001-startup-scripts/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command. See `.specify/templates/commands/plan.md` for the execution workflow.

## Summary

为项目根目录添加统一的启动命令脚本,使开发者能够通过简单的npm命令同时或独立启动前端和后端开发服务器,以及构建生产版本。技术方案基于现有的npm scripts和concurrently工具,保持与现有开发工作流的兼容性。

## Technical Context

**Language/Version**: Node.js (^20.19.0 || >=22.12.0), npm scripts
**Primary Dependencies**:
  - concurrently (已安装: ^8.2.2) - 用于并行运行多个npm命令
  - client: Vite (^7.1.11), Vue 3 (^3.5.22), TypeScript (~5.9.0)
  - server: Express (^5.1.0), TypeScript (^5.9.3), nodemon (^3.1.10), ts-node (^10.9.2)
**Storage**: N/A (此功能不涉及数据存储)
**Testing**: Vitest (前端, 可选), 后端测试框架待定
**Target Platform**: 开发环境 (macOS, Linux, Windows)
**Project Type**: Web应用 (前后端分离架构)
**Performance Goals**:
  - 启动时间: 完整环境<30秒, 前端热重载<3秒, 后端重启<5秒
  - 构建时间: 完整构建<5分钟
**Constraints**:
  - 必须与现有package.json脚本保持兼容
  - 不能修改现有的client和server子项目配置
  - 跨平台兼容性 (npm scripts在所有平台工作)
**Scale/Scope**:
  - 小规模工具脚本增强
  - 影响范围: 根目录package.json
  - 约10-15个npm脚本命令

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

### ✅ 通过项 (Passed)

1. **TypeScript优先与类型安全**: ✅ N/A
   - 此功能仅涉及npm脚本配置,不涉及TypeScript代码编写
   - 现有的client和server项目已正确配置TypeScript strict模式

2. **组合式API优先 (Vue 3)**: ✅ N/A
   - 此功能不涉及Vue组件开发

3. **RESTful API设计规范**: ✅ N/A
   - 此功能不涉及API开发

4. **组件分层与职责分离**: ✅ N/A
   - 此功能不涉及组件开发

5. **数据验证双重保障**: ✅ N/A
   - 此功能不涉及数据验证

6. **测试可选但鼓励**: ✅ 遵守
   - npm脚本本身可以通过手动测试验证
   - 不需要编写单元测试

7. **中文优先的用户体验**: ✅ 遵守
   - 所有文档和注释使用中文
   - 错误信息将参考现有的中文提示

### ✅ 技术栈约束检查

1. **前端技术栈**: ✅ 完全兼容
   - 不修改现有的Vue 3 + TypeScript + Vite配置
   - 仅添加根目录的npm脚本来调用现有命令

2. **后端技术栈**: ✅ 完全兼容
   - 不修改现有的Express + TypeScript配置
   - 保持nodemon和ts-node的开发工具链

3. **开发环境要求**: ✅ 完全符合
   - 前端: localhost:5173 (Vite默认)
   - 后端: localhost:3000
   - CORS配置不变

### ✅ 开发工作流符合性

- ✅ 增强现有的npm scripts工作流
- ✅ 与项目宪章定义的开发流程一致
- ✅ 保持ESLint和类型检查流程不变

### 结论

**状态**: ✅ 完全通过

此功能完全符合项目宪章要求。它是对现有开发工具链的增强,不引入新的技术栈,不修改现有配置,仅添加便利性脚本。无需复杂性豁免。

## Project Structure

### Documentation (this feature)

```text
specs/001-startup-scripts/
├── plan.md              # 本文件 (/speckit.plan命令输出)
├── research.md          # Phase 0输出 - npm脚本最佳实践研究
├── quickstart.md        # Phase 1输出 - 启动命令快速入门
├── checklists/
│   └── requirements.md  # 规格质量检查清单
└── tasks.md             # Phase 2输出 (/speckit.tasks命令 - 不由/speckit.plan创建)
```

**注意**: 本功能不涉及API合约,因此不需要contracts/目录。也不涉及数据模型,因此不需要data-model.md。

### Source Code (repository root)

```text
.
├── package.json                    # 修改: 添加/优化启动和构建脚本
├── client/
│   ├── package.json               # 不修改: 保持现有脚本
│   ├── vite.config.ts            # 不修改: 保持现有配置
│   └── src/                      # 不修改: 无代码变更
│
├── server/
│   ├── package.json               # 不修改: 保持现有脚本
│   ├── tsconfig.json             # 不修改: 保持现有配置
│   └── src/                      # 不修改: 无代码变更
│
├── CLAUDE.md                       # 可能更新: 添加新命令的使用说明
└── README.md                       # 可能更新: 添加开发命令文档
```

**Structure Decision**:

此功能采用**配置增强模式**,而非传统的Web应用结构(Option 2)。实际影响的文件非常有限:

1. **主要修改**: 根目录`package.json`中的scripts部分
2. **文档更新**: CLAUDE.md和README.md可能需要更新以反映新命令
3. **无代码变更**: client/和server/子项目的源代码和配置完全不变

这是一个纯工具脚本增强功能,不涉及应用程序逻辑或架构变更。

## Complexity Tracking

> **无需填写** - Constitution Check完全通过,无违规项需要豁免
