-- Chốt chặn trùng tên loại bữa khi hai yêu cầu đến cùng lúc; service vẫn kiểm trước để có câu thông báo.
create unique index ux_meal_type_name on meal_type (lower(name));
