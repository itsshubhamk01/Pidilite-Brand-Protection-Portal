INSERT INTO app_user (employee_id, full_name, email, password_hash, role)
SELECT 'EMP-0002', 'Copycat Admin', 'copycat.admin@example.com',
       '$2a$10$kOsHqP0qXUXQDII.4qx4Xud2EwzSWAdQU0p9HYPRNcBC7d7Q/Xnw2', 'COPYCAT_ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM app_user WHERE email = 'copycat.admin@example.com');

INSERT INTO app_user (employee_id, full_name, email, password_hash, role)
SELECT 'EMP-0003', 'Counterfeit Admin', 'counterfeit.admin@example.com',
       '$2a$10$kOsHqP0qXUXQDII.4qx4Xud2EwzSWAdQU0p9HYPRNcBC7d7Q/Xnw2', 'COUNTERFEIT_ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM app_user WHERE email = 'counterfeit.admin@example.com');

INSERT INTO app_user (employee_id, full_name, email, password_hash, role)
SELECT 'EMP-0004', 'R&D Specialist', 'rnd@example.com',
       '$2a$10$kOsHqP0qXUXQDII.4qx4Xud2EwzSWAdQU0p9HYPRNcBC7d7Q/Xnw2', 'RND'
WHERE NOT EXISTS (SELECT 1 FROM app_user WHERE email = 'rnd@example.com');

INSERT INTO app_user (employee_id, full_name, email, password_hash, role)
SELECT 'EMP-0005', 'Employee Viewer', 'viewer@example.com',
       '$2a$10$kOsHqP0qXUXQDII.4qx4Xud2EwzSWAdQU0p9HYPRNcBC7d7Q/Xnw2', 'VIEWER'
WHERE NOT EXISTS (SELECT 1 FROM app_user WHERE email = 'viewer@example.com');
