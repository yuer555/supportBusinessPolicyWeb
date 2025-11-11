# 研究文档: 启动命令脚本

**功能**: 001-startup-scripts
**创建日期**: 2025-11-11
**阶段**: Phase 0 - 技术研究与决策

## 研究目标

为项目添加统一的启动命令脚本,需要研究以下方面:
1. npm scripts最佳实践
2. 进程并发管理工具选择
3. 跨平台兼容性方案
4. 错误处理和用户体验优化

## 决策记录

### 决策 1: 进程并发管理工具

**选择**: 使用concurrently

**理由**:
- **已安装**: 项目根目录package.json已包含concurrently ^8.2.2
- **成熟稳定**: concurrently是npm生态中最流行的并发进程管理工具之一
- **跨平台**: 完全支持Windows, macOS, Linux
- **易用性**: 简单的命令行语法,支持颜色输出区分不同进程
- **优雅停止**: 支持Ctrl+C信号传播,能正确停止所有子进程

**已考虑的替代方案**:
- **npm-run-all**: 更侧重顺序执行,并发功能较弱,且client已安装npm-run-all2用于其他用途
- **scripts自定义**: 需要编写shell脚本,跨平台兼容性差,维护成本高
- **直接使用&**: 仅在Unix系统工作,Windows不支持,且难以优雅停止

### 决策 2: 命令命名规范

**选择**: 遵循现有的命名模式

**理由**:
项目根目录已有成熟的命名规范:
- `dev`: 开发模式启动
- `dev:client`: 仅启动前端
- `dev:server`: 仅启动后端
- `build`: 生产构建
- `build:client`: 仅构建前端
- `build:server`: 仅构建后端

**决定保持此模式**,因为:
- 开发者已经熟悉这些命令
- 符合npm社区惯例(使用`:`分隔作用域)
- 易于记忆和自动补全

### 决策 3: 脚本实现方式

**选择**: 使用package.json中的npm scripts,不创建独立的shell脚本文件

**理由**:
- **简单性**: npm scripts足以满足需求,无需额外文件
- **跨平台**: npm scripts自动处理跨平台差异
- **可维护性**: 所有命令集中在package.json中,易于查看和修改
- **一致性**: 与现有的开发工作流保持一致

**已考虑的替代方案**:
- **独立shell脚本**: 需要处理Windows兼容性,增加项目复杂度
- **Node.js脚本**: 对于简单的启动命令来说过度设计

### 决策 4: 错误处理策略

**选择**: 依赖npm和concurrently的内置错误处理

**理由**:
- concurrently会自动将子进程的错误输出传递到主进程
- npm scripts失败时会返回非零退出码
- 前端(Vite)和后端(nodemon)都有良好的错误提示

**增强措施**:
- 在CLAUDE.md中添加常见错误排查指南
- 确保concurrently配置能清晰区分前后端日志

### 决策 5: 日志输出格式

**选择**: 使用concurrently的前缀功能区分前后端日志

**理由**:
- concurrently支持`--names`参数为每个进程添加前缀
- 支持颜色输出,提高可读性
- 可以通过`--prefix-colors`自定义颜色

**建议配置**:
```json
{
  "dev": "concurrently --names \"CLIENT,SERVER\" --prefix-colors \"cyan,yellow\" \"npm run dev --prefix client\" \"npm run dev --prefix server\""
}
```

### 决策 6: 现有脚本评估

**当前状态**:
根目录package.json已有以下脚本:
```json
{
  "dev": "concurrently \"npm run dev --prefix client\" \"npm run dev --prefix server\"",
  "dev:client": "npm run dev --prefix client",
  "dev:server": "npm run dev --prefix server",
  "build": "npm run build --prefix client && npm run build --prefix server",
  "build:client": "npm run build --prefix client",
  "build:server": "npm run build --prefix server",
  "start:server": "npm start --prefix server",
  "test": "npm test --prefix client && npm test --prefix server",
  "test:client": "npm test --prefix client",
  "lint": "npm run lint --prefix client"
}
```

**优化建议**:

1. **增强dev脚本**: 添加日志前缀和颜色
   ```json
   "dev": "concurrently --names \"前端,后端\" --prefix-colors \"cyan,yellow\" \"npm run dev --prefix client\" \"npm run dev --prefix server\""
   ```

2. **添加缺失的脚本**:
   - `start`: 启动生产环境服务器(目前只有start:server)
   - `clean`: 清理构建产物
   - `type-check`: 运行类型检查

3. **健康检查脚本**: 可选,用于验证服务是否正常运行
   ```json
   "health": "curl -f http://localhost:3000/api/health && curl -f http://localhost:5173"
   ```

### 决策 7: 跨平台兼容性

**选择**: 依赖npm和concurrently的跨平台支持

**理由**:
- npm scripts在Windows, macOS, Linux上行为一致
- concurrently已处理跨平台的进程管理差异
- `--prefix`参数使用相对路径,所有平台都支持

**验证方案**:
- 在macOS上开发和测试(当前环境)
- 文档中说明Windows用户可能需要的配置(如PowerShell执行策略)

## 技术约束总结

1. **必须保持兼容性**: 不能破坏现有的client和server脚本
2. **不添加新依赖**: concurrently已安装,无需添加其他工具
3. **简单性原则**: 优先使用npm内置功能,避免过度设计
4. **文档优先**: 在CLAUDE.md中清晰记录所有命令的用途和用法

## 性能考虑

### 启动时间分析

基于项目当前配置:
- **Vite启动**: 通常<2秒(现代构建工具,快速冷启动)
- **Express+nodemon启动**: 通常<3秒(轻量级服务器)
- **并发启动**: 理论上接近较慢者的时间(约3秒)
- **总启动时间**: 预计5-10秒(包括依赖加载和初始化)

**符合目标**: 规格要求<30秒,当前配置远超预期

### 热重载性能

- **Vite HMR**: <1秒(现代化HMR,符合<3秒目标)
- **nodemon重启**: 2-5秒(取决于TS编译,符合<5秒目标)

### 构建时间

- **前端构建**: Vite生产构建通常1-3分钟(取决于项目大小)
- **后端构建**: TypeScript编译通常<1分钟
- **总构建时间**: 预计2-4分钟(符合<5分钟目标)

## 实施建议

### Phase 1: 核心脚本优化

1. 优化现有的`dev`脚本,添加日志前缀
2. 确保所有必需的独立脚本都已存在(dev:client, dev:server等)
3. 添加类型检查和清理脚本

### Phase 2: 文档更新

1. 在CLAUDE.md中添加命令使用说明
2. 添加常见问题排查指南
3. 更新README.md(如果存在)

### Phase 3: 可选增强

1. 添加健康检查脚本(可选)
2. 添加更多便利性命令(如`npm run format`)
3. 考虑添加pre-commit hooks(如果需要)

## 风险与缓解

### 风险 1: Windows兼容性问题

**风险**: npm scripts在Windows CMD/PowerShell中可能有不同行为

**缓解**:
- 使用npm和concurrently的跨平台API
- 避免使用shell特定语法(如&&在Windows CMD中可能有问题,但npm scripts已处理)
- 在文档中提供Windows特定的说明

### 风险 2: 端口冲突

**风险**: 5173或3000端口已被占用

**缓解**:
- 前端和后端都支持环境变量配置端口
- 在CLAUDE.md中说明如何更改端口
- Vite会自动尝试下一个可用端口

### 风险 3: 进程清理

**风险**: Ctrl+C可能无法完全停止所有子进程

**缓解**:
- concurrently已内置信号传播
- 测试验证停止机制
- 文档中提供手动清理进程的方法

## 结论

基于研究,实施方案非常简单:

1. **主要工作**: 优化根目录package.json中的scripts
2. **技术栈**: 使用现有的npm + concurrently
3. **无需新依赖**: 所有工具已就位
4. **低风险**: 纯配置变更,不影响应用代码
5. **高价值**: 显著提升开发体验

可以直接进入Phase 1,生成快速入门文档和更新代理上下文。
