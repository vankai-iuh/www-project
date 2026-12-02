-- Re-point the demo mail aliases (created by pretest-demo.sql) to each member's real Gmail, without reloading data.
--   psql -d mealplatform_official -v mail1=a@gmail.com -v mail2=b@gmail.com -v mail3=c@gmail.com \
--        -v mail4=d@gmail.com -v mail5=e@gmail.com -f set-member-mails.sql
-- A value without "@" (e.g. mail1=vankai48f1) is taken as a Gmail address.
-- The tag after "+" decides the member (docs/huong-dan-demo.md section 2.3). Safe to run again.
\set ON_ERROR_STOP on
BEGIN;
WITH m(tag, mail) AS (VALUES
    ('bep12', :'mail1'), ('bep13', :'mail1'), ('tantien', :'mail1'),
    ('phuongdong', :'mail2'), ('hungthinh', :'mail2'), ('binhminh', :'mail2'),
    ('saoviet', :'mail3'), ('phucloc', :'mail3'),
    ('nv001', :'mail4'),
    ('anphat', :'mail5'))
UPDATE user_account a
SET email = split_part(x.mail, '@', 1) || '+' || m.tag || '@' || coalesce(nullif(split_part(x.mail, '@', 2), ''), 'gmail.com')
FROM m, LATERAL (SELECT lower(trim(m.mail)) AS mail) x
WHERE a.email LIKE '%+' || m.tag || '@%';
SELECT email FROM user_account WHERE email LIKE '%+%@%' ORDER BY email;
COMMIT;
