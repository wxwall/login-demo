# 项目文档

## 目录结构

- `api-contracts/` - API 接口契约文档，由产品经理（product-manager）编写
- `tasks/` - 任务跟踪文档，记录前后端开发任务及完成状态

## 工作流程

1. 产品经理分析需求 → 输出 API 契约到 `api-contracts/`
2. 产品经理创建任务文档到 `tasks/`，分配任务给前后端
3. java-dev 按契约实现后端接口
4. vue-dev 按契约对接前端页面
5. 任务完成后更新对应任务文档
