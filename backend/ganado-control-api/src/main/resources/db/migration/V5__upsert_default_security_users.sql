-- admin123
UPDATE app_user
SET password_hash = '$2y$10$uu/6ie9iKBzqZLrElytti.Yvbhzi4hm0t/YQxA/R01.YTQvUMINuG',
    role = 'ADMIN',
    enabled = true
WHERE username = 'admin';

INSERT INTO app_user (username, password_hash, role, enabled)
SELECT
    'operador',
    '$2y$10$IaVduSOinggOPKpP1y10COsBnrW5703ciIT/yZltD/2LBHIKCHPx.',
    'OPERADOR',
    true
WHERE NOT EXISTS (
    SELECT 1 FROM app_user WHERE username = 'operador'
);