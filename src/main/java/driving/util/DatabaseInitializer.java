package driving.util;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * 数据库初始化工具类
 * 负责在启动时创建缺失的数据表。
 */
public class DatabaseInitializer {

    private static final boolean VERBOSE_LOG = false;

    private static final String CREATE_COACH_TIME_SLOTS_TABLE =
            "CREATE TABLE IF NOT EXISTS coach_time_slots (" +
                    "id INT PRIMARY KEY AUTO_INCREMENT," +
                    "coach_id VARCHAR(50) NOT NULL," +
                    "time_slot_id VARCHAR(50) NOT NULL," +
                    "status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE'," +
                    "create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                    "update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP," +
                    "UNIQUE KEY uk_coach_time_slot (coach_id, time_slot_id)" +
                    ")";

    private static final String ADD_UPDATE_TIME_TO_COACH_TIME_SLOTS =
            "ALTER TABLE coach_time_slots ADD COLUMN update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP";

    private static final String ADD_BOOKING_ID_TO_HOUR_RECORDS =
            "ALTER TABLE hour_records ADD COLUMN booking_id VARCHAR(50) NULL";

    private static final String ADD_SLOT_DATE_TO_TIME_SLOTS =
            "ALTER TABLE time_slots ADD COLUMN slot_date DATE NULL";

    private static final String ADD_APPLY_CAR_TYPE_TO_BOOKINGS =
            "ALTER TABLE bookings ADD COLUMN apply_car_type VARCHAR(20) NULL";

    private static final String ADD_APPLY_SUBJECT_TO_BOOKINGS =
            "ALTER TABLE bookings ADD COLUMN apply_subject VARCHAR(50) NULL";

    private static final String UPDATE_BOOKINGS_APPLY_CAR_TYPE =
            "UPDATE bookings b JOIN students s ON b.student_id = s.student_id " +
            "SET b.apply_car_type = s.target_car_type " +
            "WHERE b.apply_car_type IS NULL OR b.apply_car_type = ''";

    private static final String UPDATE_BOOKINGS_APPLY_SUBJECT =
            "UPDATE bookings b JOIN students s ON b.student_id = s.student_id " +
            "SET b.apply_subject = s.current_subject " +
            "WHERE b.apply_subject IS NULL OR b.apply_subject = ''";

    public static void initialize() {
        createTables();
        addMissingColumns();
        fillBookingApplyInfo();
    }

    private static void createTables() {
        Connection conn = null;
        Statement stmt = null;
        try {
            conn = DBUtil.getConnection();
            stmt = conn.createStatement();

            System.out.println("[DatabaseInitializer] 开始创建缺失的数据表...");

            stmt.executeUpdate(CREATE_COACH_TIME_SLOTS_TABLE);
            if (VERBOSE_LOG) {
                System.out.println("[DatabaseInitializer] 表 coach_time_slots 创建成功或已存在");
            }

            System.out.println("[DatabaseInitializer] 数据表初始化完成");
        } catch (Exception e) {
            System.err.println("[DatabaseInitializer] 创建数据表失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(stmt, conn);
        }
    }

    private static void addMissingColumns() {
        Connection conn = null;
        Statement stmt = null;
        try {
            conn = DBUtil.getConnection();
            stmt = conn.createStatement();

            System.out.println("[DatabaseInitializer] 开始检查并补充缺失字段...");

            try {
                stmt.executeUpdate(ADD_UPDATE_TIME_TO_COACH_TIME_SLOTS);
                System.out.println("[DatabaseInitializer] coach_time_slots.update_time 字段添加成功");
            } catch (SQLException e) {
                if (e.getMessage().contains("Duplicate column name")) {
                    if (VERBOSE_LOG) {
                        System.out.println("[DatabaseInitializer] coach_time_slots.update_time 字段已存在，跳过");
                    }
                } else {
                    throw e;
                }
            }

            try {
                stmt.executeUpdate(ADD_BOOKING_ID_TO_HOUR_RECORDS);
                System.out.println("[DatabaseInitializer] hour_records.booking_id 字段添加成功");
            } catch (SQLException e) {
                if (e.getMessage().contains("Duplicate column name")) {
                    if (VERBOSE_LOG) {
                        System.out.println("[DatabaseInitializer] hour_records.booking_id 字段已存在，跳过");
                    }
                } else {
                    throw e;
                }
            }

            try {
                stmt.executeUpdate(ADD_SLOT_DATE_TO_TIME_SLOTS);
                System.out.println("[DatabaseInitializer] time_slots.slot_date 字段添加成功");
            } catch (SQLException e) {
                if (e.getMessage().contains("Duplicate column name")) {
                    if (VERBOSE_LOG) {
                        System.out.println("[DatabaseInitializer] time_slots.slot_date 字段已存在，跳过");
                    }
                } else {
                    throw e;
                }
            }

            try {
                stmt.executeUpdate(ADD_APPLY_CAR_TYPE_TO_BOOKINGS);
                System.out.println("[DatabaseInitializer] bookings.apply_car_type 字段添加成功");
            } catch (SQLException e) {
                if (e.getMessage().contains("Duplicate column name")) {
                    if (VERBOSE_LOG) {
                        System.out.println("[DatabaseInitializer] bookings.apply_car_type 字段已存在，跳过");
                    }
                } else {
                    throw e;
                }
            }

            try {
                stmt.executeUpdate(ADD_APPLY_SUBJECT_TO_BOOKINGS);
                System.out.println("[DatabaseInitializer] bookings.apply_subject 字段添加成功");
            } catch (SQLException e) {
                if (e.getMessage().contains("Duplicate column name")) {
                    if (VERBOSE_LOG) {
                        System.out.println("[DatabaseInitializer] bookings.apply_subject 字段已存在，跳过");
                    }
                } else {
                    throw e;
                }
            }

            System.out.println("[DatabaseInitializer] 字段检查完成");
        } catch (Exception e) {
            System.err.println("[DatabaseInitializer] 字段检查失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(stmt, conn);
        }
    }

    /**
     * 补全旧预约数据的申请车型和申请科目
     */
    private static void fillBookingApplyInfo() {
        Connection conn = null;
        Statement stmt = null;
        try {
            conn = DBUtil.getConnection();
            stmt = conn.createStatement();

            System.out.println("[DatabaseInitializer] 开始补全旧预约数据的申请车型和科目...");

            int carTypeCount = stmt.executeUpdate(UPDATE_BOOKINGS_APPLY_CAR_TYPE);
            if (VERBOSE_LOG) {
                System.out.println("[DatabaseInitializer] 补全 apply_car_type 字段，更新 " + carTypeCount + " 条记录");
            }

            int subjectCount = stmt.executeUpdate(UPDATE_BOOKINGS_APPLY_SUBJECT);
            if (VERBOSE_LOG) {
                System.out.println("[DatabaseInitializer] 补全 apply_subject 字段，更新 " + subjectCount + " 条记录");
            }

            System.out.println("[DatabaseInitializer] 旧预约数据补全完成");
        } catch (Exception e) {
            System.err.println("[DatabaseInitializer] 补全旧预约数据失败: " + e.getMessage());
            e.printStackTrace();
        } finally {
            closeResources(stmt, conn);
        }
    }

    private static void closeResources(Statement stmt, Connection conn) {
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}