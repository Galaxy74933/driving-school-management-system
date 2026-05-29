package driving.dao;

import driving.model.CoachTimeSlot;
import driving.model.TimeSlot;
import driving.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 教练可选时段关联数据访问类
 */
public class CoachTimeSlotDao {

    public int add(CoachTimeSlot coachTimeSlot) {
        String sql = "INSERT INTO coach_time_slots (coach_id, time_slot_id, status) VALUES (?, ?, ?)";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, coachTimeSlot.getCoachId());
            pstmt.setString(2, coachTimeSlot.getTimeSlotId());
            pstmt.setString(3, coachTimeSlot.getStatus());
            int affected = pstmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        coachTimeSlot.setId(rs.getInt(1));
                    }
                }
            }
            return affected;
        } catch (SQLException e) {
            throw new RuntimeException("数据库错误", e);
        }
    }

    public CoachTimeSlot findByCoachAndTimeSlot(String coachId, String timeSlotId) {
        String sql = "SELECT * FROM coach_time_slots WHERE coach_id = ? AND time_slot_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, coachId);
            pstmt.setString(2, timeSlotId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return extractFromResultSet(rs);
                }
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("数据库错误", e);
        }
    }

    public int updateStatus(String coachId, String timeSlotId, String status) {
        String sql = "UPDATE coach_time_slots SET status = ? WHERE coach_id = ? AND time_slot_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setString(2, coachId);
            pstmt.setString(3, timeSlotId);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("数据库错误", e);
        }
    }

    public List<CoachTimeSlot> findByCoachId(String coachId) {
        String sql = "SELECT * FROM coach_time_slots WHERE coach_id = ?";
        List<CoachTimeSlot> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, coachId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(extractFromResultSet(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("数据库错误", e);
        }
    }

    public List<CoachTimeSlot> findAvailableByCoachId(String coachId) {
        String sql = "SELECT * FROM coach_time_slots WHERE coach_id = ? AND status = 'AVAILABLE'";
        List<CoachTimeSlot> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, coachId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    list.add(extractFromResultSet(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("数据库错误", e);
        }
    }

    public List<TimeSlot> findAvailableTimeSlotsByCoachId(String coachId) {
        String sql = "SELECT ts.* FROM time_slots ts " +
                     "INNER JOIN coach_time_slots cts ON ts.time_slot_id = cts.time_slot_id " +
                     "WHERE cts.coach_id = ? AND cts.status = 'AVAILABLE' " +
                     "AND ts.status = 'ACTIVE' " +
                     "ORDER BY ts.time_slot_id";
        List<TimeSlot> list = new ArrayList<>();
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, coachId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    TimeSlot slot = new TimeSlot();
                    slot.setTimeSlotId(rs.getString("time_slot_id"));
                    slot.setSlotDate(rs.getString("slot_date"));
                    slot.setStartTime(rs.getString("start_time"));
                    slot.setEndTime(rs.getString("end_time"));
                    slot.setWeekday(rs.getString("weekday"));
                    slot.setStatus(rs.getString("status"));
                    list.add(slot);
                }
            }
            return list;
        } catch (SQLException e) {
            throw new RuntimeException("数据库错误", e);
        }
    }

    /**
     * 根据时段编号统计教练可用时段关联数量
     *
     * @param timeSlotId 时段编号
     * @return 关联数量
     */
    public int countByTimeSlotId(String timeSlotId) {
        String sql = "SELECT COUNT(*) FROM coach_time_slots WHERE time_slot_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, timeSlotId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("数据库错误", e);
        }
    }

    /**
     * 根据时段编号删除教练可用时段关联
     *
     * @param timeSlotId 时段编号
     * @return 影响行数
     */
    public int deleteByTimeSlotId(String timeSlotId) {
        String sql = "DELETE FROM coach_time_slots WHERE time_slot_id = ?";
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, timeSlotId);
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("数据库错误", e);
        }
    }

    private CoachTimeSlot extractFromResultSet(ResultSet rs) throws SQLException {
        CoachTimeSlot cts = new CoachTimeSlot();
        cts.setId(rs.getInt("id"));
        cts.setCoachId(rs.getString("coach_id"));
        cts.setTimeSlotId(rs.getString("time_slot_id"));
        cts.setStatus(rs.getString("status"));
        cts.setCreateTime(rs.getTimestamp("create_time"));
        cts.setUpdateTime(rs.getTimestamp("update_time"));
        return cts;
    }
}