package driving.service;

import driving.dao.BookingDao;
import driving.dao.CoachDao;
import driving.dao.StudentDao;
import driving.enums.ArrangementType;
import driving.enums.BookingStatus;
import driving.exception.BusinessException;
import driving.model.Booking;
import driving.model.Coach;
import driving.model.Student;
import driving.model.TimeSlot;
import java.util.List;

/**
 * 预约服务类
 * 处理练车预约相关的业务逻辑。
 */
public class BookingService {
    private final BookingDao bookingDao = new BookingDao();
    private final StudentDao studentDao = new StudentDao();
    private final CoachDao coachDao = new CoachDao();
    private final TimeSlotService timeSlotService = new TimeSlotService();
    private final CoachTimeSlotService coachTimeSlotService = new CoachTimeSlotService();
    
    /**
     * 判断字符串中是否包含指定项（支持逗号、中文逗号分隔）
     *
     * @param source 源字符串
     * @param target 目标项
     * @return true 如果包含
     */
    private boolean containsItem(String source, String target) {
        if (source == null || target == null) {
            return false;
        }
        String normalized = source.replace("，", ",");
        for (String item : normalized.split(",")) {
            if (target.trim().equals(item.trim())) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 判断教练是否能教授指定车型
     *
     * @param coach 教练对象
     * @param targetCarType 目标车型
     * @return true 如果教练能教授该车型
     */
    public boolean canCoachTeachCarType(Coach coach, String targetCarType) {
        if (coach == null || targetCarType == null || targetCarType.trim().isEmpty()) {
            return false;
        }
        String teachCarType = coach.getTeachCarType();
        if (teachCarType == null || teachCarType.trim().isEmpty()) {
            return false;
        }
        return containsItem(teachCarType, targetCarType);
    }
    
    /**
     * 判断教练是否能教授指定科目
     *
     * @param coach 教练对象
     * @param subject 科目名称
     * @return true 如果教练能教授该科目
     */
    public boolean canCoachTeachSubject(Coach coach, String subject) {
        if (coach == null || subject == null || subject.trim().isEmpty()) {
            return false;
        }
        String availableSubjects = coach.getAvailableSubjects();
        if (availableSubjects == null || availableSubjects.trim().isEmpty()) {
            return false;
        }
        return containsItem(availableSubjects, subject);
    }
    
    /**
     * 校验教练是否能教授学员（车型和科目）
     *
     * @param studentId 学员编号
     * @param coachId 教练编号
     * @throws BusinessException 如果教练不能教授该学员
     */
    public void validateCoachCanTeachStudent(String studentId, String coachId) {
        Student student = studentDao.findById(studentId);
        if (student == null) {
            throw new BusinessException("学员不存在");
        }
        
        Coach coach = coachDao.findById(coachId);
        if (coach == null) {
            throw new BusinessException("教练不存在");
        }
        
        // 校验车型匹配
        String targetCarType = student.getTargetCarType();
        if (targetCarType == null || targetCarType.trim().isEmpty()) {
            throw new BusinessException("学员目标车型未设置");
        }
        
        if (!canCoachTeachCarType(coach, targetCarType)) {
            throw new BusinessException("该教练不能教授该学员目标车型");
        }
        
        // 校验科目匹配
        String currentSubject = student.getCurrentSubject();
        if (currentSubject == null || currentSubject.trim().isEmpty()) {
            throw new BusinessException("学员当前科目未设置");
        }
        
        if (!canCoachTeachSubject(coach, currentSubject)) {
            throw new BusinessException("该教练不能教授该学员当前科目");
        }
    }
    
    /**
     * 校验教练是否能教授学员当前科目（仅科目校验）
     *
     * @param studentId 学员编号
     * @param coachId 教练编号
     * @throws BusinessException 如果教练不能教授该学员当前科目
     */
    public void validateCoachCanTeachStudentSubject(String studentId, String coachId) {
        Student student = studentDao.findById(studentId);
        if (student == null) {
            throw new BusinessException("学员不存在");
        }
        
        Coach coach = coachDao.findById(coachId);
        if (coach == null) {
            throw new BusinessException("教练不存在");
        }
        
        String studentSubject = student.getCurrentSubject();
        if (studentSubject == null || studentSubject.trim().isEmpty()) {
            throw new BusinessException("学员当前科目未设置");
        }
        
        if (!canCoachTeachSubject(coach, studentSubject)) {
            throw new BusinessException("该教练不能教授该学员当前科目");
        }
    }

    /**
     * 创建预约。
     *
     * @param studentId 学员编号
     * @param coachId 教练编号
     * @param bookingDate 预约日期
     * @param timeSlotId 时段ID
     * @return 创建的预约对象
     */
    public Booking createBooking(String studentId, String coachId, String bookingDate, String timeSlotId) {
        if (studentDao.findById(studentId) == null) {
            throw new BusinessException("学员不存在");
        }
        if (coachDao.findById(coachId) == null) {
            throw new BusinessException("教练不存在");
        }
        
        // 校验教练是否能教授学员（车型和科目）
        validateCoachCanTeachStudent(studentId, coachId);
        
        TimeSlot timeSlot = timeSlotService.getTimeSlotById(timeSlotId);
        if (timeSlot == null) {
            throw new BusinessException("时段不存在");
        }
        String actualBookingDate = timeSlot.getSlotDate();
        
        timeSlotService.validateTimeSlot(timeSlotId);
        coachTimeSlotService.validateCoachTimeSlot(coachId, timeSlotId);
        for (Booking booking : bookingDao.findAll()) {
            if (actualBookingDate.equals(booking.getBookingDate()) && timeSlotId.equals(booking.getTimeSlotId())) {
                if (studentId.equals(booking.getStudentId())) {
                    if (!BookingStatus.CANCELLED.name().equals(booking.getStatus())) {
                        throw new BusinessException("您在该时段已有预约");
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
        booking.setArrangementType(ArrangementType.APPLICATION.name());
        booking.setStatus(BookingStatus.PENDING.name());
        booking.setApplyCarType(student.getTargetCarType());
        booking.setApplySubject(student.getCurrentSubject());
        booking.setIsNightPractice(false);
        booking.setIsHolidayPractice(false);
        booking.setIsSimulationExam(false);
        bookingDao.add(booking);
        return booking;
    }

    /**
     * 教练审核预约通过。
     *
     * @param bookingId 预约编号
     * @param coachId 教练编号
     * @return 更新后的预约对象
     */
    public Booking approveBooking(String bookingId, String coachId) {
        Booking booking = bookingDao.findById(bookingId);
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }
        if (!coachId.equals(booking.getCoachId())) {
            throw new BusinessException("只能审核自己的预约");
        }
        if (!BookingStatus.PENDING.name().equals(booking.getStatus())) {
            throw new BusinessException("只能审核待审核状态的预约");
        }
        booking.setStatus(BookingStatus.APPROVED.name());
        bookingDao.update(booking);
        return booking;
    }

    /**
     * 教练拒绝预约（取消预约）。
     *
     * @param bookingId 预约编号
     * @param coachId 教练编号
     * @return 更新后的预约对象
     */
    public Booking rejectBooking(String bookingId, String coachId) {
        Booking booking = bookingDao.findById(bookingId);
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }
        if (!coachId.equals(booking.getCoachId())) {
            throw new BusinessException("只能操作自己的预约");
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
        return booking;
    }

    /**
     * 学员取消预约。
     *
     * @param bookingId 预约编号
     * @param studentId 学员编号
     * @return 更新后的预约对象
     */
    public Booking cancelBooking(String bookingId, String studentId) {
        Booking booking = bookingDao.findById(bookingId);
        if (booking == null) {
            throw new BusinessException("预约不存在");
        }
        if (!studentId.equals(booking.getStudentId())) {
            throw new BusinessException("只能取消自己的预约");
        }
        if (!ArrangementType.APPLICATION.name().equals(booking.getArrangementType())) {
            throw new BusinessException("管理员安排的预约不能由学员取消");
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
        return booking;
    }

    /**
     * 根据学员编号查询预约列表。
     *
     * @param studentId 学员编号
     * @return 该学员的所有预约
     */
    public List<Booking> listBookingsByStudentId(String studentId) {
        return bookingDao.findByStudentId(studentId);
    }

    /**
     * 查询学员可取消的预约列表。
     * 可取消的预约条件：
     * - 属于当前学员
     * - 状态为待审核(PENDING)或已通过(APPROVED)
     * - 预约类型为学员申请(APPLICATION)
     *
     * @param studentId 学员编号
     * @return 可取消的预约列表
     */
    public List<Booking> listCancelableBookingsByStudentId(String studentId) {
        List<Booking> allBookings = bookingDao.findByStudentId(studentId);
        return allBookings.stream()
                .filter(booking -> {
                    String status = booking.getStatus();
                    String arrangementType = booking.getArrangementType();
                    return (BookingStatus.PENDING.name().equals(status) || 
                            BookingStatus.APPROVED.name().equals(status))
                            && ArrangementType.APPLICATION.name().equals(arrangementType);
                })
                .toList();
    }

    /**
     * 根据教练编号查询预约列表。
     *
     * @param coachId 教练编号
     * @return 该教练的所有预约
     */
    public List<Booking> listBookingsByCoachId(String coachId) {
        return bookingDao.findByCoachId(coachId);
    }

    /**
     * 检查预约时段是否可用（用于审核通过或修改状态为已通过时）
     *
     * @param coachId 教练编号
     * @param timeSlotId 时段编号
     * @param bookingDate 预约日期
     * @param excludeBookingId 排除的预约ID（用于修改时排除自身）
     */
    public void validateBookingAvailable(String coachId, String timeSlotId, String bookingDate, String excludeBookingId) {
        // 检查平台时段是否启用
        TimeSlot slot = timeSlotService.listActiveTimeSlots().stream()
                .filter(t -> t.getTimeSlotId().equals(timeSlotId))
                .findFirst()
                .orElse(null);
        if (slot == null) {
            throw new BusinessException("平台时段未启用或不存在");
        }

        // 检查教练是否开放该时段
        boolean coachAvailable = coachTimeSlotService.listAvailableTimeSlotsByCoachId(coachId).stream()
                .anyMatch(t -> t.getTimeSlotId().equals(timeSlotId));
        if (!coachAvailable) {
            throw new BusinessException("该教练未开放此时段");
        }

        // 检查是否存在冲突预约（排除当前预约）
        for (Booking booking : bookingDao.findAll()) {
            if (excludeBookingId != null && excludeBookingId.equals(booking.getBookingId())) {
                continue;
            }
            if (bookingDate.equals(booking.getBookingDate()) && timeSlotId.equals(booking.getTimeSlotId())) {
                if (coachId.equals(booking.getCoachId())) {
                    if (!BookingStatus.CANCELLED.name().equals(booking.getStatus())) {
                        throw new BusinessException("该教练在该时段已有预约");
                    }
                }
            }
        }
    }

    /**
     * 统计某平台时段下待审核或已通过的预约数量
     *
     * @param timeSlotId 时段编号
     * @return 预约数量
     */
    public int countActiveBookingsByTimeSlot(String timeSlotId) {
        return bookingDao.countActiveBookingsByTimeSlot(timeSlotId);
    }

    /**
     * 统计某教练某时段下待审核或已通过的预约数量
     *
     * @param coachId 教练编号
     * @param timeSlotId 时段编号
     * @return 预约数量
     */
    public int countActiveBookingsByCoachAndTimeSlot(String coachId, String timeSlotId) {
        return bookingDao.countActiveBookingsByCoachAndTimeSlot(coachId, timeSlotId);
    }
}
