-- Pre-test data for the official demo on Thursday 03/12/2026 (docs/demo-plan.md, docs/huong-dan-demo.md).
-- Run right after loading the demo data (README.md section 4), with the backend STOPPED, then start the backend.
--
--   psql -v ON_ERROR_STOP=1 -d mealplatform \
--        -v mail1=khai@gmail.com -v mail2=chuan@gmail.com -v mail3=thanh@gmail.com \
--        -v mail4=hue@gmail.com  -v mail5=nhung@gmail.com -f pretest-demo.sql
--
-- mailN is the real mailbox of the member running task N. Accounts that receive email in task N are renamed to
-- plus aliases of that mailbox (e.g. khai+bep12@gmail.com), so every email of the task lands in that member's inbox.
--
-- What it adds on top of the demo data:
--   1. Real-mailbox aliases for the accounts that receive email during the demo.
--   2. An Phát: the two orders of 27/11 confirmed by the company, so the week 23/11-29/11 has 10 completed orders
--      waiting for a statement (task 5).
--   3. An Phát, week 30/11: bookings and orders of 30/11, 01/12, 02/12 in every delivery state (completed by the
--      company, received short with a reason, completed by the supplier, delivered, out for delivery); bookings of
--      03/12 still open (the close job turns them into orders at 09:30 and 15:00 on demo day); NV001 keeps both
--      shifts of 03/12 free and has one cancelled booking for the "Suất đã đặt" page.
--   4. Week 07/12 (draft): every line filled from the week before except three lines of "Suất thường" on
--      Monday 07/12 Trưa (Món mặn 2, Canh 1, Xào 1), left empty for task 4 to fill and publish.
-- Everything runs in one transaction; it stops without changes if the database is not a fresh demo load.

\set ON_ERROR_STOP on
\if :{?mail1}
\else
  \echo 'Missing -v mail1=<member 1 mailbox>. All of mail1..mail5 are required; see the header of this file.'
  \quit
\endif
\if :{?mail2}
\else
  \echo 'Missing -v mail2=<member 2 mailbox>. All of mail1..mail5 are required; see the header of this file.'
  \quit
\endif
\if :{?mail3}
\else
  \echo 'Missing -v mail3=<member 3 mailbox>. All of mail1..mail5 are required; see the header of this file.'
  \quit
\endif
\if :{?mail4}
\else
  \echo 'Missing -v mail4=<member 4 mailbox>. All of mail1..mail5 are required; see the header of this file.'
  \quit
\endif
\if :{?mail5}
\else
  \echo 'Missing -v mail5=<member 5 mailbox>. All of mail1..mail5 are required; see the header of this file.'
  \quit
\endif

BEGIN;

SELECT set_config('pretest.mail1', :'mail1', true), set_config('pretest.mail2', :'mail2', true),
       set_config('pretest.mail3', :'mail3', true), set_config('pretest.mail4', :'mail4', true),
       set_config('pretest.mail5', :'mail5', true);

-- "ten@gmail.com" + "bep12" -> "ten+bep12@gmail.com"
CREATE FUNCTION pg_temp.alias(member int, tag text) RETURNS text LANGUAGE sql AS $$
  SELECT split_part(m, '@', 1) || '+' || tag || '@' || split_part(m, '@', 2)
  FROM (SELECT lower(trim(current_setting('pretest.mail' || member))) AS m) x
$$;

DO $$
DECLARE c bigint;
BEGIN
  FOR i IN 1..5 LOOP
    IF current_setting('pretest.mail' || i) !~ '^[^@+\s]+@[^@\s]+\.[^@\s]+$' THEN
      RAISE EXCEPTION 'mail% must be a plain address without "+", got "%"', i, current_setting('pretest.mail' || i);
    END IF;
  END LOOP;
  SELECT id INTO c FROM contract WHERE contract_no = 'HĐ-2026-0001';
  IF c IS NULL OR EXISTS (SELECT 1 FROM meal_order WHERE contract_id = c AND service_date > '2026-11-27')
     OR EXISTS (SELECT 1 FROM meal_registration r JOIN shift_day d ON d.id = r.shift_day_id
                JOIN weekly_menu w ON w.id = d.weekly_menu_id WHERE w.contract_id = c AND d.service_date >= '2026-11-30') THEN
    RAISE EXCEPTION 'Not a fresh demo load: reload the demo data (README.md section 4) and run this script again.';
  END IF;
END $$;

-- ---------------------------------------------------------------------------------------------------------------
-- 1. Real mailboxes (who reads which email is listed in docs/huong-dan-demo.md section 2)
-- ---------------------------------------------------------------------------------------------------------------
UPDATE user_account u SET email = pg_temp.alias(m.member, m.tag)
FROM (VALUES
  ('bep12.demo@example.test', 1, 'bep12'),      -- Bếp Thủ Đức Xanh: duyệt hồ sơ (task 1), nhận lời mời (task 2)
  ('bep13.demo@example.test', 1, 'bep13'),      -- Suất Ăn Đông Á: hồ sơ đã gửi lại, duyệt hoặc yêu cầu bổ sung
  ('congty6.demo@example.test', 1, 'tantien'),  -- Tân Tiến: thư mở khóa doanh nghiệp (task 1)
  ('congty3.demo@example.test', 2, 'phuongdong'), -- Phương Đông: thư bếp chấp nhận lời mời (task 2)
  ('congty4.demo@example.test', 2, 'hungthinh'),  -- Hưng Thịnh: thư bếp từ chối lời mời (task 2)
  ('congty5.demo@example.test', 2, 'binhminh'),   -- Bình Minh: người gửi lời mời; Thủ Đức Xanh trả lời về đây
  ('congty2.demo@example.test', 3, 'saoviet'),    -- Sao Việt: bảng giá, hợp đồng kèm PDF (task 3), hủy hợp đồng (task 5)
  ('bep.demo@example.test', 3, 'phucloc'),        -- Bếp Phúc Lộc: thư doanh nghiệp xác nhận bảng giá, hợp đồng, thanh toán
  ('nv001.anphat@example.test', 4, 'nv001'),      -- Nhân viên An Phát: thư công bố thực đơn tuần (task 4)
  ('congty.demo@example.test', 5, 'anphat')       -- An Phát: xuất giao, đã giao, bảng kê, nhắc quá hạn (task 5)
) AS m(email, member, tag)
WHERE u.email = m.email;

-- ---------------------------------------------------------------------------------------------------------------
-- 2. An Phát 27/11: the company confirmed both orders that evening (full quantities)
-- ---------------------------------------------------------------------------------------------------------------
UPDATE order_line l SET accepted_qty = l.delivered_qty
FROM meal_order o
WHERE l.meal_order_id = o.id AND l.line_type = 'PORTION' AND o.order_code LIKE 'HĐ-2026-0001-20261127-%';

UPDATE meal_order o SET status = 'COMPLETED', completed_by_type = 'COMPANY',
       completed_at = o.delivered_at + interval '25 minutes',
       confirmed_by_id = (SELECT id FROM user_account WHERE email = pg_temp.alias(5, 'anphat')),
       total_amount = (SELECT sum(l.accepted_qty * l.unit_price) FROM order_line l
                       WHERE l.meal_order_id = o.id AND l.line_type = 'PORTION')
WHERE o.order_code LIKE 'HĐ-2026-0001-20261127-%';

-- ---------------------------------------------------------------------------------------------------------------
-- 3. An Phát week 30/11: copy last week's bookings day by day (same weekday and shift). Each chosen dish is mapped
--    through its structure item (e.g. "Món mặn 1") to the dish of this week's menu, so every booking follows the
--    structure of its portion.
-- ---------------------------------------------------------------------------------------------------------------
CREATE TEMP TABLE day_map ON COMMIT DROP AS
SELECT s0.id AS src, s1.id AS dst, s1.service_date, s1.meal_shift_id, s1.open_at, s1.close_at, s1.delivery_at
FROM shift_day s0
JOIN weekly_menu w0 ON w0.id = s0.weekly_menu_id
JOIN shift_day s1 ON s1.meal_shift_id = s0.meal_shift_id AND s1.service_date = s0.service_date + 7
JOIN weekly_menu w1 ON w1.id = s1.weekly_menu_id AND w1.status = 'PUBLISHED'
WHERE w0.contract_id = (SELECT id FROM contract WHERE contract_no = 'HĐ-2026-0001')
  AND s1.service_date BETWEEN '2026-11-30' AND '2026-12-03';

CREATE TEMP TABLE reg_map (src bigint, dst bigint) ON COMMIT DROP;

DO $$
DECLARE
  m record; r record; new_id bigint;
  nv001 bigint := (SELECT employee_id FROM user_account WHERE email = pg_temp.alias(4, 'nv001'));
BEGIN
  FOR m IN SELECT * FROM day_map ORDER BY service_date, meal_shift_id LOOP
    FOR r IN SELECT * FROM meal_registration WHERE shift_day_id = m.src AND status = 'LOCKED' ORDER BY id LOOP
      -- NV001 keeps 03/12 free so the demo can book it (task 4).
      CONTINUE WHEN m.service_date = '2026-12-03' AND r.employee_id = nv001;
      -- About one employee in twelve skips a given day (leave, business trip), so daily counts differ from last week.
      CONTINUE WHEN abs(hashtext(r.employee_id || ':' || m.service_date)) % 12 = 0 AND r.employee_id <> nv001;
      INSERT INTO meal_registration (placed_at, updated_at, status, employee_id, shift_day_id, serving_menu_id, portion_id,
                                     service_date, meal_type_id)
      VALUES (r.placed_at + interval '7 days', r.updated_at + interval '7 days',
              CASE WHEN m.service_date < '2026-12-03' THEN 'LOCKED' ELSE 'PLACED' END,
              r.employee_id, m.dst, r.serving_menu_id, r.portion_id, m.service_date, r.meal_type_id)
      RETURNING id INTO new_id;
      INSERT INTO reg_map VALUES (r.id, new_id);
    END LOOP;
  END LOOP;

  -- One cancelled booking of NV001 on 03/12 Trưa (shows "Đã hủy" on the "Suất đã đặt" page).
  SELECT x.* INTO r FROM meal_registration x JOIN day_map dm ON dm.src = x.shift_day_id
  WHERE dm.service_date = '2026-12-03' AND dm.meal_shift_id = (SELECT min(meal_shift_id) FROM day_map)
  ORDER BY (x.employee_id = nv001) DESC, x.id LIMIT 1;
  INSERT INTO meal_registration (placed_at, updated_at, status, employee_id, shift_day_id, serving_menu_id, portion_id,
                                 service_date, meal_type_id)
  SELECT timestamptz '2026-12-02 15:10+07', timestamptz '2026-12-02 16:40+07', 'CANCELLED', nv001, dm.dst,
         r.serving_menu_id, r.portion_id, dm.service_date, r.meal_type_id
  FROM day_map dm WHERE dm.src = r.shift_day_id
  RETURNING id INTO new_id;
  INSERT INTO reg_map VALUES (r.id, new_id);
END $$;

INSERT INTO meal_registration_dish (meal_registration_id, dish_id)
SELECT rm.dst, c1.dish_id
FROM reg_map rm
JOIN meal_registration r0 ON r0.id = rm.src
JOIN meal_registration r1 ON r1.id = rm.dst
JOIN meal_registration_dish rd ON rd.meal_registration_id = r0.id
JOIN portion_dish_group g ON g.portion_id = r0.portion_id
JOIN portion_item pi ON pi.portion_dish_group_id = g.id
JOIN menu_cell c0 ON c0.shift_day_id = r0.shift_day_id AND c0.serving_menu_id = r0.serving_menu_id
                 AND c0.dish_structure_item_id = pi.dish_structure_item_id AND c0.dish_id = rd.dish_id
JOIN menu_cell c1 ON c1.shift_day_id = r1.shift_day_id AND c1.serving_menu_id = r1.serving_menu_id
                 AND c1.dish_structure_item_id = c0.dish_structure_item_id
WHERE c1.dish_id IS NOT NULL AND NOT c1.hidden
GROUP BY rm.dst, c1.dish_id;

DO $$
BEGIN
  IF EXISTS (SELECT 1 FROM reg_map rm WHERE NOT EXISTS
             (SELECT 1 FROM meal_registration_dish d WHERE d.meal_registration_id = rm.dst)) THEN
    RAISE EXCEPTION 'A copied booking has no dish: the menu of week 30/11 does not match last week.';
  END IF;
END $$;

-- Shift days: 30/11 to 02/12 opened and closed (orders below), 03/12 opened and waiting for the close job.
UPDATE shift_day d SET opened = true, closed = (dm.service_date < '2026-12-03')
FROM day_map dm WHERE d.id = dm.dst;

-- ---------------------------------------------------------------------------------------------------------------
-- 4. Orders of 30/11, 01/12, 02/12, built the way the close job does (OrderCloseService), then moved along
-- ---------------------------------------------------------------------------------------------------------------
CREATE TEMP TABLE new_order (id bigint, shift_day_id bigint, service_date date, seq int, delivery_at timestamptz)
  ON COMMIT DROP;

WITH src_order AS (
  SELECT dm.dst, dm.service_date, dm.delivery_at, o.seq_no, o.delivery_address_snapshot, o.receiver_name,
         o.receiver_phone, o.delivery_instruction, o.contract_id
  FROM day_map dm JOIN meal_order o ON o.shift_day_id = dm.src
  WHERE dm.service_date < '2026-12-03'
), ins AS (
  INSERT INTO meal_order (order_code, service_date, type, status, seq_no, delivery_address_snapshot, receiver_name,
                          receiver_phone, delivery_instruction, expected_delivery_at, contract_id, shift_day_id, version)
  SELECT 'HĐ-2026-0001-' || to_char(s.service_date, 'YYYYMMDD') || '-' || lpad(s.seq_no::text, 2, '0'),
         s.service_date, 'REGULAR', 'CLOSED', s.seq_no, s.delivery_address_snapshot, s.receiver_name, s.receiver_phone,
         s.delivery_instruction, s.delivery_at, s.contract_id, s.dst, 0
  FROM src_order s
  RETURNING id, shift_day_id, service_date, seq_no, expected_delivery_at
)
INSERT INTO new_order SELECT * FROM ins;

UPDATE meal_registration r SET meal_order_id = o.id
FROM new_order o WHERE r.shift_day_id = o.shift_day_id AND r.status = 'LOCKED';

-- Portion lines (unit price as in last week's order of the same shift) and dish lines.
INSERT INTO order_line (meal_order_id, line_type, package_code, package_name, portion_name, unit_price, ordered_qty)
SELECT o.id, 'PORTION', p.code, p.name, po.name,
       (SELECT l.unit_price FROM order_line l JOIN meal_order so ON so.id = l.meal_order_id
        JOIN day_map dm ON dm.src = so.shift_day_id
        WHERE dm.dst = o.shift_day_id AND l.line_type = 'PORTION' AND l.package_code = p.code
        ORDER BY l.id LIMIT 1),
       count(*)
FROM new_order o
JOIN meal_registration r ON r.meal_order_id = o.id
JOIN portion po ON po.id = r.portion_id
JOIN meal_package p ON p.id = po.meal_package_id
GROUP BY o.id, o.shift_day_id, p.code, p.name, po.name;

INSERT INTO order_line (meal_order_id, line_type, package_code, package_name, portion_name, dish_code, dish_name, ordered_qty)
SELECT o.id, 'DISH', p.code, p.name, po.name, d.code, d.name, count(*)
FROM new_order o
JOIN meal_registration r ON r.meal_order_id = o.id
JOIN meal_registration_dish rd ON rd.meal_registration_id = r.id
JOIN dish d ON d.id = rd.dish_id
JOIN portion po ON po.id = r.portion_id
JOIN meal_package p ON p.id = po.meal_package_id
GROUP BY o.id, p.code, p.name, po.name, d.code, d.name;

DO $$
BEGIN
  IF EXISTS (SELECT 1 FROM order_line l JOIN new_order o ON o.id = l.meal_order_id
             WHERE l.line_type = 'PORTION' AND l.unit_price IS NULL) THEN
    RAISE EXCEPTION 'No unit price found for a portion line.';
  END IF;
END $$;

-- Delivery: dispatched 45 minutes and delivered 8 minutes before the expected time.
UPDATE meal_order o SET dispatched_at = o.expected_delivery_at - interval '45 minutes',
                        delivered_at = o.expected_delivery_at - interval '8 minutes', status = 'DELIVERED'
FROM new_order n WHERE o.id = n.id;
UPDATE order_line l SET delivered_qty = l.ordered_qty
FROM new_order n WHERE l.meal_order_id = n.id AND l.line_type = 'PORTION';

-- 02/12 Tối: still out for delivery (the driver forgot to press "Đã giao").
UPDATE meal_order o SET status = 'DELIVERING', delivered_at = NULL
FROM new_order n WHERE o.id = n.id AND n.service_date = '2026-12-02' AND n.seq = 2;
UPDATE order_line l SET delivered_qty = NULL
FROM new_order n WHERE l.meal_order_id = n.id AND n.service_date = '2026-12-02' AND n.seq = 2 AND l.line_type = 'PORTION';

-- 01/12 Trưa: received 2 portions short of "Phần mặn", with a reason, not charged.
UPDATE order_line l SET accepted_qty = l.delivered_qty - 2,
       shortage_reason = '2 suất Phần mặn bị đổ canh khi vận chuyển, hai bên đã kiểm đếm và thống nhất không tính tiền.'
FROM new_order n
WHERE l.meal_order_id = n.id AND n.service_date = '2026-12-01' AND n.seq = 1 AND l.line_type = 'PORTION'
  AND l.portion_name = 'Phần mặn' AND l.package_code = 'G00001';
UPDATE meal_order o SET receipt_note = '2 suất Phần mặn bị đổ canh khi vận chuyển, hai bên đã kiểm đếm và thống nhất không tính tiền.'
FROM new_order n WHERE o.id = n.id AND n.service_date = '2026-12-01' AND n.seq = 1;

-- Completed by the company: 30/11 both shifts, 01/12 Trưa.
UPDATE order_line l SET accepted_qty = coalesce(l.accepted_qty, l.delivered_qty)
FROM new_order n
WHERE l.meal_order_id = n.id AND l.line_type = 'PORTION'
  AND (n.service_date = '2026-11-30' OR (n.service_date = '2026-12-01' AND n.seq = 1));
UPDATE meal_order o SET status = 'COMPLETED', completed_by_type = 'COMPANY', completed_at = o.delivered_at + interval '25 minutes',
       confirmed_by_id = (SELECT id FROM user_account WHERE email = pg_temp.alias(5, 'anphat'))
FROM new_order n
WHERE o.id = n.id AND (n.service_date = '2026-11-30' OR (n.service_date = '2026-12-01' AND n.seq = 1));

-- 01/12 Tối: the company did not confirm, the supplier marked it completed the next morning (BR-37.5).
UPDATE order_line l SET accepted_qty = l.delivered_qty
FROM new_order n WHERE l.meal_order_id = n.id AND n.service_date = '2026-12-01' AND n.seq = 2 AND l.line_type = 'PORTION';
UPDATE meal_order o SET status = 'COMPLETED', completed_by_type = 'SUPPLIER', completed_at = timestamptz '2026-12-02 08:15+07'
FROM new_order n WHERE o.id = n.id AND n.service_date = '2026-12-01' AND n.seq = 2;

-- Order value: accepted portions for completed orders, ordered portions otherwise.
UPDATE meal_order o SET total_amount = (
  SELECT sum(coalesce(l.accepted_qty, l.ordered_qty) * l.unit_price) FROM order_line l
  WHERE l.meal_order_id = o.id AND l.line_type = 'PORTION')
FROM new_order n WHERE o.id = n.id;

-- ---------------------------------------------------------------------------------------------------------------
-- 5. Week 07/12 (draft): fill the empty cells (Thursday, Friday) with the dish of the same line one week earlier,
--    then empty three lines of Monday 07/12 Trưa for task 4 to fill live before publishing.
-- ---------------------------------------------------------------------------------------------------------------
UPDATE menu_cell c SET dish_id = c0.dish_id
FROM shift_day d
JOIN weekly_menu w ON w.id = d.weekly_menu_id AND w.status = 'DRAFT' AND w.week_start_date = '2026-12-07'
JOIN contract k ON k.id = w.contract_id AND k.contract_no = 'HĐ-2026-0001'
JOIN shift_day d0 ON d0.meal_shift_id = d.meal_shift_id AND d0.service_date = d.service_date - 7,
     menu_cell c0
WHERE c.shift_day_id = d.id AND c.dish_id IS NULL
  AND c0.shift_day_id = d0.id AND c0.serving_menu_id = c.serving_menu_id
  AND c0.dish_structure_item_id = c.dish_structure_item_id AND c0.dish_id IS NOT NULL;

-- Three lines of "Suất thường", Monday 07/12 Trưa, are left for the demo: Món mặn 2, Canh 1, Xào 1.
UPDATE menu_cell c SET dish_id = NULL
FROM shift_day d, weekly_menu w, contract k, dish_structure_item i
WHERE c.shift_day_id = d.id AND w.id = d.weekly_menu_id AND k.id = w.contract_id AND i.id = c.dish_structure_item_id
  AND k.contract_no = 'HĐ-2026-0001' AND d.service_date = '2026-12-07'
  AND d.meal_shift_id = (SELECT min(meal_shift_id) FROM day_map) AND c.package_code = 'G00001'
  AND i.display_name IN ('Món mặn 2', 'Canh 1', 'Xào 1');

-- ---------------------------------------------------------------------------------------------------------------
-- Summary
-- ---------------------------------------------------------------------------------------------------------------
SELECT o.order_code AS "Đơn", o.status AS "Trạng thái",
       (SELECT sum(ordered_qty) FROM order_line l WHERE l.meal_order_id = o.id AND l.line_type = 'PORTION') AS "Suất",
       o.total_amount AS "Giá trị"
FROM meal_order o JOIN contract c ON c.id = o.contract_id
WHERE c.contract_no = 'HĐ-2026-0001' AND o.service_date >= '2026-11-27'
ORDER BY o.service_date, o.seq_no;

SELECT r.service_date AS "Ngày", mt.name AS "Ca", r.status AS "Lượt đặt", count(*) AS "Số lượt"
FROM meal_registration r JOIN meal_type mt ON mt.id = r.meal_type_id
WHERE r.service_date >= '2026-11-30'
GROUP BY 1, 2, 3 ORDER BY 1, 2, 3;

SELECT d.service_date AS "Ngày còn ô trống (tuần 07/12)", mt.name AS "Ca", count(*) AS "Số ô trống"
FROM menu_cell c JOIN shift_day d ON d.id = c.shift_day_id JOIN weekly_menu w ON w.id = d.weekly_menu_id
JOIN meal_shift s ON s.id = d.meal_shift_id JOIN meal_type mt ON mt.id = s.meal_type_id
WHERE w.week_start_date = '2026-12-07' AND c.dish_id IS NULL AND NOT c.hidden
GROUP BY 1, 2 ORDER BY 1, 2;

SELECT email AS "Email đã đổi" FROM user_account WHERE email LIKE '%+%' ORDER BY email;

COMMIT;
