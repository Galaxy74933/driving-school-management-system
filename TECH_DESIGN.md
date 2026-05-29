# 驾校学员练车预约管理系统 - 技术设计文档
**文档编号**：TD-001
**版本**：3.0
**关联PRD**：PRD-002

---

## 1. 技术栈

- **后端**：Java 8+
- **前端**：Java Swing
- **数据存储**：MySQL 8.0+
- **数据库访问**：JDBC + PreparedStatement
- **设计模式**：分层架构、DAO模式、策略模式

---

## 2. 核心功能

1. **登录/注册**：用户账号登录、注册，注册时校验编号存在且姓名匹配。
2. **练车预约**：学员选择符合目标车型和当前科目的教练及可用时段提交预约，管理员或教练可审核预约。
3. **时段管理**：管理员配置平台练车时段，管理员或教练可设置教练个人可用时段。
4. **预约信息管理**：管理员可查看、添加、修改、删除预约信息，并可调整预约状态。
5. **学时管理**：预约完成后自动生成学时记录，系统根据练车类型自动计算有效学时。
6. **策略模式**：学时自动折算，普通 1.0×、夜间 1.1×、节假日 1.1×、模拟考场 1.2×。
7. **数据持久化**：使用 MySQL 存储用户、学员、教练、预约、时段和学时数据。

## 3. 核心主线流程

```text
管理员配置平台练车时段
    ↓
管理员或教练设置教练可用时段
    ↓
学员选择符合目标车型和当前科目的教练及可用时段提交预约
    ↓
教练或管理员审核预约
    ↓
预约完成后自动生成学时记录
    ↓
系统根据策略模式计算有效学时并更新累计学时
```

---

## 4. 项目结构

```
src/main/java/driving/
├── Main.java                      # 程序入口
├── dao/                          # 数据访问层（Data Access Object）
│   ├── UserDao.java
│   ├── StudentDao.java
│   ├── CoachDao.java
│   ├── BookingDao.java
│   ├── HourRecordDao.java
│   ├── TimeSlotDao.java
│   └── CoachTimeSlotDao.java
├── model/                         # 数据模型（POJO）
│   ├── User.java
│   ├── Student.java
│   ├── Coach.java
│   ├── Booking.java
│   ├── HourRecord.java
│   ├── TimeSlot.java
│   └── CoachTimeSlot.java
├── enums/                        # 枚举类型
│   ├── Role.java
│   ├── BookingStatus.java
│   ├── ArrangementType.java
│   └── StudyStatus.java
├── service/                      # 业务逻辑层
│   ├── AuthService.java
│   ├── StudentService.java
│   ├── CoachService.java
│   ├── BookingService.java
│   ├── HourRecordService.java
│   └── AdminService.java
├── view/                         # 视图层（Swing界面）
│   └── swing/
│       ├── LoginFrame.java
│       ├── StudentFrame.java
│       ├── CoachFrame.java
│       └── AdminFrame.java
├── strategy/                     # 策略模式实现
│   ├── HourCalculationStrategy.java    # 策略接口
│   ├── NormalPracticeStrategy.java     # 普通练车 1.0x
│   ├── NightPracticeStrategy.java      # 夜间练车 1.1x
│   ├── HolidayPracticeStrategy.java    # 节假日练车 1.1x
│   └── SimulationExamStrategy.java     # 模拟考场 1.2x
├── factory/                      # 简单工厂模式
│   └── HourStrategyFactory.java        # 学时策略工厂
├── util/                        # 工具类
│   ├── DBUtil.java                    # 数据库连接管理
│   ├── DatabaseInitializer.java        # 程序启动时创建缺失表
│   ├── DataInitializer.java           # 初始化演示数据
│   ├── PasswordUtil.java              # 密码加密工具
│   ├── ValidationUtil.java            # 输入校验工具
│   └── UIStyleUtil.java               # 统一界面样式工具
└── exception/                   # 自定义异常
    ├── BusinessException.java
    └── DataAccessException.java

src/main/resources/
├── db.sql                       # 数据库建表脚本
├── config.properties            # 配置文件（本地运行）
└── config.example.properties    # 配置文件示例（提交版本）
```

---

## 5. 分层架构说明

### 5.1 各层职责

| 层次 | 组件 | 职责 |
|------|------|------|
| **视图层** | Swing组件 | 用户交互、数据展示、接收用户输入 |
| **业务层** | Service类 | 业务逻辑处理、事务管理、调用DAO |
| **数据层** | DAO类 | 数据库CRUD操作、SQL执行 |
| **模型层** | Model类 | 数据对象、getter/setter |
| **策略层** | Strategy类 | 学时计算规则 |
| **工厂层** | Factory类 | 创建策略实例 |
| **工具层** | Util类 | 数据库连接、校验、加密、样式等 |

### 5.2 调用流程

```
用户操作（Swing界面）
    ↓ 调用
Service层（业务逻辑）
    ↓ 调用
DAO层（数据库操作）
    ↓ 执行
MySQL数据库
```

**重要约束**：
- **Swing层不直接访问DAO**：所有数据库操作必须通过Service层
- **Service层处理业务逻辑**：包括数据校验、事务控制、异常处理
- **DAO层专注数据访问**：只负责SQL执行和结果映射

---

## 6. 数据库表结构

### 6.1 users（用户表）

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| user_id | VARCHAR(50) | PK | 用户ID |
| account | VARCHAR(50) | UNIQUE | 登录账号（学员/教练编号） |
| password | VARCHAR(255) | NOT NULL | 登录密码（加密存储） |
| name | VARCHAR(50) | NOT NULL | 姓名 |
| role | VARCHAR(20) | NOT NULL | 角色：STUDENT/COACH/ADMIN |
| phone | VARCHAR(20) | | 联系电话 |
| status | VARCHAR(20) | NOT NULL | 账号状态：REGISTERED/UNREGISTERED/DISABLED |

### 6.2 students（学员表）

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| student_id | VARCHAR(50) | PK | 学员编号 |
| user_id | VARCHAR(50) | FK | 关联users.user_id |
| current_car_type | VARCHAR(10) | | 当前准驾车型：C1/C2/null |
| target_car_type | VARCHAR(10) | | 目标车型：C1/C2 |
| current_subject | VARCHAR(20) | | 当前科目 |
| total_effective_hours | DOUBLE | DEFAULT 0 | 累计有效学时 |
| study_status | VARCHAR(20) | | 学车状态 |
| total_practice_count | INT | DEFAULT 0 | 累计练车次数 |

### 6.3 coaches（教练表）

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| coach_id | VARCHAR(50) | PK | 教练编号 |
| user_id | VARCHAR(50) | FK | 关联users.user_id |
| teach_car_type | VARCHAR(20) | | 执教车型：C1/C2/ALL（逗号拼接，支持多选） |
| available_subjects | VARCHAR(100) | | 可教科目（逗号拼接，支持多选） |
| account_status | VARCHAR(20) | | 账号状态 |

### 6.4 time_slots（平台时段表）

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| time_slot_id | VARCHAR(50) | PK | 时段编号 |
| start_time | VARCHAR(20) | NOT NULL | 开始时间，如 08:00 |
| end_time | VARCHAR(20) | NOT NULL | 结束时间，如 10:00 |
| weekday | VARCHAR(20) | NOT NULL | 适用星期：周一/周二/.../周日 |
| status | VARCHAR(20) | NOT NULL | 启用状态：ACTIVE/DISABLED |

**说明**：
- 由管理员统一配置
- 只有 status='ACTIVE' 的时段才能被教练选择
- 是整个平台的"时段资源池"

### 6.5 coach_time_slots（教练个人时段关联表）

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| id | INT | PK, AUTO_INCREMENT | 主键 |
| coach_id | VARCHAR(50) | FK, NOT NULL | 教练编号 |
| time_slot_id | VARCHAR(50) | FK, NOT NULL | 关联time_slots.time_slot_id |
| status | VARCHAR(20) | NOT NULL | 可用状态：AVAILABLE/UNAVAILABLE |
| create_time | TIMESTAMP | DEFAULT CURRENT_TIMESTAMP | 创建时间 |
| update_time | TIMESTAMP | ON UPDATE CURRENT_TIMESTAMP | 更新时间 |

**说明**：
- 表示教练与平台时段之间的**多对多关系**
- 一条记录表示某教练选择了某平台时段作为自己的可用时段
- 学员预约时必须满足：
  1. 平台时段存在且状态为 ACTIVE
  2. 教练已将该时段设置为 AVAILABLE
  3. 不存在学员/教练预约冲突

### 6.6 bookings（练车预约表）

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| booking_id | VARCHAR(50) | PK | 预约编号 |
| student_id | VARCHAR(50) | FK, NOT NULL | 学员编号 |
| coach_id | VARCHAR(50) | FK, NOT NULL | 教练编号 |
| booking_date | VARCHAR(50) | NOT NULL | 预约日期 |
| time_slot_id | VARCHAR(50) | FK, NOT NULL | 时段编号 |
| arrangement_type | VARCHAR(20) | NOT NULL | 安排类型：APPLICATION/ADMIN |
| status | VARCHAR(20) | NOT NULL | 预约状态 |
| apply_car_type | VARCHAR(10) | | 申请车型（快照，预约创建时学员目标车型） |
| apply_subject | VARCHAR(20) | | 申请科目（快照，预约创建时学员当前科目） |
| is_night_practice | TINYINT(1) | DEFAULT 0 | 是否夜间练车 |
| is_holiday_practice | TINYINT(1) | DEFAULT 0 | 是否节假日练车 |
| is_simulation_exam | TINYINT(1) | DEFAULT 0 | 是否模拟考场训练 |

**预约状态流转**：
- `PENDING`：待审核（仅APPLICATION类型）
- `APPROVED`：已通过
- `COMPLETED`：已完成（练车完成，学时已录入）
- `CANCELLED`：已取消

**快照字段说明**：
- `apply_car_type` 和 `apply_subject` 是预约创建时的历史快照
- 不随学员后续的 target_car_type 或 current_subject 变化而变化
- 学时计算和科目记录优先使用这些快照字段

### 6.7 hour_records（学时记录表）

| 字段名 | 类型 | 约束 | 说明 |
|--------|------|------|------|
| record_id | VARCHAR(50) | PK | 记录编号 |
| student_id | VARCHAR(50) | FK, NOT NULL | 学员编号 |
| booking_id | VARCHAR(50) | FK, NOT NULL | 关联预约编号 |
| practice_date | VARCHAR(50) | NOT NULL | 练车日期 |
| original_hours | DOUBLE | NOT NULL | 原始练车时长 |
| effective_hours | DOUBLE | NOT NULL | 有效学时（策略计算后） |
| subject | VARCHAR(20) | NOT NULL | 练车科目 |
| coach_id | VARCHAR(50) | FK, NOT NULL | 登记教练 |
| record_time | VARCHAR(50) | | 登记时间 |

**说明**：hour_records 通过 booking_id 与 bookings 关联，保证预约状态和学时记录的数据一致性。

### 状态和学时联动规则

1. **非 COMPLETED → COMPLETED**
   - 预约状态变为 COMPLETED 时，自动创建 hour_records 学时记录
   - 原始学时根据预约时段自动计算
   - 通过策略模式计算有效学时
   - 增加学员累计有效学时和练车次数

2. **COMPLETED → 其他状态**
   - 删除对应 hour_records 学时记录
   - 扣回学员累计有效学时
   - 学员练车次数减 1

3. **PENDING / APPROVED / CANCELLED 之间切换**
   - 只修改预约状态
   - 不处理学时

---

## 7. 核心业务流程

### 7.1 练车预约流程

```
学员提交预约
    ↓
Service层校验：
  - 学员账号状态正常
  - 教练存在且可教授该车型和科目
  - 平台时段存在且启用
  - 教练已开放该时段
  - 无预约冲突
    ↓
创建预约（保存 apply_car_type、apply_subject 快照）
    ↓
教练或管理员审核
    ↓
通过/拒绝
    ↓
预约完成后自动生成学时记录
    ↓
系统通过策略模式计算有效学时
    ↓
更新学员累计学时
```

### 7.2 时段管理流程

```
管理员配置平台时段（time_slots）
    ↓
教练从平台时段中选择可用时段（coach_time_slots）
    ↓
学员预约时查询可用时段
  SQL: time_slots.status='ACTIVE'
       AND coach_time_slots.status='AVAILABLE'
       AND coach_time_slots.coach_id=?
    ↓
学员只能选择符合条件的时段
```

---

## 8. 预约冲突检测逻辑

### 8.1 学员端冲突检测

学员提交预约时，BookingService 需检测：

```java
// 1. 同一学员同一时段不重复预约
if (bookingDao.existsSameStudentSlot(studentId, timeSlotId, bookingDate)) {
    throw new BusinessException("该时段已有预约");
}

// 2. 教练在该时段没有冲突预约
if (bookingDao.existsCoachSlotConflict(coachId, timeSlotId, bookingDate)) {
    throw new BusinessException("教练该时段已有预约");
}
```

### 8.2 修改预约冲突检测

修改已有预约时，冲突检测要排除当前 bookingId：

```java
// 排除当前预约，避免把自己当成冲突
if (bookingDao.existsConflictExcludingSelf(bookingId, studentId, coachId, timeSlotId, bookingDate)) {
    throw new BusinessException("存在预约冲突");
}
```

---

## 9. 预约状态流转逻辑

```
                    ┌─────────────┐
                    │   PENDING   │ ← 学员提交预约
                    └──────┬──────┘
                           │
              ┌────────────┴────────────┐
              ▼                         ▼
        ┌───────────┐           ┌─────────────┐
        │ APPROVED  │           │ CANCELLED   │
        └─────┬─────┘           └─────────────┘
              │
              ▼
        ┌───────────┐
        │ COMPLETED │ ← 自动生成学时记录
        └─────┬─────┘
              │
              ▼
        ┌───────────┐
        │ CANCELLED │ ← 删除学时记录
        └───────────┘
```

---

## 10. 策略模式实现

### 10.1 策略接口

```java
public interface HourCalculationStrategy {
    double calculate(double originalHours);
    String getType();
}
```

### 10.2 策略实现

| 策略类 | 练车类型 | 系数 | 说明 |
|--------|----------|------|------|
| NormalPracticeStrategy | 普通练车 | 1.0 | 原始时长100%计入 |
| NightPracticeStrategy | 夜间练车 | 1.1 | 原始时长110%计入 |
| HolidayPracticeStrategy | 节假日练车 | 1.1 | 原始时长110%计入 |
| SimulationExamStrategy | 模拟考场 | 1.2 | 原始时长120%计入 |

### 10.3 简单工厂

```java
public class HourStrategyFactory {
    public static HourCalculationStrategy getStrategy(boolean isNight, boolean isHoliday, boolean isSimulation) {
        if (isSimulation) {
            return new SimulationExamStrategy();
        } else if (isHoliday) {
            return new HolidayPracticeStrategy();
        } else if (isNight) {
            return new NightPracticeStrategy();
        } else {
            return new NormalPracticeStrategy();
        }
    }
}
```

### 10.4 使用示例

```java
HourCalculationStrategy strategy = HourStrategyFactory.getStrategy(
    booking.isNightPractice(),
    booking.isHolidayPractice(),
    booking.isSimulationExam()
);
double effectiveHours = strategy.calculate(originalHours);
// 保留1位小数
effectiveHours = Math.round(effectiveHours * 10) / 10.0;
```

---

## 11. 数据库初始化机制

### 11.1 DatabaseInitializer（数据库结构初始化）

**职责**：程序启动时自动创建缺失的数据表

**特点**：
- 只使用 `CREATE TABLE IF NOT EXISTS`（安全，不会重复创建）
- 只使用安全的 `ALTER TABLE ... ADD COLUMN IF NOT EXISTS`
- **不会**执行 `DROP TABLE`、`DELETE`、`TRUNCATE`
- 不初始化任何业务数据

**调用时机**：`Main.main()` 方法最开始调用

```java
public class DatabaseInitializer {
    public static void initialize() {
        createTables();        // 创建缺失的表
        addMissingColumns();   // 添加缺失的字段
    }
}
```

### 11.2 DataInitializer（业务数据初始化）

**职责**：程序启动时初始化演示数据

**特点**：
- 创建管理员账号
- 创建演示学员账号
- 创建演示教练账号
- 创建演示平台时段
- 使用 `INSERT ... ON DUPLICATE KEY UPDATE` 防止重复插入

**调用时机**：`Main.main()` 方法中，DatabaseInitializer之后调用

```java
public class DataInitializer {
    public static void initialize() {
        initAdmin();
        initStudents();
        initCoaches();
        initTimeSlots();
    }
}
```

### 11.3 执行顺序

```
程序启动
    ↓
DatabaseInitializer.initialize()  ← 创建表结构
    ↓
DataInitializer.initialize()     ← 初始化演示数据
    ↓
启动登录界面
```

---

## 12. 配置文件安全处理

### 12.1 安全规范

- **不要提交真实的 config.properties** 到版本控制
- 应提供 `config.example.properties` 作为配置模板
- `.gitignore` 中应忽略 `src/main/resources/config.properties`

### 12.2 配置步骤

1. 复制配置示例文件：
```bash
cp src/main/resources/config.example.properties src/main/resources/config.properties
```

2. 编辑 `config.properties`，填写本地 MySQL 配置：

```properties
db.url=jdbc:mysql://localhost:3306/driving_school?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai
db.username=root
db.password=your_password
db.driver=com.mysql.cj.jdbc.Driver
```

---

## 13. UI 样式统一工具 UIStyleUtil

### 13.1 职责

提供统一的 Swing 界面样式，包括：
- 按钮样式
- 输入框样式
- 表格样式
- 面板样式

### 13.2 常用方法

```java
public class UIStyleUtil {
    // 样式化按钮
    public static void stylePrimaryButton(JButton button);
    
    // 样式化普通按钮
    public static void styleButton(JButton button);
    
    // 样式化文本输入框
    public static void styleTextField(JTextField field);
    
    // 样式化密码输入框
    public static void stylePasswordField(JPasswordField field);
    
    // 样式化下拉框
    public static void styleComboBox(JComboBox<?> comboBox);
    
    // 样式化表格
    public static void styleTable(JTable table);
    
    // 样式化卡片面板
    public static void styleCardPanel(JPanel panel);
    
    // 样式化带标题的面板
    public static void styleTitledPanel(JPanel panel, String title);
}
```

---

## 14. 关键工具类

### 14.1 DBUtil（数据库连接管理）

```java
public class DBUtil {
    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void close(Connection conn, PreparedStatement ps, ResultSet rs) {
        // 关闭连接
    }
}
```

**特点**：
- 使用单例模式管理配置
- 每次操作获取新连接（不是连接池）
- 确保 `finally` 块中关闭所有资源

### 14.2 ValidationUtil（输入校验）

```java
public class ValidationUtil {
    public static boolean isEmpty(String str);
    public static boolean isValidDate(String date);
    public static boolean isPositiveNumber(String num);
    public static boolean isValidPhone(String phone);
}
```

### 14.3 PasswordUtil（密码加密）

```java
public class PasswordUtil {
    public static String encrypt(String password);    // SHA-256加密
    public static boolean verify(String input, String stored);  // 验证密码
}
```

---

## 15. 异常处理机制

### 15.1 自定义异常

```java
// 业务逻辑异常（用户操作错误）
public class BusinessException extends RuntimeException {
    public BusinessException(String message);
}

// 数据访问异常（数据库错误）
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause);
}
```

### 15.2 分层异常处理

| 层次 | 异常处理方式 |
|------|-------------|
| DAO层 | 捕获SQLException，抛出DataAccessException |
| Service层 | 捕获DataAccessException，抛出BusinessException |
| Swing层 | 捕获BusinessException，显示友好提示 |

---

## 16. 代码安全性

1. **密码加密**：使用SHA-256加密存储密码
2. **SQL注入防护**：所有SQL使用PreparedStatement
3. **输入验证**：所有用户输入必须经过ValidationUtil校验
4. **权限隔离**：三层角色（学员/教练/管理员）功能严格隔离
5. **审计日志**：敏感操作记录操作日志
6. **异常处理**：分层捕获异常，防止信息泄露

---

## 17. 后续优化方向

### 17.1 业务功能扩展

1. 学员练车签到打卡功能
2. 学车费用统计、补考费用计算
3. 学员对教练评价打分
4. 学车进度自动提醒
5. 爽约预约处罚机制
6. 系统公告发布功能

### 17.2 技术层面扩展

1. 学时报表、学员信息表格导出
2. 更多业务计算策略
3. 局域网多端同时使用
4. Web 版本升级
5. 操作日志查询
6. 数据备份和恢复

---

## 18. 版本历史

| 版本 | 日期 | 说明 |
|------|------|------|
| 1.0 | 2026-05-20 | 初始版本 |
| 1.1 | 2026-05-22 | 补充策略模式说明 |
| 2.0 | 2026-05-26 | 更新项目结构为driving包；补充time_slots和coach_time_slots设计 |
| 3.0 | 2026-06-01 | 删除考试模块描述；补充apply_car_type/apply_subject快照字段说明；更新教练端预约管理整合说明；补充密码重置下拉框选择功能说明 |

---

**说明**：早期版本曾规划考试相关模块（考试预约审核、考试成绩管理、考点信息管理），当前版本已删除，系统聚焦练车预约、时段管理和学时管理。

---

## 19. 教练端预约管理整合说明

教练端预约相关功能已整合为"预约管理"模块：

| 功能 | 说明 |
|------|------|
| 查看预约 | 教练只能查看和管理自己的预约 |
| 审核通过 | 教练可以审核通过待审核预约 |
| 取消预约 | 教练可以取消未完成预约 |
| 标记完成 | 教练可以将已通过预约标记为已完成，标记完成时自动生成学时记录 |

教练端最终 Tab 结构：
1. 预约管理（整合原分散功能）
2. 我的时段管理

---

## 20. 预约校验规则汇总

### 添加/修改预约校验
1. 学员账号状态正常
2. 教练存在且可教授该学员目标车型（通过 teach_car_type 判断）
3. 教练存在且可教授该学员当前科目（通过 available_subjects 判断）
4. 平台时段存在且启用（status = 'ACTIVE'）
5. 教练已开放该时段（coach_time_slots.status = 'AVAILABLE'）
6. 预约日期格式正确
7. 同一学员同一时段不重复预约
8. 教练在该时段没有冲突预约

### 修改预约特殊规则
- 冲突检测排除当前 bookingId，避免把自己当成冲突

### 取消预约校验
1. 预约存在
2. 取消者是预约学员本人（学员端）或有权限用户（管理员/教练）
3. 预约类型是 APPLICATION（学员主动申请）或 ADMIN（管理员安排）
4. 预约状态是 PENDING 或 APPROVED

---

## 21. 学时计算流程

```
预约状态变为 COMPLETED
    ↓
根据预约时段 start_time 和 end_time 计算原始学时
    ↓
根据练车类型（普通/夜间/节假日/模拟考场）选择策略
    ↓
策略模式计算有效学时（原始学时 × 倍率）
    ↓
有效学时保留 1 位小数
    ↓
创建 hour_records 学时记录
    ↓
更新学员累计有效学时和练车次数
```

学时科目优先使用预约创建时保存的 `apply_subject`（快照字段）。