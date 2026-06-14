# Expense Flow Enhancement Spec

## 1. Status State Machine

### Current
```
PENDING -> APPROVED | REJECTED
```

### New
```
PENDING_COLLEGE  -> 院系审核中 (初始状态)
PENDING_FINANCE  -> 财务审核中 (院系通过后)
APPROVED         -> 审核通过 (财务通过后)
REJECTED         -> 已驳回 (任何环节驳回)
WITHDRAWN        -> 已撤回 (研究员主动撤回)
PAID             -> 已打款 (财务打款后)
```

Transitions:
- `submit` : (none) -> PENDING_COLLEGE
- `college-approve` : PENDING_COLLEGE -> PENDING_FINANCE
- `college-reject` : PENDING_COLLEGE -> REJECTED
- `finance-approve` : PENDING_FINANCE -> APPROVED
- `finance-reject` : PENDING_FINANCE -> REJECTED
- `withdraw` : PENDING_COLLEGE -> WITHDRAWN (only by applicant)
- `resubmit` : WITHDRAWN -> PENDING_COLLEGE (modify + resubmit)
- `pay` : APPROVED -> PAID (only by FINANCE)

## 2. Feature 1: Multi-Level Approval

### DB Changes
- `expense_claim` add: `college_opinion TEXT`, `college_audit_time DATETIME`, `finance_opinion TEXT`, `finance_audit_time DATETIME`
- `expense_audit` add: `audit_type VARCHAR(20)` values: COLLEGE / FINANCE

### New Backend Endpoints
- `GET /api/expenses/pending-college` — COLLEGE_ADMIN: list PENDING_COLLEGE expenses in their department
- `POST /api/expenses/{id}/college-audit` — COLLEGE_ADMIN: approve/reject with opinion
  - Request: `{ result: "APPROVED"|"REJECTED", opinion: string }`
  - Approve: status -> PENDING_FINANCE, set college_opinion + college_audit_time
  - Reject: status -> REJECTED, set college_opinion + college_audit_time
- `GET /api/expenses/pending-finance` — FINANCE: list PENDING_FINANCE expenses (replaces old /pending)
- `POST /api/expenses/{id}/finance-audit` — FINANCE: approve/reject with opinion (replaces old /audit)
  - Approve: status -> APPROVED, set finance_opinion + finance_audit_time
  - Reject: status -> REJECTED, set finance_opinion + finance_audit_time

### Service Logic
- College audit: only PENDING_COLLEGE can be audited
- Finance audit: only PENDING_FINANCE can be audited
- Both create an `expense_audit` record with `audit_type`
- Data scoping: COLLEGE_ADMIN sees only department expenses; FINANCE sees all

### Frontend
- New page: `CollegeExpenseAudit.vue` for COLLEGE_ADMIN (same layout as ExpenseAudit)
- Modify: `ExpenseAudit.vue` for FINANCE now calls `/pending-finance` + `/finance-audit`
- Sidebar: COLLEGE_ADMIN gets new menu item "报销审核" -> `/expenses/college-audit`
- Router: new route `/expenses/college-audit` with `roles: ['COLLEGE_ADMIN']`

### SecurityConfig
- `/api/expenses/pending-college` -> COLLEGE_ADMIN
- `/api/expenses/*/college-audit` -> COLLEGE_ADMIN
- `/api/expenses/pending-finance` -> FINANCE
- `/api/expenses/*/finance-audit` -> FINANCE
- Remove old: `/api/expenses/pending` (FINANCE), `/api/expenses/*/audit` (FINANCE)

## 3. Feature 2: Withdraw / Modify

### Backend Endpoints
- `POST /api/expenses/{id}/withdraw` — RESEARCHER: withdraw own PENDING_COLLEGE expense
  - Only status PENDING_COLLEGE can be withdrawn
  - Only the applicant (applicant_id = current user) can withdraw
  - Status -> WITHDRAWN
  - Creates audit record with audit_type=WITHDRAW
- `PUT /api/expenses/{id}` — RESEARCHER: modify own WITHDRAWN expense
  - Only status WITHDRAWN can be modified
  - Only the applicant can modify
  - Request body: same fields as submit (projectId, category, amount, invoiceNo, description, invoiceFile, payeeAccount, payeeName)
  - Does NOT change status; caller must then call resubmit
- `POST /api/expenses/{id}/resubmit` — RESEARCHER: resubmit modified WITHDRAWN expense
  - Only status WITHDRAWN can be resubmitted
  - Status -> PENDING_COLLEGE
  - Updates apply_date to now

### Frontend
- ExpenseList: rows with status PENDING_COLLEGE show "撤回" button (only for RESEARCHER role)
- ExpenseList: rows with status WITHDRAWN show "修改" button -> navigate to edit page
- New page or reuse ExpenseApply: edit mode for WITHDRAWN expenses (prefill form, submit calls resubmit)
- Status tag colors: WITHDRAWN = info (gray)

## 4. Feature 3: Invoice Attachment Upload

### DB Changes
- `expense_claim` add: `invoice_file VARCHAR(255)` — relative file path

### Backend
- New `FileController`:
  - `POST /api/files/upload` — accepts MultipartFile, validates type (jpg/png/jpeg/pdf), saves to `uploads/invoice/{uuid}.{ext}`, returns `{ url: "/uploads/invoice/{uuid}.{ext}" }`
  - Max file size: 10MB
- New `WebMvcConfig` implements WebMvcConfigurer:
  - `addResourceHandlers`: map `/uploads/**` -> `file:uploads/`
- Static serving: uploaded files accessible at `http://localhost:8080/uploads/invoice/xxx.jpg`

### application.yml
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 10MB
      max-request-size: 10MB
```

### Frontend
- ExpenseApply: add `el-upload` component with:
  - action="/api/files/upload"
  - accept=".jpg,.jpeg,.png,.pdf"
  - list-type="picture-card" for images
  - Show thumbnail preview after upload
  - Store returned URL in form.invoiceFile
- ExpenseList / History: show invoice thumbnail icon, click to open full image in new tab
- ExpenseApply: add payee_account + payee_name fields (text inputs)

## 5. Feature 4: Payment (打款)

### DB Changes
- `expense_claim` add: `pay_time DATETIME`, `payee_account VARCHAR(50)`, `payee_name VARCHAR(50)`

### Backend Endpoint
- `POST /api/expenses/{id}/pay` — FINANCE: mark APPROVED expense as paid
  - Only APPROVED status can be paid
  - Status -> PAID
  - Set pay_time = now
- Data for payee_account + payee_name comes from the expense_claim record (set during submit)

### Frontend
- ExpenseAudit (FINANCE): rows with APPROVED status show "打款" button
- Click "打款" -> confirm dialog -> calls pay endpoint
- ExpenseList: PAID status shows green tag with "已打款"
- FinanceDashboard: add PAID count to stats

## 6. DB Migration (Single SQL)

```sql
ALTER TABLE expense_claim
  ADD COLUMN college_opinion TEXT COMMENT 'College audit opinion',
  ADD COLUMN college_audit_time DATETIME COMMENT 'College audit time',
  ADD COLUMN finance_opinion TEXT COMMENT 'Finance audit opinion',
  ADD COLUMN finance_audit_time DATETIME COMMENT 'Finance audit time',
  ADD COLUMN invoice_file VARCHAR(255) COMMENT 'Invoice attachment path',
  ADD COLUMN pay_time DATETIME COMMENT 'Payment time',
  ADD COLUMN payee_account VARCHAR(50) COMMENT 'Payee bank account',
  ADD COLUMN payee_name VARCHAR(50) COMMENT 'Payee name';

ALTER TABLE expense_audit
  ADD COLUMN audit_type VARCHAR(20) COMMENT 'COLLEGE, FINANCE, or WITHDRAW';

UPDATE expense_claim SET status = 'PENDING_COLLEGE' WHERE status = 'PENDING';
UPDATE expense_claim SET status = 'APPROVED' WHERE status = 'APPROVED';
UPDATE expense_claim SET status = 'REJECTED' WHERE status = 'REJECTED';
```

Note: existing APPROVED/REJECTED records keep their status. Only PENDING becomes PENDING_COLLEGE.

## 7. Entity Changes

### ExpenseClaim.java — add fields:
```java
private String collegeOpinion;
private LocalDateTime collegeAuditTime;
private String financeOpinion;
private LocalDateTime financeAuditTime;
private String invoiceFile;
private LocalDateTime payTime;
private String payeeAccount;
private String payeeName;
```

### ExpenseAudit.java — add field:
```java
private String auditType;
```

### ExpenseClaimRequest.java — add fields:
```java
private String invoiceFile;
private String payeeAccount;
private String payeeName;
```

## 8. SecurityConfig Full Rules (Updated)

```java
.antMatchers("/api/expenses/pending-college").hasRole("COLLEGE_ADMIN")
.antMatchers("/api/expenses/*/college-audit").hasRole("COLLEGE_ADMIN")
.antMatchers("/api/expenses/pending-finance").hasRole("FINANCE")
.antMatchers("/api/expenses/*/finance-audit").hasRole("FINANCE")
.antMatchers("/api/expenses/*/withdraw").hasRole("RESEARCHER")
.antMatchers("/api/expenses/*/pay").hasRole("FINANCE")
.antMatchers("/api/files/upload").authenticated()
.antMatchers("/api/files/**").permitAll()
.antMatchers("/api/settlements/**").hasRole("FINANCE")
.antMatchers("/api/**").authenticated()
```

## 9. Frontend Route & Sidebar Updates

### New Routes
- `/expenses/college-audit` — CollegeExpenseAudit.vue, roles: COLLEGE_ADMIN

### Sidebar Changes
- COLLEGE_ADMIN: add `{ path: '/expenses/college-audit', label: '报销审核', icon: 'Tickets' }`
- FINANCE: change `/expenses/audit` label to "报销审核" (no path change, just backend calls change)

### Frontend API (expense.js) — New Functions
```js
export function getPendingCollegeExpenses(params)   // GET /expenses/pending-college
export function collegeAuditExpense(id, data)        // POST /expenses/{id}/college-audit
export function getPendingFinanceExpenses(params)     // GET /expenses/pending-finance
export function financeAuditExpense(id, data)         // POST /expenses/{id}/finance-audit
export function withdrawExpense(id)                  // POST /expenses/{id}/withdraw
export function updateExpense(id, data)               // PUT /expenses/{id}
export function resubmitExpense(id)                  // POST /expenses/{id}/resubmit
export function payExpense(id)                        // POST /expenses/{id}/pay
export function uploadFile(formData)                  // POST /files/upload
```

## 10. Status Display Map (Frontend)

| Status | Chinese | Tag Type |
|--------|---------|----------|
| PENDING_COLLEGE | 待院系审核 | warning |
| PENDING_FINANCE | 待财务审核 | warning |
| APPROVED | 已通过 | success |
| REJECTED | 已驳回 | danger |
| WITHDRAWN | 已撤回 | info |
| PAID | 已打款 | success |

## 11. Statistics Impact

- StatisticsController.expenseStatistics statusDistribution must include all 6 statuses
- EXPENSE_STATUS_MAP in StatisticsController: add PENDING_COLLEGE, PENDING_FINANCE, WITHDRAWN, PAID mappings
- Dashboards showing expense stats must handle new statuses

## 12. Files to Modify (Backend)

| File | Change |
|------|--------|
| ExpenseClaim.java | +8 fields |
| ExpenseAudit.java | +1 field (auditType) |
| ExpenseClaimRequest.java | +3 fields (invoiceFile, payeeAccount, payeeName) |
| ExpenseService.java | +5 method signatures (collegeAudit, financeAudit, withdraw, update, resubmit, pay) |
| ExpenseServiceImpl.java | implement all new methods |
| ExpenseController.java | +6 endpoints (pending-college, college-audit, pending-finance, finance-audit, withdraw, update, resubmit, pay) |
| SecurityConfig.java | update rules |
| StatisticsController.java | update EXPENSE_STATUS_MAP |
| FileController.java (NEW) | file upload endpoint |
| WebMvcConfig.java (NEW) | static resource mapping for /uploads/** |
| application.yml | add multipart config |

## 13. Files to Modify (Frontend)

| File | Change |
|------|--------|
| expense.js | +9 API functions |
| router/index.js | +1 route (college-audit) |
| Sidebar.vue | +1 menu item for COLLEGE_ADMIN |
| ExpenseApply.vue | +el-upload + payee fields + edit mode |
| ExpenseList.vue | +withdraw/modify buttons + new status tags + invoice preview |
| ExpenseAudit.vue | change to call finance endpoints |
| CollegeExpenseAudit.vue (NEW) | college audit page |
| ExpenseHistory.vue | update status display |
| StatisticsController impact: all dashboards showing expense stats |

## 14. Out of Scope

- No new database tables
- No invoice OCR
- No bank integration
- No notification system (email/SMS)
- No approval workflow engine (hardcoded state machine)
