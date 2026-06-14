USE research_management;

DELIMITER //

DROP TRIGGER IF EXISTS trg_check_budget //

CREATE TRIGGER trg_check_budget
BEFORE INSERT ON expense_claim
FOR EACH ROW
BEGIN
    DECLARE v_budget DECIMAL(12,2);
    DECLARE v_used DECIMAL(12,2);

    SELECT COALESCE(SUM(amount), 0) INTO v_budget
    FROM budget_item
    WHERE project_id = NEW.project_id AND category = NEW.category;

    SELECT COALESCE(SUM(amount), 0) INTO v_used
    FROM expense_claim
    WHERE project_id = NEW.project_id AND category = NEW.category AND status = 'APPROVED';

    IF v_budget > 0 AND (v_used + NEW.amount) > v_budget THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = CONCAT('Budget exceeded. Budget: ', v_budget, ', Used: ', v_used, ', This: ', NEW.amount);
    END IF;
END //

DROP TRIGGER IF EXISTS trg_auto_project_status //

CREATE TRIGGER trg_auto_project_status
AFTER INSERT ON project_approval
FOR EACH ROW
BEGIN
    IF NEW.approval_level = 'COLLEGE' AND NEW.result = 'APPROVED' THEN
        UPDATE research_project SET status = 'PENDING_SCHOOL', update_time = NOW() WHERE id = NEW.project_id;
    ELSEIF NEW.approval_level = 'COLLEGE' AND NEW.result = 'REJECTED' THEN
        UPDATE research_project SET status = 'REJECTED', update_time = NOW() WHERE id = NEW.project_id;
    ELSEIF NEW.approval_level = 'SCHOOL' AND NEW.result = 'APPROVED' THEN
        UPDATE research_project SET status = 'APPROVED', update_time = NOW() WHERE id = NEW.project_id;
    ELSEIF NEW.approval_level = 'SCHOOL' AND NEW.result = 'REJECTED' THEN
        UPDATE research_project SET status = 'REJECTED', update_time = NOW() WHERE id = NEW.project_id;
    END IF;
END //

DELIMITER ;
