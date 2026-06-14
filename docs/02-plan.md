# 功能增强实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use @subagent-driven-development (recommended) or @executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 基于现有7张表，通过后端聚合API + ECharts图表 + 新增页面，将系统升级为企业级管理平台。

**Architecture:** 后端新增StatisticsController聚合查询现有表数据；前端安装ECharts封装通用图表组件，新增角色专属仪表盘和统计页面，更新侧边栏菜单和路由。

**Tech Stack:** SpringBoot + MyBatis-Plus聚合查询 | Vue3 + ECharts 5 + Element Plus + Tailwind CSS 4

---

## 文件结构

### 后端新增/修改
- **Create:** `controller/StatisticsController.java` — 全部聚合统计API（项目统计、报销统计、财务汇总、月度趋势、最近动态、单项目经费使用）
- **Modify:** `controller/DashboardController.java` — 改为角色感知，调用StatisticsController的数据
- **Create:** `vo/StatisticsVO.java` — 统计数据VO（各类分布、趋势数据）
- **Modify:** `controller/ApprovalController.java` — 新增history和batch端点

### 前端新增/修改
- **Create:** `components/EChart.vue` — ECharts通用封装组件
- **Create:** `api/statistics.js` — 统计API
- **Create:** `views/dashboard/ResearcherDashboard.vue` — 科研人员仪表盘
- **Create:** `views/dashboard/CollegeDashboard.vue` — 学院管理员仪表盘
- **Create:** `views/dashboard/SchoolDashboard.vue` — 校级管理员仪表盘
- **Create:** `views/dashboard/FinanceDashboard.vue` — 财务仪表盘
- **Create:** `views/approval/ApprovalHistory.vue` — 审批历史（共用）
- **Create:** `views/expense/ExpenseHistory.vue` — 报销历史
- **Create:** `views/finance/FinanceOverview.vue` — 经费总览（学院/校级共用）
- **Create:** `views/finance/FinanceReport.vue` — 经费报表（财务专用）
- **Create:** `views/expense/ExpenseAnalysis.vue` — 经费分析（科研人员）
- **Modify:** `views/Dashboard.vue` — 改为角色路由分发
- **Modify:** `views/project/ProjectList.vue` — 增加图表统计区
- **Modify:** `views/expense/ExpenseList.vue` — 增加统计卡片
- **Modify:** `layout/components/Sidebar.vue` — 更新菜单
- **Modify:** `router/index.js` — 新增路由

---

### Task 1: 安装 ECharts + 封装 EChart 组件

**Files:**
- Modify: `frontend/package.json` (npm install echarts)
- Create: `frontend/src/components/EChart.vue`

**Spec trace:** 设计文档 §四 图表组件

- [ ] **Step 1: 安装 echarts**

```bash
cd frontend && npm install echarts
```

- [ ] **Step 2: 创建 EChart.vue 通用组件**

```vue
<template>
  <div ref="chartRef" :style="{ width: '100%', height: height }"></div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch, shallowRef } from 'vue'
import * as echarts from 'echarts'

const props = defineProps({
  option: { type: Object, required: true },
  height: { type: String, default: '300px' },
})

const chartRef = ref(null)
const chart = shallowRef(null)

const render = () => {
  if (chart.value && props.option) {
    chart.value.setOption(props.option, true)
  }
}

onMounted(() => {
  chart.value = echarts.init(chartRef.value)
  render()
  const ro = new ResizeObserver(() => chart.value?.resize())
  ro.observe(chartRef.value)
  onUnmounted(() => { ro.disconnect(); chart.value?.dispose() })
})

watch(() => props.option, render, { deep: true })
</script>
```

- [ ] **Step 3: 验证 build 通过**

```bash
cd frontend && npm run build
```

Expected: exit code 0

---

### Task 2: 后端新增 StatisticsController + VO

**Files:**
- Create: `backend/src/main/java/com/research/management/vo/StatisticsVO.java`
- Create: `backend/src/main/java/com/research/management/controller/StatisticsController.java`

**Spec trace:** 设计文档 §一 后端新增API

- [ ] **Step 1: 创建 StatisticsVO.java**

```java
package com.research.management.vo;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class StatisticsVO {
    private List<Map<String, Object>> statusDistribution;
    private List<Map<String, Object>> typeDistribution;
    private List<Map<String, Object>> departmentDistribution;
    private List<Map<String, Object>> categoryDistribution;
    private List<Map<String, Object>> monthlyTrend;
    private List<Map<String, Object>> budgetUsage;
    private List<Map<String, Object>> recentActivities;
    private Map<String, Object> summary;
}
```

- [ ] **Step 2: 创建 StatisticsController.java**

全部API基于现有7张表做聚合查询。关键endpoint：

```
GET /api/statistics/project    — 项目统计（按状态/类型/部门分布）
GET /api/statistics/expense    — 报销统计（按状态/类别分布 + 月度趋势）
GET /api/statistics/finance    — 财务汇总（各项目预算vs实际 + 执行率）
GET /api/statistics/monthly    — 月度趋势（近6个月）
GET /api/statistics/recent     — 最近动态（最近10条）
GET /api/statistics/project/{id}/budget-usage — 单项目经费使用
```

每个endpoint内部使用 MyBatis-Plus LambdaQueryWrapper 做 GROUP BY / SUM / COUNT 查询。从 SecurityContextHolder 获取当前用户ID和角色做数据过滤。

实现细节：
- `project` endpoint: 按 status GROUP BY COUNT，按 projectType GROUP BY COUNT，按 applicantId 关联 sys_user.department GROUP BY
- `expense` endpoint: 按 status GROUP BY COUNT+SUM，按 category GROUP BY SUM，按 DATE_FORMAT(apply_date,'%Y-%m') GROUP BY SUM 近6个月
- `finance` endpoint: 每个项目 budgetTotal vs SUM(expense_claim.amount WHERE status='APPROVED') GROUP BY projectId
- `monthly` endpoint: 根据角色返回不同月度数据
- `recent` endpoint: 合并 project_approval + expense_audit 最近10条记录，关联项目名/用户名
- `budget-usage` endpoint: 按 budget_item.category GROUP BY 对比 budget_item.amount vs SUM(expense_claim.amount)

- [ ] **Step 3: 后端编译验证**

```bash
cd backend && mvn compile -q
```

Expected: exit code 0

---

### Task 3: 改造 DashboardController 为角色感知

**Files:**
- Modify: `backend/src/main/java/com/research/management/controller/DashboardController.java`

**Spec trace:** 设计文档 §一 角色感知仪表盘

- [ ] **Step 1: 改造 DashboardController**

改造 `/api/dashboard/stats` endpoint：
- 从 JWT 获取用户角色
- RESEARCHER: 我的项目数、待审批、待审核报销、已审批经费
- COLLEGE_ADMIN: 学院项目总数、待审批数、本月已审批数、学院经费总额
- SCHOOL_ADMIN: 全校项目总数、待校级审批、经费总额
- FINANCE: 待审核报销数、本月已审核金额、报销通过率

新增 `/api/dashboard/summary` endpoint：
- 返回各角色的汇总统计卡片数据（4个数字）

- [ ] **Step 2: 编译验证**

```bash
cd backend && mvn compile -q
```

Expected: exit code 0

---

### Task 4: 后端新增审批历史 + 报销历史 + 批量审批 API

**Files:**
- Modify: `backend/src/main/java/com/research/management/controller/ApprovalController.java`
- Modify: `backend/src/main/java/com/research/management/controller/ExpenseController.java`

**Spec trace:** 设计文档 §一 ApprovalController增强 + ExpenseController增强

- [ ] **Step 1: ApprovalController 新增 history + batch**

```
GET /api/approvals/history?level=&result=&current=&size=
  — 查询 project_approval 表，LEFT JOIN research_project 获取项目名，LEFT JOIN sys_user 获取审批人名
  — 支持按 level/result 筛选

POST /api/approvals/batch
  — 接收 { projectIds: [], approvalLevel, result, opinion }
  — 循环调用 approvalService.approve()
```

- [ ] **Step 2: ExpenseController 新增 history + statistics**

```
GET /api/expenses/history?status=&category=&current=&size=
  — 查询全部 expense_claim，LEFT JOIN sys_user 获取申请人名
  — LEFT JOIN expense_audit 获取审核意见

GET /api/expenses/statistics
  — 复用 StatisticsController 的 expense 统计逻辑
```

- [ ] **Step 3: 编译验证**

```bash
cd backend && mvn compile -q
```

Expected: exit code 0

---

### Task 5: 前端 API 层 + 路由更新

**Files:**
- Create: `frontend/src/api/statistics.js`
- Modify: `frontend/src/api/approval.js`
- Modify: `frontend/src/api/expense.js`
- Modify: `frontend/src/router/index.js`

**Spec trace:** 设计文档 §二 前端新增页面路由

- [ ] **Step 1: 创建 statistics.js API**

```javascript
import request from './request'

export function getProjectStatistics() {
  return request.get('/statistics/project')
}
export function getExpenseStatistics() {
  return request.get('/statistics/expense')
}
export function getFinanceSummary() {
  return request.get('/statistics/finance')
}
export function getMonthlyTrend() {
  return request.get('/statistics/monthly')
}
export function getRecentActivities() {
  return request.get('/statistics/recent')
}
export function getProjectBudgetUsage(projectId) {
  return request.get(`/statistics/project/${projectId}/budget-usage`)
}
export function getDashboardSummary() {
  return request.get('/dashboard/summary')
}
```

- [ ] **Step 2: 更新 approval.js**

新增：
```javascript
export function getApprovalHistory(params) {
  return request.get('/approvals/history', { params })
}
export function batchApprove(data) {
  return request.post('/approvals/batch', data)
}
```

- [ ] **Step 3: 更新 expense.js**

新增：
```javascript
export function getExpenseHistory(params) {
  return request.get('/expenses/history', { params })
}
export function getExpenseStatistics() {
  return request.get('/expenses/statistics')
}
```

- [ ] **Step 4: 更新 router/index.js**

新增路由（所有角色共用 + 角色守卫在组件内自行处理）：
```
/dashboard — 改为角色分发组件
/approvals/history — 审批历史
/expenses/history — 报销历史
/expenses/analysis — 经费分析（科研人员）
/finance/overview — 经费总览（学院/校级）
/finance/report — 经费报表（财务）
```

- [ ] **Step 5: Build 验证**

```bash
cd frontend && npm run build
```

Expected: exit code 0

---

### Task 6: 四个角色专属仪表盘

**Files:**
- Create: `frontend/src/views/dashboard/ResearcherDashboard.vue`
- Create: `frontend/src/views/dashboard/CollegeDashboard.vue`
- Create: `frontend/src/views/dashboard/SchoolDashboard.vue`
- Create: `frontend/src/views/dashboard/FinanceDashboard.vue`
- Modify: `frontend/src/views/Dashboard.vue` — 改为角色路由分发

**Spec trace:** 设计文档 §二 每角色仪表盘

- [ ] **Step 1: 改造 Dashboard.vue 为角色分发**

```vue
<template>
  <ResearcherDashboard v-if="userStore.isResearcher" />
  <CollegeDashboard v-else-if="userStore.isCollegeAdmin" />
  <SchoolDashboard v-else-if="userStore.isSchoolAdmin" />
  <FinanceDashboard v-else-if="userStore.isFinance" />
</template>

<script setup>
import { useUserStore } from '@/stores/user'
import ResearcherDashboard from './dashboard/ResearcherDashboard.vue'
import CollegeDashboard from './dashboard/CollegeDashboard.vue'
import SchoolDashboard from './dashboard/SchoolDashboard.vue'
import FinanceDashboard from './dashboard/FinanceDashboard.vue'

const userStore = useUserStore()
</script>
```

- [ ] **Step 2: ResearcherDashboard.vue**

布局：
- 顶部：4个 StatCard（项目总数/待审批/待审核/已审批经费）
- 中间左：月度报销趋势折线图（EChart，调用 getMonthlyTrend）
- 中间右：最近审批动态时间线（调用 getRecentActivities）
- 底部：我的项目经费使用 TOP5 进度条（调用 getDashboardSummary）

- [ ] **Step 3: CollegeDashboard.vue**

布局：
- 顶部：4个 StatCard（学院项目总数/待审批/本月审批/学院经费）
- 中间左：月度审批趋势折线图
- 中间右：项目状态分布饼图
- 底部：最近审批动态时间线

- [ ] **Step 4: SchoolDashboard.vue**

布局：
- 顶部：4个 StatCard（全校项目/待校级审批/经费总额/学院数）
- 中间：各学院项目数对比横向柱状图
- 底部左：项目类型分布饼图
- 底部右：最近动态时间线

- [ ] **Step 5: FinanceDashboard.vue**

布局：
- 顶部：4个 StatCard（待审核/本月已审/通过率/总报销金额）
- 中间左：月度报销趋势折线图
- 中间右：报销类别分布环形图
- 底部：最近审核动态时间线

- [ ] **Step 6: Build 验证**

```bash
cd frontend && npm run build
```

Expected: exit code 0

---

### Task 7: 审批历史 + 报销历史页面

**Files:**
- Create: `frontend/src/views/approval/ApprovalHistory.vue`
- Create: `frontend/src/views/expense/ExpenseHistory.vue`

**Spec trace:** 设计文档 §二 审批历史 + 报销历史

- [ ] **Step 1: ApprovalHistory.vue**

el-table 展示审批记录列：项目名、审批级别、结果（tag）、审批意见、审批时间。
支持按级别和结果筛选。分页。调用 getApprovalHistory API。
页面标题用 page-title-bar + page-title 样式。

- [ ] **Step 2: ExpenseHistory.vue**

el-table 展示报销记录列：项目名、类别、金额、发票号、状态（tag）、审核意见、申请日期。
支持按状态和类别筛选。分页。调用 getExpenseHistory API。

- [ ] **Step 3: Build 验证**

```bash
cd frontend && npm run build
```

Expected: exit code 0

---

### Task 8: 经费分析/总览/报表页面

**Files:**
- Create: `frontend/src/views/expense/ExpenseAnalysis.vue`
- Create: `frontend/src/views/finance/FinanceOverview.vue`
- Create: `frontend/src/views/finance/FinanceReport.vue`

**Spec trace:** 设计文档 §二 经费分析 + 经费总览 + 经费报表

- [ ] **Step 1: ExpenseAnalysis.vue（科研人员）**

布局：
- 顶部：统计卡片（总预算/已使用/剩余/执行率）
- 左侧：各项目预算执行率横向柱状图（调用 getFinanceSummary）
- 右侧：各类别经费占比环形图（调用 getExpenseStatistics → categoryDistribution）
- 底部：经费汇总明细表

- [ ] **Step 2: FinanceOverview.vue（学院/校级共用）**

布局：
- 根据角色显示"学院经费总览"或"校级经费总览"
- 顶部：汇总统计卡片
- 中间：各项目预算执行率排名表（含进度条，调用 getFinanceSummary）
- 底部：经费使用趋势柱状图（调用 getMonthlyTrend）

- [ ] **Step 3: FinanceReport.vue（财务专用）**

布局：
- 顶部：4个统计卡片（总预算/已报销/待审核/通过率）
- 中间：各项目预算执行率排名横向柱状图
- 底部：月度报销金额趋势折线图 + 报销类别分布饼图

- [ ] **Step 4: Build 验证**

```bash
cd frontend && npm run build
```

Expected: exit code 0

---

### Task 9: 改造项目列表 + 报销列表（增加图表统计区）

**Files:**
- Modify: `frontend/src/views/project/ProjectList.vue`
- Modify: `frontend/src/views/expense/ExpenseList.vue`

**Spec trace:** 设计文档 §二 项目总览改造 + 报销记录改造

- [ ] **Step 1: ProjectList.vue 增加统计区**

在筛选栏下方、表格上方，新增一行两个 EChart 小图表（各占一半宽度，高度 200px）：
- 左：项目状态分布饼图（调用 getProjectStatistics → statusDistribution）
- 右：项目类型分布柱状图（调用 getProjectStatistics → typeDistribution）

- [ ] **Step 2: ExpenseList.vue 增加统计卡片**

在表格上方新增一行4个统计卡片：
- 总报销金额、已通过金额、待审核金额、已驳回金额
调用 getExpenseStatistics API 获取数据。

- [ ] **Step 3: Build 验证**

```bash
cd frontend && npm run build
```

Expected: exit code 0

---

### Task 10: 更新侧边栏菜单

**Files:**
- Modify: `frontend/src/layout/components/Sidebar.vue`

**Spec trace:** 设计文档 §三 侧边栏菜单更新

- [ ] **Step 1: 更新 allMenus 数组**

```javascript
const allMenus = [
  { path: '/dashboard', label: '首页', icon: 'Odometer', roles: ['RESEARCHER', 'COLLEGE_ADMIN', 'SCHOOL_ADMIN', 'FINANCE'] },
  { path: '/projects', label: '项目管理', icon: 'Document', roles: ['RESEARCHER', 'COLLEGE_ADMIN', 'SCHOOL_ADMIN'] },
  { path: '/approval/college', label: '学院审批', icon: 'CircleCheck', roles: ['COLLEGE_ADMIN'] },
  { path: '/approval/school', label: '校级审批', icon: 'Select', roles: ['SCHOOL_ADMIN'] },
  { path: '/approvals/history', label: '审批历史', icon: 'Clock', roles: ['RESEARCHER', 'COLLEGE_ADMIN', 'SCHOOL_ADMIN'] },
  { path: '/expenses', label: '报销管理', icon: 'Tickets', roles: ['RESEARCHER'] },
  { path: '/expenses/audit', label: '报销审核', icon: 'Tickets', roles: ['FINANCE'] },
  { path: '/expenses/history', label: '报销记录', icon: 'Document', roles: ['FINANCE'] },
  { path: '/expenses/analysis', label: '经费分析', icon: 'Coin', roles: ['RESEARCHER'] },
  { path: '/finance/overview', label: '经费总览', icon: 'DataAnalysis', roles: ['COLLEGE_ADMIN', 'SCHOOL_ADMIN'] },
  { path: '/finance/report', label: '经费报表', icon: 'DataAnalysis', roles: ['FINANCE'] },
  { path: '/settlements', label: '经费结算', icon: 'Coin', roles: ['FINANCE'] },
  { path: '/profile', label: '个人中心', icon: 'User', roles: ['RESEARCHER', 'COLLEGE_ADMIN', 'SCHOOL_ADMIN', 'FINANCE'] },
]
```

- [ ] **Step 2: Build 验证**

```bash
cd frontend && npm run build
```

Expected: exit code 0

---

### Task 11: 端到端验证 + 后端重启

- [ ] **Step 1: 后端编译并重启**

```bash
cd backend && mvn compile -q
```

确认8080端口可用后重启后端。

- [ ] **Step 2: 前端 build 验证**

```bash
cd frontend && npm run build
```

Expected: exit code 0

- [ ] **Step 3: 浏览器验证**

用4个账号分别登录，验证：
- researcher1: 首页显示科研人员仪表盘，侧边栏有7个菜单项，图表正常渲染
- college_admin: 首页显示学院仪表盘，侧边栏有6个菜单项
- school_admin: 首页显示校级仪表盘，侧边栏有6个菜单项
- finance1: 首页显示财务仪表盘，侧边栏有6个菜单项
