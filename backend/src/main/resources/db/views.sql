USE research_management;

CREATE OR REPLACE VIEW v_project_budget_summary AS
SELECT
    p.id AS project_id,
    p.project_name,
    p.project_type,
    p.status,
    p.applicant_id,
    u.real_name AS applicant_name,
    p.budget_total,
    COALESCE(b.total_budget, 0) AS total_budget_detail,
    COALESCE(e.total_expense, 0) AS total_expense,
    COALESCE(p.budget_total - COALESCE(e.total_expense, 0), 0) AS balance
FROM research_project p
LEFT JOIN sys_user u ON p.applicant_id = u.id
LEFT JOIN (
    SELECT project_id, SUM(amount) AS total_budget
    FROM budget_item
    GROUP BY project_id
) b ON p.id = b.project_id
LEFT JOIN (
    SELECT project_id, SUM(amount) AS total_expense
    FROM expense_claim
    WHERE status = 'APPROVED'
    GROUP BY project_id
) e ON p.id = e.project_id;
