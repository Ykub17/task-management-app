DELETE FROM attachments WHERE task_id >= 9000;
DELETE FROM comments WHERE task_id >= 9000;
DELETE FROM tasks_labels WHERE task_id >= 9000;
DELETE FROM tasks WHERE id >= 9000;
DELETE FROM projects WHERE id >= 9000;
DELETE FROM labels WHERE id >= 9000;
DELETE FROM users_roles WHERE user_id >= 9000;
DELETE FROM users WHERE id >= 9000;
