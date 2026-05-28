-- ============================================================================
-- Rwanda Government ERP - Database Schema Setup
-- Run this script AFTER the Spring Boot application has created the tables
-- (Hibernate ddl-auto=update will create the base tables)
-- ============================================================================

-- 1. Create the messages table if not already created by Hibernate
CREATE TABLE IF NOT EXISTS messages (
    id BIGSERIAL PRIMARY KEY,
    employee_id BIGINT NOT NULL REFERENCES employees(id),
    message TEXT NOT NULL,
    month_year VARCHAR(20) NOT NULL,
    sent_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Create a function that generates the notification message
CREATE OR REPLACE FUNCTION generate_payslip_message()
RETURNS TRIGGER AS $$
DECLARE
    v_first_name VARCHAR(255);
    v_employee_code VARCHAR(255);
    v_month_year VARCHAR(20);
    v_amount NUMERIC(15,2);
    v_message TEXT;
BEGIN
    -- Get employee details
    SELECT e.first_name, em.employee_code
    INTO v_first_name, v_employee_code
    FROM employees e
    JOIN employments em ON em.employee_id = e.id
    WHERE e.id = NEW.employee_id_fk;

    -- Format month/year
    v_month_year := LPAD(NEW.month::TEXT, 2, '0') || '/' || NEW.year::TEXT;

    -- Get net salary amount
    v_amount := NEW.net_salary;

    -- Format the message as required
    v_message := 'Dear ' || v_first_name || ' Your salary of ' || v_month_year ||
                 ' from RCA ' || v_amount || ' FRW has been credited to your ' ||
                 v_employee_code || ' account Successfully.';

    -- Insert the message into messages table
    INSERT INTO messages (employee_id, message, month_year, sent_at)
    VALUES (NEW.employee_id_fk, v_message, v_month_year, CURRENT_TIMESTAMP);

    -- Update the payslip status to PAID
    UPDATE payslips SET status = 'PAID' WHERE id = NEW.id;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 3. Create the trigger that fires AFTER INSERT on payslips
DROP TRIGGER IF EXISTS payslip_notification_trigger ON payslips;

CREATE TRIGGER payslip_notification_trigger
    AFTER INSERT ON payslips
    FOR EACH ROW
    EXECUTE FUNCTION generate_payslip_message();

-- 4. Create a stored procedure to approve all pending payslips for a month/year
-- This uses a CURSOR as required
CREATE OR REPLACE PROCEDURE approve_payroll(
    p_month INTEGER,
    p_year INTEGER
)
LANGUAGE plpgsql
AS $$
DECLARE
    payslip_cursor CURSOR FOR
        SELECT id, employee_id_fk, net_salary, month, year
        FROM payslips
        WHERE month = p_month AND year = p_year AND status = 'PENDING';

    v_id BIGINT;
    v_employee_id BIGINT;
    v_net_salary NUMERIC(15,2);
    v_month INTEGER;
    v_year INTEGER;
    v_first_name VARCHAR(255);
    v_employee_code VARCHAR(255);
    v_month_year VARCHAR(20);
    v_message TEXT;
BEGIN
    OPEN payslip_cursor;

    LOOP
        FETCH payslip_cursor INTO v_id, v_employee_id, v_net_salary, v_month, v_year;
        EXIT WHEN NOT FOUND;

        -- Get employee details
        SELECT e.first_name, em.employee_code
        INTO v_first_name, v_employee_code
        FROM employees e
        JOIN employments em ON em.employee_id = e.id
        WHERE e.id = v_employee_id;

        -- Format month/year
        v_month_year := LPAD(v_month::TEXT, 2, '0') || '/' || v_year::TEXT;

        -- Format the message
        v_message := 'Dear ' || v_first_name || ' Your salary of ' || v_month_year ||
                     ' from RCA ' || v_net_salary || ' FRW has been credited to your ' ||
                     v_employee_code || ' account Successfully.';

        -- Insert the message
        INSERT INTO messages (employee_id, message, month_year, sent_at)
        VALUES (v_employee_id, v_message, v_month_year, CURRENT_TIMESTAMP);

        -- Update payslip status to PAID
        UPDATE payslips SET status = 'PAID' WHERE id = v_id;
    END LOOP;

    CLOSE payslip_cursor;
END;
$$;

-- 5. Create a view for payroll summary
CREATE OR REPLACE VIEW payroll_summary AS
SELECT
    p.id AS payslip_id,
    em.employee_code AS emp_code,
    e.first_name || ' ' || e.last_name AS full_name,
    p.base_salary,
    p.house_amount,
    p.transport_amount,
    p.gross_salary,
    p.tax_amount,
    p.pansion_amount,
    p.medical_insurance_amount,
    p.other_amount,
    p.net_salary,
    p.status,
    p.month,
    p.year
FROM payslips p
JOIN employees e ON e.id = p.employee_id_fk
LEFT JOIN employments em ON em.employee_id = e.id;

-- 6. Create indexes for performance
CREATE INDEX IF NOT EXISTS idx_payslips_employee_month_year ON payslips(employee_id_fk, month, year);
CREATE INDEX IF NOT EXISTS idx_payslips_status ON payslips(status);
CREATE INDEX IF NOT EXISTS idx_messages_employee ON messages(employee_id);
CREATE INDEX IF NOT EXISTS idx_employments_status ON employments(status);
CREATE INDEX IF NOT EXISTS idx_employees_email ON employees(email);
