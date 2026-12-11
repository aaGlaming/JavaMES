-- 只在空表上执行。要重来时，先清空六张表，再执行本脚本。

INSERT INTO work_center (code, name) VALUES ('M1', '机台1');

INSERT INTO work_order (code, process_hours, due_hour, weight) VALUES
('J1', 4.00, 5.00, 1),
('J2', 3.00, 6.00, 5),
('J3', 2.00, 7.00, 1);
