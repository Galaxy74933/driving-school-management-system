package driving.dao;

import driving.model.HourRecord;
import driving.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 学时记录数据访问层（MySQL）
 */
public class HourRecordDao {

    /**
     * 新增学时记录
     *
     * @param hourRecord 学时记录对象
     * @return 影响行数
     */
    public int add(HourRecord hourRecord) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return add(conn, hourRecord);
        } finally {
            DBUtil.close(conn, null, null);
        }
    }

    public int add(Connection conn, HourRecord hourRecord) {
        String sql = "INSERT INTO hour_records (record_id, student_id, booking_id, practice_date, original_hours, effective_hours, "
                + "subject, coach_id, record_time) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        PreparedStatement ps = null;
        try {
            validateHours(hourRecord);
            ps = conn.prepareStatement(sql);
            ps.setString(1, hourRecord.getRecordId());
            ps.setString(2, hourRecord.getStudentId());
            ps.setString(3, hourRecord.getBookingId());
            ps.setString(4, hourRecord.getPracticeDate());
            ps.setDouble(5, hourRecord.getOriginalHours());
            ps.setDouble(6, hourRecord.getEffectiveHours());
            ps.setString(7, hourRecord.getSubject());
            ps.setString(8, hourRecord.getCoachId());
            ps.setString(9, hourRecord.getRecordTime());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("新增学时记录失败", e);
        } finally {
            DBUtil.close(null, ps, null);
        }
    }

    /**
     * 根据记录编号查询
     *
     * @param recordId 记录编号
     * @return 学时记录对象，不存在返回 null
     */
    public HourRecord findById(String recordId) {
        String sql = "SELECT record_id, student_id, booking_id, practice_date, original_hours, effective_hours, subject, coach_id, "
                + "record_time FROM hour_records WHERE record_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, recordId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("根据编号查询学时记录失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 更新学时记录
     *
     * @param hourRecord 学时记录对象
     * @return 影响行数
     */
    public int update(HourRecord hourRecord) {
        String sql = "UPDATE hour_records SET student_id = ?, booking_id = ?, practice_date = ?, original_hours = ?, effective_hours = ?, "
                + "subject = ?, coach_id = ?, record_time = ? WHERE record_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            validateHours(hourRecord);
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, hourRecord.getStudentId());
            ps.setString(2, hourRecord.getBookingId());
            ps.setString(3, hourRecord.getPracticeDate());
            ps.setDouble(4, hourRecord.getOriginalHours());
            ps.setDouble(5, hourRecord.getEffectiveHours());
            ps.setString(6, hourRecord.getSubject());
            ps.setString(7, hourRecord.getCoachId());
            ps.setString(8, hourRecord.getRecordTime());
            ps.setString(9, hourRecord.getRecordId());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新学时记录失败", e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 根据记录编号删除
     *
     * @param recordId 记录编号
     * @return 影响行数
     */
    public int deleteById(String recordId) {
        String sql = "DELETE FROM hour_records WHERE record_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, recordId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("删除学时记录失败", e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 查询所有学时记录
     *
     * @return 学时记录列表
     */
    public List<HourRecord> findAll() {
        String sql = "SELECT record_id, student_id, booking_id, practice_date, original_hours, effective_hours, subject, coach_id, "
                + "record_time FROM hour_records";
        List<HourRecord> hourRecords = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                hourRecords.add(mapRow(rs));
            }
            return hourRecords;
        } catch (SQLException e) {
            throw new RuntimeException("查询所有学时记录失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 根据学员编号查询学时记录
     *
     * @param studentId 学员编号
     * @return 学时记录列表
     */
    public List<HourRecord> findByStudentId(String studentId) {
        String sql = "SELECT record_id, student_id, booking_id, practice_date, original_hours, effective_hours, subject, coach_id, "
                + "record_time FROM hour_records WHERE student_id = ?";
        List<HourRecord> hourRecords = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, studentId);
            rs = ps.executeQuery();
            while (rs.next()) {
                hourRecords.add(mapRow(rs));
            }
            return hourRecords;
        } catch (SQLException e) {
            throw new RuntimeException("根据学员编号查询学时记录失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 根据教练编号查询学时记录
     *
     * @param coachId 教练编号
     * @return 学时记录列表
     */
    public List<HourRecord> findByCoachId(String coachId) {
        String sql = "SELECT record_id, student_id, booking_id, practice_date, original_hours, effective_hours, subject, coach_id, "
                + "record_time FROM hour_records WHERE coach_id = ?";
        List<HourRecord> hourRecords = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, coachId);
            rs = ps.executeQuery();
            while (rs.next()) {
                hourRecords.add(mapRow(rs));
            }
            return hourRecords;
        } catch (SQLException e) {
            throw new RuntimeException("根据教练编号查询学时记录失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 根据预约编号查询学时记录
     *
     * @param bookingId 预约编号
     * @return 学时记录对象，不存在返回 null
     */
    public HourRecord findByBookingId(String bookingId) {
        String sql = "SELECT record_id, student_id, booking_id, practice_date, original_hours, effective_hours, subject, coach_id, "
                + "record_time FROM hour_records WHERE booking_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, bookingId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("根据预约编号查询学时记录失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 根据预约编号删除学时记录
     *
     * @param bookingId 预约编号
     * @return 影响行数
     */
    public int deleteByBookingId(String bookingId) {
        String sql = "DELETE FROM hour_records WHERE booking_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, bookingId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("根据预约编号删除学时记录失败", e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    private HourRecord mapRow(ResultSet rs) throws SQLException {
        HourRecord hourRecord = new HourRecord();
        hourRecord.setRecordId(rs.getString("record_id"));
        hourRecord.setStudentId(rs.getString("student_id"));
        hourRecord.setBookingId(rs.getString("booking_id"));
        hourRecord.setPracticeDate(rs.getString("practice_date"));

        double originalHours = rs.getDouble("original_hours");
        if (rs.wasNull()) {
            hourRecord.setOriginalHours(null);
        } else {
            hourRecord.setOriginalHours(originalHours);
        }

        double effectiveHours = rs.getDouble("effective_hours");
        if (rs.wasNull()) {
            hourRecord.setEffectiveHours(null);
        } else {
            hourRecord.setEffectiveHours(effectiveHours);
        }

        hourRecord.setSubject(rs.getString("subject"));
        hourRecord.setCoachId(rs.getString("coach_id"));
        hourRecord.setRecordTime(rs.getString("record_time"));
        return hourRecord;
    }

    private void validateHours(HourRecord hourRecord) {
        if (hourRecord.getOriginalHours() == null || hourRecord.getEffectiveHours() == null) {
            throw new RuntimeException("学时记录的原始学时和有效学时不能为空");
        }
    }
}
