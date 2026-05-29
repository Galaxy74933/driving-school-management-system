-- =========================================================
-- 驾校学员练车预约管理系统（MySQL 初始化脚本）
-- 数据库名：driving_school
-- 字符集：utf8mb4
-- =========================================================

DROP DATABASE IF EXISTS driving_school;
CREATE DATABASE driving_school
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE driving_school;

-- =========================================================
-- 1) users
-- =========================================================
CREATE TABLE users (
                       user_id   VARCHAR(50)  NOT NULL,
                       account   VARCHAR(50)  NOT NULL,
                       password  VARCHAR(100) NOT NULL,
                       name      VARCHAR(50)  NOT NULL,
                       role      VARCHAR(20)  NOT NULL,
                       phone     VARCHAR(50)  NULL,
                       status    VARCHAR(20)  NOT NULL,
                       PRIMARY KEY (user_id),
                       UNIQUE KEY uk_users_account (account)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================================================
-- 2) students
-- =========================================================
CREATE TABLE students (
                          student_id             VARCHAR(50)  NOT NULL,
                          user_id                VARCHAR(50)  NULL,
                          name                   VARCHAR(50)  NOT NULL,
                          current_car_type       VARCHAR(20)  NULL,
                          target_car_type        VARCHAR(20)  NULL,
                          current_subject        VARCHAR(50)  NULL,
                          total_effective_hours  DOUBLE       NULL,
                          study_status           VARCHAR(20)  NULL,
                          total_practice_count   INT          NULL,
                          last_practice_time     VARCHAR(50)  NULL,
                          PRIMARY KEY (student_id),
                          KEY idx_students_user_id (user_id),
                          CONSTRAINT fk_students_user
                              FOREIGN KEY (user_id) REFERENCES users(user_id)
                                  ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================================================
-- 3) coaches
-- =========================================================
CREATE TABLE coaches (
                         coach_id            VARCHAR(50)  NOT NULL,
                         user_id             VARCHAR(50)  NULL,
                         name                VARCHAR(50)  NOT NULL,
                         teach_car_type      VARCHAR(20)  NULL,
                         available_subjects  VARCHAR(255) NULL,
                         unavailable_time    VARCHAR(255) NULL,
                         PRIMARY KEY (coach_id),
                         KEY idx_coaches_user_id (user_id),
                         CONSTRAINT fk_coaches_user
                             FOREIGN KEY (user_id) REFERENCES users(user_id)
                                 ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================================================
-- 4) bookings
-- =========================================================
CREATE TABLE bookings (
                          booking_id            VARCHAR(50) NOT NULL,
                          student_id            VARCHAR(50) NOT NULL,
                          coach_id              VARCHAR(50) NOT NULL,
                          booking_date          VARCHAR(50) NOT NULL,
                          time_slot_id          VARCHAR(50) NOT NULL,
                          arrangement_type      VARCHAR(20) NOT NULL,
                          status                VARCHAR(20) NOT NULL,
                          apply_car_type        VARCHAR(20) NULL,
                          apply_subject         VARCHAR(50) NULL,
                          is_night_practice     TINYINT(1)  NOT NULL DEFAULT 0,
                          is_holiday_practice   TINYINT(1)  NOT NULL DEFAULT 0,
                          is_simulation_exam    TINYINT(1)  NOT NULL DEFAULT 0,
                          create_time           TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          update_time           TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                          PRIMARY KEY (booking_id),
                          KEY idx_bookings_student_id (student_id),
                          KEY idx_bookings_coach_id (coach_id),
                          CONSTRAINT fk_bookings_student
                              FOREIGN KEY (student_id) REFERENCES students(student_id)
                                  ON DELETE RESTRICT ON UPDATE CASCADE,
                          CONSTRAINT fk_bookings_coach
                              FOREIGN KEY (coach_id) REFERENCES coaches(coach_id)
                                  ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================================================
-- 5) hour_records
-- =========================================================
CREATE TABLE hour_records (
                              record_id        VARCHAR(50) NOT NULL,
                              student_id       VARCHAR(50) NOT NULL,
                              booking_id       VARCHAR(50) NULL,
                              practice_date    VARCHAR(50) NULL,
                              original_hours   DOUBLE      NOT NULL,
                              effective_hours  DOUBLE      NOT NULL,
                              subject          VARCHAR(50) NULL,
                              coach_id         VARCHAR(50) NOT NULL,
                              record_time      VARCHAR(50) NULL,
                              PRIMARY KEY (record_id),
                              KEY idx_hour_records_student_id (student_id),
                              KEY idx_hour_records_coach_id (coach_id),
                              KEY idx_hour_records_booking_id (booking_id),
                              CONSTRAINT fk_hour_records_student
                                  FOREIGN KEY (student_id) REFERENCES students(student_id)
                                      ON DELETE RESTRICT ON UPDATE CASCADE,
                              CONSTRAINT fk_hour_records_coach
                                  FOREIGN KEY (coach_id) REFERENCES coaches(coach_id)
                                      ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================================================
-- 8) time_slots
-- =========================================================
CREATE TABLE time_slots (
                            time_slot_id VARCHAR(50) NOT NULL,
                            start_time   VARCHAR(20) NOT NULL,
                            end_time     VARCHAR(20) NOT NULL,
                            weekday      VARCHAR(20) NOT NULL,
                            status       VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                            PRIMARY KEY (time_slot_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================================================
-- 教练可选时段关联表
-- =========================================================
CREATE TABLE IF NOT EXISTS coach_time_slots (
    id          INT PRIMARY KEY AUTO_INCREMENT,
    coach_id    VARCHAR(50) NOT NULL,
    time_slot_id VARCHAR(50) NOT NULL,
    status      VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (coach_id) REFERENCES coaches(coach_id),
    FOREIGN KEY (time_slot_id) REFERENCES time_slots(time_slot_id),
    UNIQUE KEY uk_coach_time_slot (coach_id, time_slot_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =========================================================
-- 初始化管理员测试账号：admin / 123456
-- =========================================================
INSERT INTO users (user_id, account, password, name, role, phone, status)
VALUES ('U_ADMIN', 'admin', '123456', '管理员', 'ADMIN', NULL, 'REGISTERED');
