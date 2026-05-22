-- password: admin123 (BCrypt) -> lo cambiaremos luego
insert into app_user (username, password_hash, role, enabled)
values (
  'admin',
  '$2a$10$5G3nK3Qm9Vb8E8l2qTtJjO3d5m2vYq7QjS1m8dVh9fE7m1QwZr0uK',
  'ADMIN',
  true
);
