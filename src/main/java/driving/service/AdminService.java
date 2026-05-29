package driving.service;

import driving.dao.BookingDao;
import driving.dao.CoachDao;
import driving.dao.HourRecordDao;
import driving.dao.StudentDao;
import driving.dao.UserDao;
import driving.enums.ArrangementType;
import driving.enums.BookingStatus;
import driving.enums.PracticeType;
import driving.exception.BusinessException;
import driving.model.Booking;
import driving.model.Coach;
import driving.model.HourRecord;
import driving.model.Student;
import driving.model.TimeSlot;
import driving.model.User;
import driving.strategy.HourCalculateStrategy;
import driving.strategy.HourStrategyFactory;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
     * 管理员服务类
     * 处理管理员相关的业务逻辑。
     */
    public class AdminService {
        private final StudentDao studentDao = new StudentDao();
        private final CoachDao coachDao = new CoachDao();
        private final BookingDao bookingDao = new BookingDao();
        private final HourRecordDao hourRecordDao = new HourRecordDao();
        private final UserDao userDao = new UserDao();
        private final TimeSlotService timeSlotService = new TimeSlotService();
        private final CoachTimeSlotService coachTimeSlotService = new CoachTimeSlotService();
        private final BookingService bookingService = new BookingService();

        /**
         * 准备学时记录预览信息
         * 
         * @param bookingId 预约编号
         * @return 包含 originalHours, subject, bookingDate, studentId, coachId 的 Map
         */
        public Map<String, Object> prepareHourRecordPreview(String bookingId) {
            if (bookingId == null || bookingId.trim().isEmpty()) {
                throw new BusinessException("预约编号不能为空");
            }

            Booking booking = bookingDao.findById(bookingId.trim());
            if (booking == null) {
                throw new BusinessException("预约不存在");
            }

            Map<String, Object> preview = new HashMap<>();
            preview.put("bookingId", bookingId);
            preview.put("studentId", booking.getStudentId());
            preview.put("coachId", booking.getCoachId());
            preview.put("bookingDate", booking.getBookingDate());

            // 计算原始学时
            double originalHours = calculateOriginalHours(booking.getTimeSlotId());
            preview.put("originalHours", originalHours);

            // 获取学员当前科目
            String subject = getStudentCurrentSubject(booking.getStudentId());
            preview.put("subject", subject);

            return preview;
        }

        /**
         * 根据时段ID计算原始学时
         */
        private double calculateOriginalHours(String timeSlotId) {
            TimeSlot timeSlot = timeSlotService.getTimeSlotById(timeSlotId);
            if (timeSlot == null) {
                throw new BusinessException("时段不存在");
            }

            String startTimeStr = timeSlot.getStartTime();
            String endTimeStr = timeSlot.getEndTime();

            if (startTimeStr == null || startTimeStr.trim().isEmpty() ||
                endTimeStr == null || endTimeStr.trim().isEmpty()) {
                throw new BusinessException("练车时段时间格式错误");
            }

            try {
                LocalTime start = LocalTime.parse(startTimeStr);
                LocalTime end = LocalTime.parse(endTimeStr);

                if (!end.isAfter(start)) {
                    throw new BusinessException("练车结束时间必须晚于开始时间");
                }

                long minutes = Duration.between(start, end).toMinutes();
                return minutes / 60.0;
            } catch (DateTimeParseException e) {
                throw new BusinessException("练车时段时间格式错误");
            }
        }

        /**
         * 获取学员当前科目
         */
        private String getStudentCurrentSubject(String studentId) {
            Student student = studentDao.findById(studentId);
            if (student == null) {
                throw new BusinessException("学员不存在");
            }

            String currentSubject = student.getCurrentSubject();
            if (currentSubject == null || currentSubject.trim().isEmpty()) {
                throw new BusinessException("学员当前科目未设置，无法录入学时");
            }

            return currentSubject.trim();
        }

    /**
     * 添加学员信息。
     *
     * @param student 要添加的学员对象
     */
    public void addStudent(Student student) {
        if (studentDao.findById(student.getStudentId()) != null) {
            throw new BusinessException("学员编号 " + student.getStudentId() + " 已存在，无法重复添加");
        }
        studentDao.add(student);
    }

    /**
     * 修改学员信息。
     *
     * @param studentId        学员编号
     * @param name             姓名
     * @param targetCarType    目标准驾车型
     * @param currentSubject   当前科目
     * @param totalEffectiveHours 有效学时
     */
    public void updateStudent(String studentId, String name, String targetCarType, 
                              String currentSubject, Double totalEffectiveHours) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new BusinessException("学员编号不能为空");
        }
        
        Student student = studentDao.findById(studentId.trim());
        if (student == null) {
            throw new BusinessException("学员不存在");
        }
        
        if (name == null || name.trim().isEmpty()) {
            throw new BusinessException("姓名不能为空");
        }
        if (targetCarType == null || targetCarType.trim().isEmpty()) {
            throw new BusinessException("目标准驾车型不能为空");
        }
        if (currentSubject == null || currentSubject.trim().isEmpty()) {
            throw new BusinessException("当前科目不能为空");
        }
        if (totalEffectiveHours == null || totalEffectiveHours < 0) {
            throw new BusinessException("有效学时必须大于等于0");
        }
        
        // 更新学员信息
        student.setName(name.trim());
        student.setTargetCarType(targetCarType.trim());
        student.setCurrentSubject(currentSubject.trim());
        student.setTotalEffectiveHours(totalEffectiveHours);
        
        studentDao.update(student);
    }

    /**
     * 添加教练信息。
     *
     * @param coach 要添加的教练对象
     */
    public void addCoach(Coach coach) {
        if (coachDao.findById(coach.getCoachId()) != null) {
            throw new BusinessException("教练编号 " + coach.getCoachId() + " 已存在，无法重复添加");
        }
        coachDao.add(coach);
    }

    /**
     * 管理员直接安排练车预约。
     *
     * @param studentId 学员编号
     * @param coachId 教练编号
     * @param bookingDate 预约日期
     * @param timeSlotId 时段ID
     * @return 创建后的预约对象
     */
    public Booking createAdminBooking(String studentId, String coachId, String bookingDate, String timeSlotId) {
        return createAdminBooking(studentId, coachId, bookingDate, timeSlotId, BookingStatus.APPROVED.name());
    }

    public Booking createAdminBooking(String studentId, String coachId, String bookingDate, String timeSlotId, String status) {
        if (studentDao.findById(studentId) == null) {
            throw new BusinessException("学员不存在");
        }
        if (coachDao.findById(coachId) == null) {
            throw new BusinessException("教练不存在");
        }
        
        // 校验教练是否能教授学员（车型和科目）
        bookingService.validateCoachCanTeachStudent(studentId, coachId);
        
        TimeSlot timeSlot = timeSlotService.getTimeSlotById(timeSlotId);
        if (timeSlot == null) {
            throw new BusinessException("时段不存在");
        }
        timeSlotService.validateTimeSlot(timeSlotId);
        coachTimeSlotService.validateCoachTimeSlot(coachId, timeSlotId);

        String actualBookingDate = timeSlot.getSlotDate();

        for (Booking booking : bookingDao.findAll()) {
            if (actualBookingDate.equals(booking.getBookingDate()) && timeSlotId.equals(booking.getTimeSlotId())) {
                if (studentId.equals(booking.getStudentId())) {
                    if (!BookingStatus.CANCELLED.name().equals(booking.getStatus())) {
                        throw new BusinessException("该学员在该时段已有预约");
                    }
                }
                if (coachId.equals(booking.getCoachId())) {
                    if (!BookingStatus.CANCELLED.name().equals(booking.getStatus())) {
                        throw new BusinessException("该教练在该时段已有预约");
                    }
                }
            }
        }

        // 获取学员信息，设置申请车型和科目（历史快照）
        Student student = studentDao.findById(studentId);
        
        Booking booking = new Booking();
        booking.setBookingId("B" + System.currentTimeMillis());
        booking.setStudentId(studentId);
        booking.setCoachId(coachId);
        booking.setBookingDate(actualBookingDate);
        booking.setTimeSlotId(timeSlotId);
        booking.setArrangementType(ArrangementType.ADMIN.name());
        booking.setStatus(status);
        booking.setApplyCarType(student.getTargetCarType());
        booking.setApplySubject(student.getCurrentSubject());
        booking.setIsNightPractice(false);
        booking.setIsHolidayPractice(false);
        booking.setIsSimulationExam(false);
        bookingDao.add(booking);
        return booking;
    }

    /**
     * 获取所有学员列表。
     *
     * @return 所有学员集合
     */
    public List<Student> listStudents() {
        return studentDao.findAll();
    }

    /**
     * 获取所有学员，先同步累计学时
     * 
     * @return 学员列表
     */
    public List<Student> listStudentsWithRefreshedHours() {
        // 先刷新所有学员的累计学时
        StudentService studentService = new StudentService();
        studentService.refreshAllStudentLearningSummary();
        
        // 再返回最新的学员列表
        return studentDao.findAll();
    }

    /**
     * 删除学员信息。
     *
     * @param studentId 学员编号
     */
    public void deleteStudent(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new BusinessException("学员编号不能为空");
        }
        
        Student student = studentDao.findById(studentId.trim());
        if (student == null) {
            throw new BusinessException("学员不存在");
        }
        
        try {
            studentDao.deleteById(studentId.trim());
        } catch (RuntimeException ex) {
            // 捕获外键约束异常
            if (ex.getMessage() != null && ex.getMessage().contains("foreign key constraint")) {
                throw new BusinessException("该学员已有预约或学时记录，不能直接删除");
            }
            throw ex;
        }
    }

    /**
     * 删除平台时段。
     *
     * @param timeSlotId 时段编号
     */
    public void deleteTimeSlotByAdmin(String timeSlotId) {
        if (timeSlotId == null || timeSlotId.trim().isEmpty()) {
            throw new BusinessException("时段编号不能为空");
        }

        TimeSlot timeSlot = timeSlotService.getTimeSlotById(timeSlotId.trim());
        if (timeSlot == null) {
            throw new BusinessException("时段不存在");
        }

        // 检查是否存在预约记录
        int bookingCount = bookingDao.countByTimeSlotId(timeSlotId.trim());
        if (bookingCount > 0) {
            throw new BusinessException("该时段已有预约记录，不能删除。请先处理相关预约。");
        }

        // 删除教练可用时段关联
        coachTimeSlotService.deleteByTimeSlotId(timeSlotId.trim());

        // 删除时段
        timeSlotService.deleteTimeSlot(timeSlotId.trim());
    }

    /**
     * 获取所有教练列表。
     *
     * @return 所有教练集合
     */
    public List<Coach> listCoaches() {
        return coachDao.findAll();
    }

    /**
     * 修改教练信息。
     *
     * @param coach 教练对象
     */
    public void updateCoach(Coach coach) {
        if (coach == null) {
            throw new BusinessException("教练对象不能为空");
        }
        if (coach.getCoachId() == null || coach.getCoachId().trim().isEmpty()) {
            throw new BusinessException("教练编号不能为空");
        }
        
        Coach existingCoach = coachDao.findById(coach.getCoachId().trim());
        if (existingCoach == null) {
            throw new BusinessException("教练不存在");
        }
        
        coachDao.update(coach);
    }

    /**
     * 获取所有预约列表。
     *
     * @return 所有预约集合
     */
    public List<Booking> listAllBookings() {
        return bookingDao.findAll();
    }

    /**
     * 根据学员编号查询预约列表。
     *
     * @param studentId 学员编号
     * @return 预约列表
     */
    public List<Booking> listBookingsByStudent(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new BusinessException("学员编号不能为空");
        }
        return bookingDao.findByStudentId(studentId.trim());
    }

    /**
     * 根据教练编号查询预约列表。
     *
     * @param coachId 教练编号
     * @return 预约列表
     */
    public List<Booking> listBookingsByCoach(String coachId) {
        if (coachId == null || coachId.trim().isEmpty()) {
            throw new BusinessException("教练编号不能为空");
        }
        return bookingDao.findByCoachId(coachId.trim());
    }

    /**
     * 管理员取消预约。
     *
     * @param bookingId 预约编号
     */
    public void cancelBookingByAdmin(String bookingId) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new BusinessException("预约编号不能为空");
        }

        Booking booking = bookingDao.findById(bookingId.trim());
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }

        if (BookingStatus.CANCELLED.name().equals(booking.getStatus())) {
            throw new BusinessException("该预约已取消");
        }

        if (BookingStatus.COMPLETED.name().equals(booking.getStatus())) {
            throw new BusinessException("已完成预约不能取消");
        }

        if (!BookingStatus.PENDING.name().equals(booking.getStatus())
                && !BookingStatus.APPROVED.name().equals(booking.getStatus())) {
            throw new BusinessException("只有待审核或已通过的预约可以取消");
        }

        booking.setStatus(BookingStatus.CANCELLED.name());
        bookingDao.update(booking);
    }

    /**
     * 管理员审核通过预约。
     *
     * @param bookingId 预约编号
     */
    public void approveBookingByAdmin(String bookingId) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new BusinessException("预约编号不能为空");
        }

        Booking booking = bookingDao.findById(bookingId.trim());
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }

        if (BookingStatus.APPROVED.name().equals(booking.getStatus())) {
            throw new BusinessException("该预约已通过");
        }

        if (BookingStatus.COMPLETED.name().equals(booking.getStatus())) {
            throw new BusinessException("已完成预约不能再审核");
        }

        if (!BookingStatus.PENDING.name().equals(booking.getStatus())
                && !BookingStatus.CANCELLED.name().equals(booking.getStatus())) {
            throw new BusinessException("只有待审核或已取消的预约可以审核通过");
        }

        booking.setStatus(BookingStatus.APPROVED.name());
        bookingDao.update(booking);
    }

    /**
     * 管理员取消预约（驳回）。
     *
     * @param bookingId 预约编号
     */
    public void rejectBookingByAdmin(String bookingId) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new BusinessException("预约编号不能为空");
        }

        Booking booking = bookingDao.findById(bookingId.trim());
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }

        if (BookingStatus.CANCELLED.name().equals(booking.getStatus())) {
            throw new BusinessException("该预约已取消");
        }

        if (BookingStatus.COMPLETED.name().equals(booking.getStatus())) {
            throw new BusinessException("已完成预约不能取消");
        }

        if (!BookingStatus.PENDING.name().equals(booking.getStatus())
                && !BookingStatus.APPROVED.name().equals(booking.getStatus())) {
            throw new BusinessException("只有待审核或已通过的预约可以取消");
        }

        booking.setStatus(BookingStatus.CANCELLED.name());
        bookingDao.update(booking);
    }

    /**
     * 管理员修改预约状态。
     * 如果预约当前状态是 COMPLETED，目标状态不是 COMPLETED，会删除对应学时记录并扣减学生累计学时。
     *
     * @param bookingId 预约编号
     * @param newStatus 新的预约状态
     */
    public void updateBookingStatusByAdmin(String bookingId, String newStatus) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new BusinessException("预约编号不能为空");
        }
        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new BusinessException("预约状态不能为空");
        }

        Booking booking = bookingDao.findById(bookingId.trim());
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }

        String currentStatus = booking.getStatus();

        if (currentStatus.equals(newStatus)) {
            throw new BusinessException("预约状态未发生变化");
        }

        // 如果原状态是 COMPLETED，新状态不是 COMPLETED：
        // 不检查时段可用性，执行学时回退逻辑
        if (BookingStatus.COMPLETED.name().equals(currentStatus) 
                && !BookingStatus.COMPLETED.name().equals(newStatus)) {
            HourRecord hourRecord = hourRecordDao.findByBookingId(bookingId.trim());
            if (hourRecord != null) {
                Student student = studentDao.findById(booking.getStudentId());
                if (student != null) {
                    Double effectiveHours = hourRecord.getEffectiveHours();
                    if (effectiveHours != null && student.getTotalEffectiveHours() != null) {
                        // 使用 BigDecimal 处理扣减学时，保留1位小数
                        BigDecimal newTotal = BigDecimal.valueOf(student.getTotalEffectiveHours())
                                .subtract(BigDecimal.valueOf(effectiveHours))
                                .setScale(1, RoundingMode.HALF_UP);
                        student.setTotalEffectiveHours(newTotal.doubleValue());
                    }

                    if (student.getTotalPracticeCount() != null && student.getTotalPracticeCount() > 0) {
                        student.setTotalPracticeCount(student.getTotalPracticeCount() - 1);
                    }

                    studentDao.update(student);
                }

                hourRecordDao.deleteByBookingId(bookingId.trim());
            }
        } else {
            // 非 COMPLETED -> 其他状态的情况
            // 如果新状态是 APPROVED，检查时段是否可用
            if (BookingStatus.APPROVED.name().equals(newStatus)) {
                bookingService.validateBookingAvailable(
                    booking.getCoachId(), 
                    booking.getTimeSlotId(), 
                    booking.getBookingDate(), 
                    bookingId
                );
            }
        }

        booking.setStatus(newStatus);
        bookingDao.update(booking);
    }

    public void updateBookingStatusByAdmin(String bookingId, String newStatus, double originalHours, String subject, String practiceTypeStr) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new BusinessException("预约编号不能为空");
        }
        if (newStatus == null || newStatus.trim().isEmpty()) {
            throw new BusinessException("预约状态不能为空");
        }

        Booking booking = bookingDao.findById(bookingId.trim());
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }

        String currentStatus = booking.getStatus();

        if (currentStatus.equals(newStatus)) {
            throw new BusinessException("预约状态未发生变化");
        }

        // 如果原状态是 COMPLETED，新状态不是 COMPLETED：
        // 不检查时段可用性，执行学时回退逻辑
        if (BookingStatus.COMPLETED.name().equals(currentStatus) 
                && !BookingStatus.COMPLETED.name().equals(newStatus)) {
            HourRecord hourRecord = hourRecordDao.findByBookingId(bookingId.trim());
            if (hourRecord != null) {
                Student student = studentDao.findById(booking.getStudentId());
                if (student != null) {
                    Double effectiveHours = hourRecord.getEffectiveHours();
                    if (effectiveHours != null && student.getTotalEffectiveHours() != null) {
                        // 使用 BigDecimal 处理扣减学时，保留1位小数
                        BigDecimal newTotal = BigDecimal.valueOf(student.getTotalEffectiveHours())
                                .subtract(BigDecimal.valueOf(effectiveHours))
                                .setScale(1, RoundingMode.HALF_UP);
                        student.setTotalEffectiveHours(newTotal.doubleValue());
                    }

                    if (student.getTotalPracticeCount() != null && student.getTotalPracticeCount() > 0) {
                        student.setTotalPracticeCount(student.getTotalPracticeCount() - 1);
                    }

                    studentDao.update(student);
                }

                hourRecordDao.deleteByBookingId(bookingId.trim());
            }
        } else {
            // 非 COMPLETED -> 其他状态的情况
            // 如果新状态是 APPROVED 或 COMPLETED，检查时段是否可用
            if (BookingStatus.APPROVED.name().equals(newStatus) || 
                BookingStatus.COMPLETED.name().equals(newStatus)) {
                bookingService.validateBookingAvailable(
                    booking.getCoachId(), 
                    booking.getTimeSlotId(), 
                    booking.getBookingDate(), 
                    bookingId
                );
            }

            // 非 COMPLETED -> COMPLETED：录入学时
            if (!BookingStatus.COMPLETED.name().equals(currentStatus) 
                    && BookingStatus.COMPLETED.name().equals(newStatus)) {
                HourRecord existingHourRecord = hourRecordDao.findByBookingId(bookingId.trim());
                if (existingHourRecord != null) {
                    throw new BusinessException("该预约已有学时记录，不能重复录入学时");
                }

                PracticeType practiceType = PracticeType.valueOf(practiceTypeStr);
                HourCalculateStrategy strategy = HourStrategyFactory.getStrategy(practiceType);
                double rawEffectiveHours = strategy.calculate(originalHours);
                // 使用 BigDecimal 处理精度，保留1位小数
                BigDecimal effectiveHours = BigDecimal.valueOf(rawEffectiveHours)
                        .setScale(1, RoundingMode.HALF_UP);

                // 学时记录的科目优先使用 Booking.applySubject（历史快照），如果为空则使用传入的 subject
                String recordSubject = booking.getApplySubject();
                if (recordSubject == null || recordSubject.trim().isEmpty()) {
                    recordSubject = subject;
                }

                HourRecord hourRecord = new HourRecord();
                hourRecord.setRecordId("H" + System.currentTimeMillis());
                hourRecord.setStudentId(booking.getStudentId());
                hourRecord.setBookingId(bookingId);
                hourRecord.setPracticeDate(booking.getBookingDate());
                hourRecord.setOriginalHours(originalHours);
                hourRecord.setEffectiveHours(effectiveHours.doubleValue());
                hourRecord.setSubject(recordSubject);
                hourRecord.setCoachId(booking.getCoachId());
                hourRecord.setRecordTime(String.valueOf(System.currentTimeMillis()));
                hourRecordDao.add(hourRecord);

                Student student = studentDao.findById(booking.getStudentId());
                if (student != null) {
                    double currentTotal = student.getTotalEffectiveHours() != null ? student.getTotalEffectiveHours() : 0.0;
                    // 使用 BigDecimal 处理累计学时，保留1位小数
                    BigDecimal newTotal = BigDecimal.valueOf(currentTotal)
                            .add(effectiveHours)
                            .setScale(1, RoundingMode.HALF_UP);
                    student.setTotalEffectiveHours(newTotal.doubleValue());
                    
                    int currentCount = student.getTotalPracticeCount() != null ? student.getTotalPracticeCount() : 0;
                    student.setTotalPracticeCount(currentCount + 1);
                    
                    studentDao.update(student);
                }
            }
        }

        booking.setStatus(newStatus);
        bookingDao.update(booking);
    }

    /**
     * 管理员修改预约信息。
     *
     * @param bookingId 预约编号
     * @param studentId 学员编号
     * @param coachId 教练编号
     * @param bookingDate 预约日期
     * @param timeSlotId 时段ID
     */
    public void updateBookingByAdmin(String bookingId, String studentId, String coachId, String bookingDate, String timeSlotId) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new BusinessException("预约编号不能为空");
        }

        updateBookingByAdmin(bookingId, studentId, coachId, bookingDate, timeSlotId, false);
    }

    public void updateBookingByAdmin(String bookingId, String studentId, String coachId, String bookingDate, String timeSlotId, boolean fromStatusChange) {
        Booking booking = bookingDao.findById(bookingId.trim());
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }

        if (!fromStatusChange && BookingStatus.COMPLETED.name().equals(booking.getStatus())) {
            throw new BusinessException("已完成预约不能直接修改基本信息，如需修改请先变更状态");
        }

        if (studentDao.findById(studentId) == null) {
            throw new BusinessException("学员不存在");
        }
        if (coachDao.findById(coachId) == null) {
            throw new BusinessException("教练不存在");
        }
        
        // 校验教练是否能教授学员（车型和科目）
        bookingService.validateCoachCanTeachStudent(studentId, coachId);
        
        TimeSlot timeSlot = timeSlotService.getTimeSlotById(timeSlotId);
        if (timeSlot == null) {
            throw new BusinessException("时段不存在");
        }
        String actualBookingDate = timeSlot.getSlotDate();
        
        // 检查是否只有状态变化（学员、教练、时段都没变化）
        boolean onlyStatusChanged = booking.getStudentId().equals(studentId) 
                && booking.getCoachId().equals(coachId) 
                && booking.getTimeSlotId().equals(timeSlotId);
        
        // 如果只有状态变化，跳过教练时段可用性校验
        // 因为这是修改已有预约的状态，不是新建预约
        if (!onlyStatusChanged) {
            timeSlotService.validateTimeSlot(timeSlotId);
            coachTimeSlotService.validateCoachTimeSlot(coachId, timeSlotId);

            // 冲突检测（排除当前预约）
            for (Booking existing : bookingDao.findAll()) {
                if (bookingId.equals(existing.getBookingId())) {
                    continue;
                }
                if (actualBookingDate.equals(existing.getBookingDate()) && timeSlotId.equals(existing.getTimeSlotId())) {
                    if (studentId.equals(existing.getStudentId())) {
                        if (!BookingStatus.CANCELLED.name().equals(existing.getStatus())) {
                            throw new BusinessException("该学员在该时段已有其他预约");
                        }
                    }
                    if (coachId.equals(existing.getCoachId())) {
                        if (!BookingStatus.CANCELLED.name().equals(existing.getStatus())) {
                            throw new BusinessException("该教练在该时段已有其他预约");
                        }
                    }
                }
            }
        }

        booking.setStudentId(studentId);
        booking.setCoachId(coachId);
        booking.setBookingDate(actualBookingDate);
        booking.setTimeSlotId(timeSlotId);
        bookingDao.update(booking);
    }

    /**
     * 管理员删除预约。
     *
     * @param bookingId 预约编号
     */
    public void deleteBookingByAdmin(String bookingId) {
        if (bookingId == null || bookingId.trim().isEmpty()) {
            throw new BusinessException("预约编号不能为空");
        }

        Booking booking = bookingDao.findById(bookingId.trim());
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }

        // 通过 bookingId 查找对应的学时记录
        HourRecord hourRecord = hourRecordDao.findByBookingId(bookingId.trim());
        
        // 如果有学时记录，先处理学时回退
        if (hourRecord != null) {
            Student student = studentDao.findById(booking.getStudentId());
            if (student != null) {
                Double effectiveHours = hourRecord.getEffectiveHours();
                if (effectiveHours != null && student.getTotalEffectiveHours() != null) {
                    // 使用 BigDecimal 处理扣减学时，保留1位小数
                    BigDecimal newTotal = BigDecimal.valueOf(student.getTotalEffectiveHours())
                            .subtract(BigDecimal.valueOf(effectiveHours))
                            .setScale(1, RoundingMode.HALF_UP);
                    student.setTotalEffectiveHours(newTotal.doubleValue());
                }

                if (student.getTotalPracticeCount() != null && student.getTotalPracticeCount() > 0) {
                    student.setTotalPracticeCount(student.getTotalPracticeCount() - 1);
                }

                studentDao.update(student);
            }

            // 删除学时记录
            hourRecordDao.deleteByBookingId(bookingId.trim());
        }

        // 删除预约
        bookingDao.deleteById(bookingId.trim());
    }

    /**
     * 获取所有学时记录列表。
     *
     * @return 所有学时记录集合
     */
    public List<HourRecord> listHourRecords() {
        return hourRecordDao.findAll();
    }

    /**
     * 删除学时记录（同步扣减学员学时）。
     *
     * @param recordId 学时记录编号
     */
    public void deleteHourRecord(String recordId) {
        if (recordId == null || recordId.trim().isEmpty()) {
            throw new BusinessException("记录编号不能为空");
        }
        
        HourRecord hourRecord = hourRecordDao.findById(recordId.trim());
        if (hourRecord == null) {
            throw new BusinessException("学时记录不存在");
        }
        
        // 获取学员信息
        String studentId = hourRecord.getStudentId();
        Student student = studentDao.findById(studentId);
        if (student == null) {
            throw new BusinessException("关联学员不存在");
        }
        
        // 扣减学员的累计有效学时和练车次数
        Double effectiveHours = hourRecord.getEffectiveHours();
        if (effectiveHours != null && student.getTotalEffectiveHours() != null) {
            // 使用 BigDecimal 处理扣减学时，保留1位小数
            BigDecimal newTotal = BigDecimal.valueOf(student.getTotalEffectiveHours())
                    .subtract(BigDecimal.valueOf(effectiveHours))
                    .setScale(1, RoundingMode.HALF_UP);
            student.setTotalEffectiveHours(newTotal.doubleValue());
        }
        
        if (student.getTotalPracticeCount() != null) {
            student.setTotalPracticeCount(student.getTotalPracticeCount() - 1);
        }
        
        // 更新学员信息
        studentDao.update(student);
        
        // 删除学时记录
        hourRecordDao.deleteById(recordId.trim());
    }

    /**
     * 重置用户密码（按角色限制）。
     *
     * @param role 用户角色（STUDENT/COACH/ADMIN）
     * @param account 账号
     * @param newPassword 新密码
     */
    public void resetPassword(String role, String account, String newPassword) {
        if (role == null || role.trim().isEmpty()) {
            throw new BusinessException("账号类型不能为空");
        }
        if (account == null || account.trim().isEmpty()) {
            throw new BusinessException("账号不能为空");
        }
        if (newPassword == null || newPassword.trim().isEmpty()) {
            throw new BusinessException("新密码不能为空");
        }
        
        User user = userDao.findByAccount(account.trim());
        if (user == null) {
            throw new BusinessException("账号不存在");
        }
        
        if (!role.equals(user.getRole())) {
            throw new BusinessException("账号类型不匹配，请检查选择的账号类型");
        }
        
        userDao.updatePassword(account.trim(), newPassword.trim());
    }

    /**
     * 启用用户账号。
     *
     * @param account 账号
     */
    public void enableUser(String account) {
        if (account == null || account.trim().isEmpty()) {
            throw new BusinessException("账号不能为空");
        }
        
        User user = userDao.findByAccount(account.trim());
        if (user == null) {
            throw new BusinessException("账号不存在");
        }
        
        userDao.updateStatus(account.trim(), "REGISTERED");
    }

    /**
     * 停用用户账号。
     *
     * @param account 账号
     */
    public void disableUser(String account) {
        if (account == null || account.trim().isEmpty()) {
            throw new BusinessException("账号不能为空");
        }
        
        User user = userDao.findByAccount(account.trim());
        if (user == null) {
            throw new BusinessException("账号不存在");
        }
        
        userDao.updateStatus(account.trim(), "DISABLED");
    }

    /**
     * 获取所有学员账号列表（带姓名）
     * 
     * @return 包含账号ID和显示名称的Map列表
     */
    public List<Map<String, String>> listStudentAccounts() {
        List<Student> students = studentDao.findAll();
        List<Map<String, String>> accounts = new java.util.ArrayList<>();
        for (Student student : students) {
            Map<String, String> item = new HashMap<>();
            item.put("accountId", student.getStudentId());
            item.put("displayName", student.getStudentId() + " " + student.getName());
            accounts.add(item);
        }
        return accounts;
    }

    /**
     * 获取所有教练账号列表（带姓名）
     * 
     * @return 包含账号ID和显示名称的Map列表
     */
    public List<Map<String, String>> listCoachAccounts() {
        List<Coach> coaches = coachDao.findAll();
        List<Map<String, String>> accounts = new java.util.ArrayList<>();
        for (Coach coach : coaches) {
            Map<String, String> item = new HashMap<>();
            item.put("accountId", coach.getCoachId());
            item.put("displayName", coach.getCoachId() + " " + coach.getName());
            accounts.add(item);
        }
        return accounts;
    }

    /**
     * 获取所有管理员账号列表
     * 
     * @return 包含账号ID和显示名称的Map列表
     */
    public List<Map<String, String>> listAdminAccounts() {
        List<User> allUsers = userDao.findAll();
        List<Map<String, String>> accounts = new java.util.ArrayList<>();
        for (User user : allUsers) {
            if ("ADMIN".equals(user.getRole())) {
                Map<String, String> item = new HashMap<>();
                item.put("accountId", user.getAccount());
                item.put("displayName", user.getAccount());
                accounts.add(item);
            }
        }
        return accounts;
    }

    /**
     * 根据账号类型获取可重置密码的账号列表
     * 
     * @param accountType 账号类型（STUDENT/COACH/ADMIN）
     * @return 包含账号ID和显示名称的Map列表
     */
    public List<Map<String, String>> listResettableAccounts(String accountType) {
        if ("STUDENT".equals(accountType)) {
            return listStudentAccounts();
        } else if ("COACH".equals(accountType)) {
            return listCoachAccounts();
        } else if ("ADMIN".equals(accountType)) {
            return listAdminAccounts();
        }
        return new java.util.ArrayList<>();
    }

    /**
     * 根据账号获取用户状态的中文显示文本。
     *
     * @param account 账号
     * @return 中文状态文本（已启用/已停用/待注册/未知）
     */
    public String getUserStatusTextByAccount(String account) {
        if (account == null || account.trim().isEmpty()) {
            return "未知";
        }
        
        try {
            User user = userDao.findByAccount(account.trim());
            if (user == null) {
                return "待注册";
            }
            
            String status = user.getStatus();
            if ("REGISTERED".equals(status)) {
                return "已启用";
            } else if ("DISABLED".equals(status)) {
                return "已停用";
            } else if ("UNREGISTERED".equals(status)) {
                return "待注册";
            } else {
                return "未知";
            }
        } catch (Exception e) {
            return "未知";
        }
    }
}
