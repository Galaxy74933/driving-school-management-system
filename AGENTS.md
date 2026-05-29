# 驾校学员练车预约管理系统 AI 开发指令

## 项目概述

这是一个驾校学员练车预约管理系统，使用 Java 8+ 开发，采用 Java Swing 作为前端界面，MySQL 作为数据存储。系统包含学员、教练、管理员三个角色，实现练车预约、学时管理等功能，并使用策略模式进行学时计算架构设计。

**技术栈**：
- Java 8+
- Java Swing（前端界面）
- MySQL 8.0+（数据存储）
- JDBC + PreparedStatement（数据库访问）

**项目根包**：`driving`

---

## 分层架构规范

### 各层职责

| 层次 | 组件 | 职责 | 约束 |
|------|------|------|------|
| **视图层** | Swing 组件 | 用户交互、数据展示、接收用户输入 | **只能调用 Service，不能直接访问 DAO** |
| **业务层** | Service 类 | 业务逻辑处理、数据校验、事务管理、调用 DAO | 处理所有业务逻辑和校验 |
| **数据层** | DAO 类 | 数据库 CRUD 操作、SQL 执行 | **必须使用 PreparedStatement** |
| **模型层** | Model 类 | 数据对象、getter/setter | - |
| **策略层** | Strategy 类 | 学时计算规则 | - |
| **工厂层** | Factory 类 | 创建策略实例 | - |
| **工具层** | Util 类 | 数据库连接、输入校验、密码加密、界面样式等 | - |

### 调用流程

```
用户操作（Swing 界面）
    ↓ 调用
Service 层（业务逻辑 + 校验）
    ↓ 调用
DAO 层（数据库操作）
    ↓ 执行
MySQL 数据库
```

**重要约束**：
1. **不要直接在 Swing 中写 SQL**
2. **Swing 层只负责界面和事件**
3. **业务逻辑写在 Service 层**
4. **数据库操作写在 Dao 层**

---

## 开发规范

### 1. 包和命名规范
- 项目根包：`driving`
- 包名使用小写蛇形命名（如 `driving.dao`、`driving.service`）
- 类名使用 PascalCase
- 方法名和变量名使用 camelCase
- 常量使用 UPPER_SNAKE_CASE
- 缩进使用 4 个空格
- 每行代码不超过 120 个字符
- 使用 JavaDoc 注释说明类和方法的功能

### 2. 数据库操作规范
- 使用 JDBC + PreparedStatement 防止 SQL 注入
- 禁止字符串拼接 SQL
- 数据库连接使用 DBUtil 工具类
- finally 块中必须关闭所有资源（Connection、PreparedStatement、ResultSet）
- 数据库字段名保持英文，Java 模型属性名使用 camelCase
- **修改数据库字段时必须同步：**
  - db.sql
  - DatabaseInitializer.java

### 3. Service 层规范
- 所有业务逻辑和校验必须在 Service 层完成
- 数据校验：非空检查、格式校验、业务规则校验
- 抛出 BusinessException 表示业务逻辑错误
- 捕获 DataAccessException 并转换为 BusinessException
- **添加或修改预约时必须经过 Service 层校验**

### 4. Swing 界面规范
- 所有用户提示使用**中文**
- 表格列名使用**中文**
- 错误提示使用**中文**
- 避免阻塞事件调度线程，耗时操作使用后台线程
- 捕获 Service 层抛出的 BusinessException 并显示友好提示
- **中文显示和英文存储要做映射**

### 5. 注册校验机制
- 用户注册时校验编号存在且姓名与管理员预录入信息匹配
- 校验失败抛出明确的错误提示

### 6. 异常处理规范
- BusinessException：业务逻辑异常（用户操作错误）
- DataAccessException：数据访问异常（数据库错误）
- 分层处理：DAO 抛 DataAccessException，Service 捕获后抛 BusinessException，Swing 捕获显示提示

### 7. 敏感操作审计日志
- 以下敏感操作必须自动记录审计日志：
  - 修改他人信息
  - 重置密码
  - 删除操作
  - 学时记录修改

---

## 模块开发顺序

新增功能模块时，必须按以下顺序开发：

```
1. model（数据模型）
    ↓
2. db.sql + DatabaseInitializer（数据库结构）
    ↓
3. dao（数据访问层）
    ↓
4. service（业务逻辑层）
    ↓
5. Swing 界面（视图层）
```

**重要约束**：
- 每次只实现一个模块，不要一次性大改整个项目
- 完成一个模块后进行测试，确认正常后再继续下一个模块
- 新增功能时，如果涉及新表，必须同步更新 db.sql 和 DatabaseInitializer

---

## DatabaseInitializer 规范

### 职责
程序启动时自动创建缺失的数据表。

### 安全约束
- **只使用** `CREATE TABLE IF NOT EXISTS`（安全，不会重复创建）
- **只使用** `ALTER TABLE ... ADD COLUMN IF NOT EXISTS`
- **禁止使用** DROP TABLE、DELETE、TRUNCATE
- 不初始化任何业务数据

### 调用时机
Main.main() 方法最开始调用，在 DataInitializer 之前。

---

## DataInitializer 规范

### 职责
程序启动时初始化演示数据（管理员账号、演示学员、演示教练、演示时段等）。

### 安全约束
- 使用 `INSERT ... ON DUPLICATE KEY UPDATE` 防止重复插入
- **禁止使用** DROP TABLE、DELETE、TRUNCATE
- 不创建或修改表结构

### 调用时机
Main.main() 方法中，DatabaseInitializer 之后调用。

---

## 教练时段管理规范

### 设计背景
- 管理员统一配置"平台时段"（time_slots 表）
- 教练从平台已启用时段中选择个人可用时段（coach_time_slots 表）
- 学员只能预约"平台启用 + 教练可用"的时段

### 数据模型
- **time_slots（平台时段表）**：管理员配置的全平台可用时段
- **coach_time_slots（教练个人时段关联表）**：教练与平台时段的多对多关系

### 业务规则
1. 平台时段存在且 status = 'ACTIVE'
2. 教练已将该时段设置为 AVAILABLE
3. 不存在学员/教练预约冲突

### 学员预约查询 SQL
```sql
SELECT ts.* FROM time_slots ts
INNER JOIN coach_time_slots cts ON ts.time_slot_id = cts.time_slot_id
WHERE ts.status = 'ACTIVE'
  AND cts.coach_id = ?
  AND cts.status = 'AVAILABLE'
```

---

## 预约校验规范

学员提交预约时，Service 层必须校验：

### 提交预约校验（submitBooking）
1. 学员账号状态正常
2. 教练存在且可教授该学员目标车型和当前科目
3. 平台时段存在且启用
4. 教练已开放该时段（coach_time_slot.status = 'AVAILABLE'）
5. 预约日期格式正确
6. 同一学员同一时段不重复预约
7. 教练在该时段没有冲突预约

### 取消预约校验（cancelBooking）
1. 预约存在
2. 取消者是预约学员本人
3. 预约类型是 APPLICATION（学员主动申请）
4. 预约状态是 PENDING 或 APPROVED

### 预约状态统一使用
- **PENDING**：待审核
- **APPROVED**：已通过
- **CANCELLED**：已取消
- **COMPLETED**：已完成

### 预约快照字段
预约表（bookings）包含以下快照字段：
- **apply_car_type**：预约创建时学员的目标车型（不随学员后续变更而变化）
- **apply_subject**：预约创建时学员的当前科目（不随学员后续变更而变化）

---

## 学时计算规范

### 策略模式
本项目在学时计算中使用策略模式。

不同练车类型对应不同学时倍率：

| 练车类型 | 倍率 |
|----------|------|
| 普通练车 | 1.0 |
| 夜间练车 | 1.1 |
| 节假日练车 | 1.1 |
| 模拟考场 | 1.2 |

通过策略模式封装不同计算规则，使后续新增练车类型时只需要新增策略类，而不需要大量修改业务代码。

### 学时统计
- **学时统计以 hour_records 为准**
- 预约完成后自动生成学时记录
- 原始学时根据预约时段开始时间和结束时间自动计算
- 练车科目优先使用预约创建时保存的 apply_subject
- 有效学时显示保留 1 位小数

---

## 代码风格

- 包名使用小写蛇形命名（`driving.dao`）
- 类名使用 PascalCase
- 方法名和变量名使用 camelCase
- 常量使用 UPPER_SNAKE_CASE
- 缩进使用 4 个空格
- 每行代码不超过 120 个字符
- 使用 JavaDoc 注释说明类和方法的功能

---

## 测试要求

每个功能模块完成后进行手动测试：
- 测试三种角色的登录和权限隔离
- 测试预约冲突检测功能
- 测试学时计算策略的正确性（普通1.0×、夜间1.1×、节假日1.1×、模拟考场1.2×）
- 测试管理员直接安排练车功能（学员和教练不可修改）
- 测试边界情况：空输入、负数、重复预约等
- 测试教练个人时段管理（设为可用/取消可用）
- 测试学员预约只能选择"平台启用 + 教练可用"时段
- 测试密码重置功能（选择账号类型后下拉框加载账号列表）

---

## 注意事项

- 保持代码简洁，避免过度设计
- 优先实现核心功能（登录、预约、学时管理）
- 确保数据库连接正确关闭，避免连接泄漏
- 密码使用加密存储，禁止明文存储
- 遵循单一职责原则，每个类只负责一个功能
- 使用日志记录关键操作，便于排查问题
- 确保 Swing 界面响应及时，避免阻塞事件调度线程
- **不要随意修改已有可运行功能**
- **如果发现字段不一致，优先让 DAO 和数据库真实字段保持一致**
- **新增模块时必须按顺序：model → db.sql / DatabaseInitializer → dao → service → Swing界面**

---

## 数据库表清单

当前项目数据库表：
1. **users**（用户表）- 用户登录账号信息
2. **students**（学员表）- 学员基础信息，包含 student_id、name、target_car_type、current_subject、total_effective_hours、total_practice_count、status 等
3. **coaches**（教练表）- 教练基础信息，包含 coach_id、name、teach_car_type（支持多选，逗号拼接）、available_subjects（支持多选，逗号拼接）、account_status 等
4. **time_slots**（平台时段表）- 平台练车时段，包含 time_slot_id、slot_date、weekday、start_time、end_time、status
5. **coach_time_slots**（教练开放时段表）- 用于记录某个教练开放了哪些平台时段
6. **bookings**（预约信息表）- 预约信息，包含 booking_id、student_id、coach_id、booking_date、time_slot_id、arrangement_type、status、apply_car_type、apply_subject 等
7. **hour_records**（学时记录表）- 学时记录，包含 record_id、booking_id、student_id、coach_id、practice_date、original_hours、effective_hours、subject、record_time 等

**说明**：早期版本曾规划考试相关模块（exam_bookings、exam_sites），当前版本已删除，系统聚焦练车预约、时段管理和学时管理。

---

## 密码重置功能规范

### 功能要求
- 管理员选择账号类型（学员/教练/管理员）
- 选择账号类型后，系统自动加载该类型下已有账号
- 账号通过下拉框选择，不再手动输入
- 下拉框显示格式：学员显示 student_id + " " + name，教练显示 coach_id + " " + name，管理员显示 username
- 重置密码时提取真实账号 ID 进行操作

### Service 层方法
在 AdminService 中提供以下方法：
- `listStudentAccounts()`：查询所有学员账号
- `listCoachAccounts()`：查询所有教练账号  
- `listAdminAccounts()`：查询所有管理员账号
- `listResettableAccounts(String accountType)`：根据账号类型查询账号列表

### 界面联动
账号类型 JComboBox 添加监听器，选择变化时自动刷新账号下拉框

---

## 开发约束汇总

1. **不要直接在 Swing 中写 SQL**
2. **Swing 层只负责界面和事件**
3. **业务逻辑写在 Service 层**
4. **数据库操作写在 Dao 层**
5. **修改数据库字段时必须同步**：
   - db.sql
   - DatabaseInitializer.java
6. **预约状态统一使用**：
   - PENDING（待审核）
   - APPROVED（已通过）
   - CANCELLED（已取消）
   - COMPLETED（已完成）
7. **中文显示和英文存储要做映射**
8. **添加或修改预约时必须经过 Service 层校验**
9. **学时统计以 hour_records 为准**
10. **不要恢复考试相关模块**
11. **不要提交真实数据库密码**（使用 config.example.properties 模板）