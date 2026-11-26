-- UC-42 bước 2: danh sách doanh nghiệp hiện ngày kích hoạt (BR-01.8).
ALTER TABLE company ADD COLUMN activated_at TIMESTAMPTZ;

-- Doanh nghiệp có từ trước: lấy thời điểm tạo bản đăng ký của Admin đầu tiên (gần đúng, không lưu thời điểm kích hoạt).
UPDATE company c SET activated_at = sub.created_at
FROM (
  SELECT e.company_id, min(pr.created_at) AS created_at
  FROM pending_registration pr
  JOIN user_account u ON u.id = pr.user_account_id
  JOIN employee e ON e.id = u.employee_id
  WHERE pr.organization_type = 'COMPANY' AND pr.status = 'ACTIVATED'
  GROUP BY e.company_id
) sub
WHERE sub.company_id = c.id;
