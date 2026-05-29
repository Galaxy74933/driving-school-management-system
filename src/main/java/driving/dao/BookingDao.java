package driving.dao;

import driving.model.Booking;
import driving.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 预约数据访问层（MySQL）
 */
public class BookingDao {

    /**
     * 新增预约
     *
     * @param booking 预约对象
     * @return 影响行数
     */
    public int add(Booking booking) {
        String sql = "INSERT INTO bookings (booking_id, student_id, coach_id, booking_date, time_slot_id, "
                + "arrangement_type, status, apply_car_type, apply_subject, "
                + "is_night_practice, is_holiday_practice, is_simulation_exam) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            fillPreparedStatement(ps, booking);
            return ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("新增预约失败：" + e.getMessage(), e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 根据预约编号查询
     *
     * @param bookingId 预约编号
     * @return 预约对象，不存在返回 null
     */
    public Booking findById(String bookingId) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return findById(conn, bookingId);
        } finally {
            DBUtil.close(conn, null, null);
        }
    }

    public Booking findById(Connection conn, String bookingId) {
        String sql = "SELECT booking_id, student_id, coach_id, booking_date, time_slot_id, arrangement_type, status, "
                + "apply_car_type, apply_subject, "
                + "is_night_practice, is_holiday_practice, is_simulation_exam FROM bookings WHERE booking_id = ?";
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, bookingId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("根据编号查询预约失败", e);
        } finally {
            DBUtil.close(null, ps, rs);
        }
    }

    /**
     * 更新预约
     *
     * @param booking 预约对象
     * @return 影响行数
     */
    public int update(Booking booking) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return update(conn, booking);
        } finally {
            DBUtil.close(conn, null, null);
        }
    }

    public int update(Connection conn, Booking booking) {
        String sql = "UPDATE bookings SET student_id = ?, coach_id = ?, booking_date = ?, time_slot_id = ?, "
                + "arrangement_type = ?, status = ?, apply_car_type = ?, apply_subject = ?, "
                + "is_night_practice = ?, is_holiday_practice = ?, is_simulation_exam = ? WHERE booking_id = ?";
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, booking.getStudentId());
            ps.setString(2, booking.getCoachId());
            ps.setString(3, booking.getBookingDate());
            ps.setString(4, booking.getTimeSlotId());
            ps.setString(5, booking.getArrangementType());
            ps.setString(6, booking.getStatus());
            ps.setString(7, booking.getApplyCarType());
            ps.setString(8, booking.getApplySubject());
            setBooleanOrNull(ps, 9, booking.getIsNightPractice());
            setBooleanOrNull(ps, 10, booking.getIsHolidayPractice());
            setBooleanOrNull(ps, 11, booking.getIsSimulationExam());
            ps.setString(12, booking.getBookingId());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新预约失败", e);
        } finally {
            DBUtil.close(null, ps, null);
        }
    }

    /**
     * 根据预约编号删除
     *
     * @param bookingId 预约编号
     * @return 影响行数
     */
    public int deleteById(String bookingId) {
        String sql = "DELETE FROM bookings WHERE booking_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, bookingId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("删除预约失败", e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 查询所有预约
     *
     * @return 预约列表
     */
    public List<Booking> findAll() {
        String sql = "SELECT booking_id, student_id, coach_id, booking_date, time_slot_id, arrangement_type, status, "
                + "apply_car_type, apply_subject, "
                + "is_night_practice, is_holiday_practice, is_simulation_exam FROM bookings";
        List<Booking> bookings = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                bookings.add(mapRow(rs));
            }
            return bookings;
        } catch (SQLException e) {
            throw new RuntimeException("查询所有预约失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 根据学员编号查询预约
     *
     * @param studentId 学员编号
     * @return 预约列表
     */
    public List<Booking> findByStudentId(String studentId) {
        String sql = "SELECT booking_id, student_id, coach_id, booking_date, time_slot_id, arrangement_type, status, "
                + "apply_car_type, apply_subject, "
                + "is_night_practice, is_holiday_practice, is_simulation_exam FROM bookings WHERE student_id = ?";
        List<Booking> bookings = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, studentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                bookings.add(mapRow(rs));
            }
            return bookings;
        } catch (SQLException e) {
            throw new RuntimeException("根据学员编号查询预约失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 根据教练编号查询预约
     *
     * @param coachId 教练编号
     * @return 预约列表
     */
    public List<Booking> findByCoachId(String coachId) {
        String sql = "SELECT booking_id, student_id, coach_id, booking_date, time_slot_id, arrangement_type, status, "
                + "apply_car_type, apply_subject, "
                + "is_night_practice, is_holiday_practice, is_simulation_exam FROM bookings WHERE coach_id = ?";
        List<Booking> bookings = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, coachId);
            rs = ps.executeQuery();
            while (rs.next()) {
                bookings.add(mapRow(rs));
            }
            return bookings;
        } catch (SQLException e) {
            throw new RuntimeException("根据教练编号查询预约失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 统计某平台时段下待审核或已通过的预约数量
     *
     * @param timeSlotId 时段编号
     * @return 预约数量
     */
    public int countActiveBookingsByTimeSlot(String timeSlotId) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE time_slot_id = ? AND status IN ('PENDING', 'APPROVED')";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, timeSlotId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("统计时段预约数量失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 统计某教练某时段下待审核或已通过的预约数量
     *
     * @param coachId 教练编号
     * @param timeSlotId 时段编号
     * @return 预约数量
     */
    public int countActiveBookingsByCoachAndTimeSlot(String coachId, String timeSlotId) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE coach_id = ? AND time_slot_id = ? AND status IN ('PENDING', 'APPROVED')";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, coachId);
            ps.setString(2, timeSlotId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("统计教练时段预约数量失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    private void fillPreparedStatement(PreparedStatement ps, Booking booking) throws SQLException {
        ps.setString(1, booking.getBookingId());
        ps.setString(2, booking.getStudentId());
        ps.setString(3, booking.getCoachId());
        ps.setString(4, booking.getBookingDate());
        ps.setString(5, booking.getTimeSlotId());
        ps.setString(6, booking.getArrangementType());
        ps.setString(7, booking.getStatus());
        ps.setString(8, booking.getApplyCarType());
        ps.setString(9, booking.getApplySubject());
        setBooleanOrNull(ps, 10, booking.getIsNightPractice());
        setBooleanOrNull(ps, 11, booking.getIsHolidayPractice());
        setBooleanOrNull(ps, 12, booking.getIsSimulationExam());
    }

    private void setBooleanOrNull(PreparedStatement ps, int index, Boolean value) throws SQLException {
        ps.setBoolean(index, value != null && value);
    }

    private Booking mapRow(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        booking.setBookingId(rs.getString("booking_id"));
        booking.setStudentId(rs.getString("student_id"));
        booking.setCoachId(rs.getString("coach_id"));
        booking.setBookingDate(rs.getString("booking_date"));
        booking.setTimeSlotId(rs.getString("time_slot_id"));
        booking.setArrangementType(rs.getString("arrangement_type"));
        booking.setStatus(rs.getString("status"));
        booking.setApplyCarType(rs.getString("apply_car_type"));
        booking.setApplySubject(rs.getString("apply_subject"));

        boolean night = rs.getBoolean("is_night_practice");
        booking.setIsNightPractice(rs.wasNull() ? null : night);

        boolean holiday = rs.getBoolean("is_holiday_practice");
        booking.setIsHolidayPractice(rs.wasNull() ? null : holiday);

        boolean simulation = rs.getBoolean("is_simulation_exam");
        booking.setIsSimulationExam(rs.wasNull() ? null : simulation);
        return booking;
    }

    /**
     * 根据时段编号统计预约数量
     *
     * @param timeSlotId 时段编号
     * @return 预约数量
     */
    public int countByTimeSlotId(String timeSlotId) {
        String sql = "SELECT COUNT(*) FROM bookings WHERE time_slot_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, timeSlotId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("统计时段预约数量失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }
}
