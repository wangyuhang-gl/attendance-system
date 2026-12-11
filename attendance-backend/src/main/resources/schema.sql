-- SQLite 建表脚本（仅首次启动执行；已有表不重复创建）
-- 字段命名用下划线，MyBatis-Plus 自动转驼峰

CREATE TABLE IF NOT EXISTS sys_user (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    username      TEXT    NOT NULL UNIQUE,
    password      TEXT    NOT NULL,          -- BCrypt 加密
    real_name     TEXT    NOT NULL,
    role          TEXT    NOT NULL DEFAULT 'EMPLOYEE',  -- ADMIN / MANAGER / EMPLOYEE
    phone         TEXT,
    email         TEXT,
    department    TEXT,
    status        INTEGER NOT NULL DEFAULT 1,   -- 1 启用 0 禁用
    created_at    TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted       INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS sys_employee (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    user_id       INTEGER NOT NULL,
    emp_no        TEXT    NOT NULL UNIQUE,        -- 工号
    real_name     TEXT    NOT NULL,
    gender        TEXT    DEFAULT 'M',
    position      TEXT,
    department    TEXT,
    join_date     TEXT,                           -- 入职日期 YYYY-MM-DD
    status        INTEGER NOT NULL DEFAULT 1,
    created_at    TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted       INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
);

CREATE TABLE IF NOT EXISTS biz_attendance (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    employee_id   INTEGER NOT NULL,
    check_date    TEXT    NOT NULL,          -- YYYY-MM-DD
    check_in      TEXT,                      -- HH:mm:ss 上班打卡
    check_out     TEXT,                      -- HH:mm:ss 下班打卡
    work_status   TEXT    DEFAULT 'NORMAL',  -- NORMAL / LATE / EARLY_LEAVE / ABSENT / LEAVE
    remark        TEXT,
    created_at    TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(employee_id, check_date)
);

CREATE TABLE IF NOT EXISTS biz_schedule (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    employee_id   INTEGER NOT NULL,
    schedule_date TEXT    NOT NULL,          -- YYYY-MM-DD
    shift_type    TEXT    NOT NULL DEFAULT 'DAY',  -- DAY 白班 / NIGHT 夜班 / REST 休息
    start_time    TEXT,                      -- HH:mm
    end_time      TEXT,                      -- HH:mm
    remark        TEXT,
    UNIQUE(employee_id, schedule_date)
);

CREATE TABLE IF NOT EXISTS biz_leave (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    employee_id   INTEGER NOT NULL,
    leave_type    TEXT    NOT NULL,          -- PERSONAL 事假 / SICK 病假 / ANNUAL 年假
    start_date    TEXT    NOT NULL,
    end_date      TEXT    NOT NULL,
    reason        TEXT,
    status        TEXT    NOT NULL DEFAULT 'PENDING', -- PENDING / APPROVED / REJECTED
    approver_id   INTEGER,
    created_at    TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 初始化种子数据（已存在则忽略）
-- 密码都是 "password" 的 BCrypt hash
INSERT OR IGNORE INTO sys_user (username, password, real_name, role, phone, department)
VALUES ('admin',    '$2a$10$cPLXI.vpjKbKMQpB6SNb6.g3Clbka0u2lye.lfjbg4zrAihMz5VVO', '系统管理员', 'ADMIN',   '13800000000', '信息中心');

INSERT OR IGNORE INTO sys_user (username, password, real_name, role, phone, department)
VALUES ('manager',  '$2a$10$cPLXI.vpjKbKMQpB6SNb6.g3Clbka0u2lye.lfjbg4zrAihMz5VVO', '张经理',     'MANAGER', '13900000001', '生产部');

INSERT OR IGNORE INTO sys_user (username, password, real_name, role, phone, department)
VALUES ('employee1','$2a$10$cPLXI.vpjKbKMQpB6SNb6.g3Clbka0u2lye.lfjbg4zrAihMz5VVO', '李小明',     'EMPLOYEE','13900000002', '生产部');

-- 示例员工档案（user_id 对应上面 3 个用户的 id 1/2/3）
INSERT OR IGNORE INTO sys_employee (user_id, emp_no, real_name, gender, position, department, join_date) VALUES
(1, 'E001', '系统管理员', 'M', '管理员',   '信息中心', '2024-01-01'),
(2, 'E002', '张经理',     'M', '部门经理', '生产部',   '2023-06-15'),
(3, 'E003', '李小明',     'M', '操作工',   '生产部',   '2024-03-01');
