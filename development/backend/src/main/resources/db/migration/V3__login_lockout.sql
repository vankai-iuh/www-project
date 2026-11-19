-- UC-03: khóa đăng nhập 15 phút sau 5 lần sai liên tiếp (BR-03.5, G-03).
alter table user_account add column failed_login_count integer not null default 0;
alter table user_account add column locked_until timestamptz;

-- Một email chỉ có một tài khoản trên toàn nền tảng, không phân biệt hoa thường (BR-03.1, Q-45).
create unique index ux_user_account_email on user_account (lower(email));

-- Tìm refresh token theo bản băm khi làm mới, đăng xuất (0.4).
create unique index ux_refresh_token_hash on refresh_token (token_hash);
