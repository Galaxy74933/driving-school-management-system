package driving.service;

import driving.dao.BookingDao;
import driving.dao.HourRecordDao;
import driving.dao.StudentDao;
import driving.enums.BookingStatus;
import driving.enums.PracticeType;
import driving.exception.BusinessException;
import driving.model.Booking;
import driving.model.HourRecord;
import driving.model.Student;
import driving.strategy.HourCalculateStrategy;
import driving.strategy.HourStrategyFactory;
import driving.util.DBUtil;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * 学时记录服务类
 * 处理学时记录相关的业务逻辑。
 */
public class HourRecordService {
    private final BookingDao bookingDao = new BookingDao();
    private final HourRecordDao hourRecordDao = new HourRecordDao();
    private final StudentDao studentDao = new StudentDao();

    /**
     * 录入学时记录。
     *
     * @param bookingId 预约编号
     * @param originalHours 原始练车时长（小时）
     * @param subject 练车科目
     * @param practiceType 练车类型
     * @return 创建的学时记录对象
     */
    public HourRecord addHourRecord(String bookingId, double originalHours, String subject, PracticeType practiceType) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            conn.setAutoCommit(false);

            Booking booking = bookingDao.findById(conn, bookingId);
            if (booking == null) {
                throw new BusinessException("预约不存在");
            }
            if (!BookingStatus.APPROVED.name().equals(booking.getStatus())) {
                throw new BusinessException("只能为已通过的预约录入学时");
            }
            if (originalHours <= 0) {
                throw new BusinessException("学时必须大于0");
            }

            HourCalculateStrategy strategy = HourStrategyFactory.getStrategy(practiceType);
            double rawEffectiveHours = strategy.calculate(originalHours);
            // 使用 BigDecimal 处理精度，保留1位小数
            BigDecimal effectiveHours = BigDecimal.valueOf(rawEffectiveHours)
                    .setScale(1, RoundingMode.HALF_UP);
            
            HourRecord hourRecord = new HourRecord();
            hourRecord.setRecordId("H" + System.currentTimeMillis());
            hourRecord.setStudentId(booking.getStudentId());
            hourRecord.setBookingId(bookingId);
            hourRecord.setPracticeDate(booking.getBookingDate());
            hourRecord.setOriginalHours(originalHours);
            hourRecord.setEffectiveHours(effectiveHours.doubleValue());
            hourRecord.setSubject(subject);
            hourRecord.setCoachId(booking.getCoachId());
            hourRecord.setRecordTime(String.valueOf(System.currentTimeMillis()));
            hourRecordDao.add(conn, hourRecord);

            Student student = studentDao.findById(conn, booking.getStudentId());
            if (student != null) {
                double currentTotal = student.getTotalEffectiveHours() != null ? student.getTotalEffectiveHours() : 0.0;
                // 使用 BigDecimal 处理累计学时，保留1位小数
                BigDecimal newTotal = BigDecimal.valueOf(currentTotal)
                        .add(effectiveHours)
                        .setScale(1, RoundingMode.HALF_UP);
                student.setTotalEffectiveHours(newTotal.doubleValue());
                int currentCount = student.getTotalPracticeCount() != null ? student.getTotalPracticeCount() : 0;
                student.setTotalPracticeCount(currentCount + 1);
                studentDao.update(conn, student);
            }

            booking.setStatus(BookingStatus.COMPLETED.name());
            bookingDao.update(conn, booking);

            conn.commit();
            return hourRecord;
        } catch (BusinessException e) {
            rollbackQuietly(conn);
            throw e;
        } catch (Exception e) {
            rollbackQuietly(conn);
            throw new RuntimeException("录入学时失败", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    throw new RuntimeException("关闭数据库连接失败", e);
                }
            }
        }
    }

    private void rollbackQuietly(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
            }
        }
    }
}
