USE research_management;

DELIMITER //

DROP PROCEDURE IF EXISTS sp_settle_project //

CREATE PROCEDURE sp_settle_project(IN p_project_id BIGINT, IN p_handler_id BIGINT)
BEGIN
    DECLARE v_total_budget DECIMAL(12,2);
    DECLARE v_total_expense DECIMAL(12,2);
    DECLARE v_balance DECIMAL(12,2);
    DECLARE v_project_exists INT;

    SELECT COUNT(*) INTO v_project_exists
    FROM research_project WHERE id = p_project_id AND status = 'APPROVED';

    IF v_project_exists = 0 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = '项目不存在或状态不允许结算';
    END IF;

    SELECT budget_total INTO v_total_budget
    FROM research_project WHERE id = p_project_id;

    SELECT COALESCE(SUM(amount), 0) INTO v_total_expense
    FROM expense_claim
    WHERE project_id = p_project_id AND status = 'APPROVED';

    SET v_balance = v_total_budget - v_total_expense;

    INSERT INTO expense_settlement (project_id, total_budget, total_expense, balance, handler_id, remark)
    VALUES (p_project_id, v_total_budget, v_total_expense, v_balance, p_handler_id, '系统自动结算');

    UPDATE research_project SET status = 'SETTLED', update_time = NOW() WHERE id = p_project_id;

    SELECT v_total_budget AS total_budget, v_total_expense AS total_expense, v_balance AS balance;
END //

DELIMITER ;
