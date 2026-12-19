INSERT INTO users (id, username, password, email, first_name, last_name)
VALUES (9001, 'owner', 'password', 'owner@test.com', 'Owner', 'Test'),
       (9002, 'other', 'password', 'other@test.com', 'Other', 'Test');

INSERT INTO users_roles (user_id, role_id)
SELECT 9001, id FROM roles WHERE name = 'ROLE_USER';

INSERT INTO projects (id, name, description, start_date, end_date, status, owner_id)
VALUES (9001, 'Test project', 'Test description', '2026-12-01', '2027-01-31',
        'INITIATED', 9001),
       (9002, 'Foreign project', 'Not mine', '2026-12-01', '2027-01-31',
        'INITIATED', 9002);

INSERT INTO labels (id, name, color)
VALUES (9001, 'test-label', '#ff0000');

INSERT INTO tasks (id, name, description, priority, status, due_date, project_id, assignee_id)
VALUES (9001, 'Test task', 'Test task description', 'MEDIUM', 'NOT_STARTED',
        '2027-01-15', 9001, 9001),
       (9002, 'Foreign task', 'Not mine', 'LOW', 'NOT_STARTED', '2027-01-15', 9002, NULL);

INSERT INTO tasks_labels (task_id, label_id)
VALUES (9001, 9001);
