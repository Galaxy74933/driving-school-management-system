package driving.service;

import driving.dao.BookingDao;
import driving.dao.CoachDao;
import driving.dao.HourRecordDao;
import driving.dao.StudentDao;
import driving.dao.TimeSlotDao;
import driving.enums.BookingStatus;
import driving.enums.PracticeType;
import driving.exception.BusinessException;
import driving.model.Booking;
import driving.model.Coach;
import driving.model.HourRecord;
import driving.model.Student;
import driving.model.TimeSlot;
import driving.strategy.HourCalculateStrategy;
import driving.strategy.HourStrategyFactory;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.util.List;

/**
 * 教练服务类
 * 处理教练相关的业务逻辑。
 */
public class CoachService {
    private final CoachDao coachDao = new CoachDao();
    private final BookingDao bookingDao = new BookingDao();
    private final StudentDao studentDao = new StudentDao();
    private final TimeSlotDao timeSlotDao = new TimeSlotDao();
    private final HourRecordDao hourRecordDao = new HourRecordDao();

    /**
     * 获取所有教练列表。
     *
     * @return 教练列表
     */
    public List<Coach> listAllCoaches() {
        return coachDao.findAll();
    }

    /**
     * 根据教练编号获取教练信息。
     *
     * @param coachId 教练编号
     * @return 教练对象
     */
    public Coach getCoachById(String coachId) {
        return coachDao.findById(coachId);
    }

    /**
     * 获取教练的所有预约
     *
     * @param coachId 教练编号
     * @return 预约列表
     */
    public List<Booking> listBookingsForCoach(String coachId) {
        return bookingDao.findByCoachId(coachId);
    }

    /**
     * 教练审核通过预约
     *
     * @param coachId 教练编号
     * @param bookingId 预约编号
     * @return 更新后的预约对象
     */
    public Booking approveBookingByCoach(String coachId, String bookingId) {
        Connection conn = null;
        try {
            conn = driving.util.DBUtil.getConnection();
            conn.setAutoCommit(false);

            Booking booking = bookingDao.findById(conn, bookingId);
            if (booking == null) {
                throw new BusinessException("预约不存在");
            }

            // 校验预约属于当前教练
            if (!coachId.equals(booking.getCoachId())) {
                throw new BusinessException("只能审核自己的预约");
            }

            // 校验状态
            String currentStatus = booking.getStatus();
            if (!BookingStatus.PENDING.name().equals(currentStatus)) {
                if (BookingStatus.APPROVED.name().equals(currentStatus)) {
                    throw new BusinessException("该预约已通过审核");
                } else if (BookingStatus.COMPLETED.name().equals(currentStatus)) {
                    throw new BusinessException("该预约已完成");
                } else if (BookingStatus.CANCELLED.name().equals(currentStatus)) {
                    throw new BusinessException("该预约已取消");
                }
                throw new BusinessException("当前状态不允许审核通过");
            }

            // 更新状态
            booking.setStatus(BookingStatus.APPROVED.name());
            bookingDao.update(conn, booking);

            conn.commit();
            return booking;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (Exception ignored) {}
            }
            throw new BusinessException("审核预约失败：" + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ignored) {}
            }
        }
    }

    /**
     * 教练取消预约
     *
     * @param coachId 教练编号
     * @param bookingId 预约编号
     * @return 更新后的预约对象
     */
    public Booking cancelBookingByCoach(String coachId, String bookingId) {
        Connection conn = null;
        try {
            conn = driving.util.DBUtil.getConnection();
            conn.setAutoCommit(false);

            Booking booking = bookingDao.findById(conn, bookingId);
            if (booking == null) {
                throw new BusinessException("预约不存在");
            }

            // 校验预约属于当前教练
            if (!coachId.equals(booking.getCoachId())) {
                throw new BusinessException("只能取消自己的预约");
            }

            // 校验状态
            String currentStatus = booking.getStatus();
            if (BookingStatus.COMPLETED.name().equals(currentStatus)) {
                throw new BusinessException("已完成预约不能由教练取消，请联系管理员处理");
            }
            if (BookingStatus.CANCELLED.name().equals(currentStatus)) {
                throw new BusinessException("该预约已取消");
            }
            if (!BookingStatus.PENDING.name().equals(currentStatus) && 
                !BookingStatus.APPROVED.name().equals(currentStatus)) {
                throw new BusinessException("当前状态不允许取消");
            }

            // 更新状态
            booking.setStatus(BookingStatus.CANCELLED.name());
            bookingDao.update(conn, booking);

            conn.commit();
            return booking;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (Exception ignored) {}
            }
            throw new BusinessException("取消预约失败：" + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ignored) {}
            }
        }
    }

    /**
     * 教练完成预约并生成学时记录
     *
     * @param coachId 教练编号
     * @param bookingId 预约编号
     * @param practiceType 练车类型
     * @return 更新后的预约对象
     */
    public Booking completeBookingByCoach(String coachId, String bookingId, String practiceType) {
        Connection conn = null;
        try {
            conn = driving.util.DBUtil.getConnection();
            conn.setAutoCommit(false);

            Booking booking = bookingDao.findById(conn, bookingId);
            if (booking == null) {
                throw new BusinessException("预约不存在");
            }

            // 校验预约属于当前教练
            if (!coachId.equals(booking.getCoachId())) {
                throw new BusinessException("只能完成自己的预约");
            }

            // 校验状态
            String currentStatus = booking.getStatus();
            if (!BookingStatus.APPROVED.name().equals(currentStatus)) {
                if (BookingStatus.PENDING.name().equals(currentStatus)) {
                    throw new BusinessException("待审核预约请先审核通过");
                } else if (BookingStatus.CANCELLED.name().equals(currentStatus)) {
                    throw new BusinessException("已取消预约不能完成");
                } else if (BookingStatus.COMPLETED.name().equals(currentStatus)) {
                    throw new BusinessException("该预约已完成");
                }
                throw new BusinessException("当前状态不允许完成");
            }

            // 获取时段信息计算学时
            TimeSlot timeSlot = timeSlotDao.findById(booking.getTimeSlotId());
            if (timeSlot == null) {
                throw new BusinessException("时段信息不存在");
            }
            double originalHours = calculateHours(timeSlot.getStartTime(), timeSlot.getEndTime());

            // 获取科目（优先使用预约快照）
            String subject = booking.getApplySubject();
            if (subject == null || subject.trim().isEmpty()) {
                Student student = studentDao.findById(booking.getStudentId());
                if (student != null) {
                    subject = student.getCurrentSubject();
                }
            }
            if (subject == null || subject.trim().isEmpty()) {
                throw new BusinessException("科目信息缺失");
            }

            // 计算有效学时
            PracticeType practiceTypeEnum = PracticeType.valueOf(practiceType.toUpperCase());
            HourCalculateStrategy strategy = HourStrategyFactory.getStrategy(practiceTypeEnum);
            double rawEffectiveHours = strategy.calculate(originalHours);
            BigDecimal effectiveHours = BigDecimal.valueOf(rawEffectiveHours)
                    .setScale(1, RoundingMode.HALF_UP);

            // 创建学时记录
            HourRecord hourRecord = new HourRecord();
            hourRecord.setRecordId("H" + System.currentTimeMillis());
            hourRecord.setStudentId(booking.getStudentId());
            hourRecord.setCoachId(coachId);
            hourRecord.setBookingId(bookingId);
            hourRecord.setPracticeDate(booking.getBookingDate());
            hourRecord.setOriginalHours(originalHours);
            hourRecord.setEffectiveHours(effectiveHours.doubleValue());
            hourRecord.setSubject(subject);
            hourRecord.setRecordTime(String.valueOf(System.currentTimeMillis()));
            hourRecordDao.add(hourRecord);

            // 更新学员累计学时
            Student student = studentDao.findById(booking.getStudentId());
            if (student != null) {
                double currentTotal = student.getTotalEffectiveHours() != null ? student.getTotalEffectiveHours() : 0.0;
                BigDecimal newTotal = BigDecimal.valueOf(currentTotal)
                        .add(effectiveHours)
                        .setScale(1, RoundingMode.HALF_UP);
                student.setTotalEffectiveHours(newTotal.doubleValue());
                
                int currentCount = student.getTotalPracticeCount() != null ? student.getTotalPracticeCount() : 0;
                student.setTotalPracticeCount(currentCount + 1);
                
                studentDao.update(conn, student);
            }

            // 更新预约状态
            booking.setStatus(BookingStatus.COMPLETED.name());
            bookingDao.update(conn, booking);

            conn.commit();
            return booking;
        } catch (BusinessException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new BusinessException("无效的练车类型：" + practiceType);
        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (Exception ignored) {}
            }
            throw new BusinessException("完成预约失败：" + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (Exception ignored) {}
            }
        }
    }

    /**
     * 根据开始时间和结束时间计算学时
     *
     * @param startTime 开始时间（格式：HH:mm）
     * @param endTime 结束时间（格式：HH:mm）
     * @return 学时数
     */
    public double calculateHours(String startTime, String endTime) {
        try {
            String[] startParts = startTime.split(":");
            String[] endParts = endTime.split(":");
            int startHour = Integer.parseInt(startParts[0]);
            int startMinute = Integer.parseInt(startParts[1]);
            int endHour = Integer.parseInt(endParts[0]);
            int endMinute = Integer.parseInt(endParts[1]);

            int totalMinutes = (endHour * 60 + endMinute) - (startHour * 60 + startMinute);
            return totalMinutes / 60.0;
        } catch (Exception e) {
            throw new BusinessException("时间格式解析失败：" + e.getMessage());
        }
    }

}