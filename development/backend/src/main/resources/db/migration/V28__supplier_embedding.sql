-- Hướng dẫn tìm kiếm ngữ nghĩa, bước 3: trạng thái đồng bộ vector của từng nhà cung cấp.
alter table supplier
    add column embedding_hash varchar(64),
    add column embedded_at timestamptz,
    add column embedding_error varchar(500);