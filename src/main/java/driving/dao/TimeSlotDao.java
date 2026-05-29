package driving.dao;

import driving.model.TimeSlot;
import driving.util.DBUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 练车时段数据访问层（MySQL）
 */
public class TimeSlotDao {

    /**
     * 新增时段
     *
     * @param timeSlot 时段对象
     * @return 影响行数
     */
    public int add(TimeSlot timeSlot) {
        String sql = "INSERT INTO time_slots (time_slot_id, slot_date, weekday, start_time, end_time, status) VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, timeSlot.getTimeSlotId());
            ps.setString(2, timeSlot.getSlotDate());
            ps.setString(3, timeSlot.getWeekday());
            ps.setString(4, timeSlot.getStartTime());
            ps.setString(5, timeSlot.getEndTime());
            ps.setString(6, timeSlot.getStatus());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("新增时段失败", e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 根据时段编号查询时段
     *
     * @param timeSlotId 时段编号
     * @return 时段对象，不存在返回 null
     */
    public TimeSlot findById(String timeSlotId) {
        String sql = "SELECT time_slot_id, slot_date, weekday, start_time, end_time, status FROM time_slots WHERE time_slot_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, timeSlotId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("根据编号查询时段失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 查询所有时段
     *
     * @return 时段列表
     */
    public List<TimeSlot> findAll() {
        String sql = "SELECT time_slot_id, slot_date, weekday, start_time, end_time, status FROM time_slots ORDER BY slot_date, start_time";
        List<TimeSlot> slots = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                slots.add(mapRow(rs));
            }
            return slots;
        } catch (SQLException e) {
            throw new RuntimeException("查询所有时段失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 查询所有启用的时段
     *
     * @return 启用的时段列表
     */
    public List<TimeSlot> findActive() {
        String sql = "SELECT time_slot_id, slot_date, weekday, start_time, end_time, status FROM time_slots WHERE status = 'ACTIVE' ORDER BY slot_date, start_time";
        List<TimeSlot> slots = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                slots.add(mapRow(rs));
            }
            return slots;
        } catch (SQLException e) {
            throw new RuntimeException("查询启用时段失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 更新时段信息
     *
     * @param timeSlot 时段对象
     * @return 影响行数
     */
    public int update(TimeSlot timeSlot) {
        String sql = "UPDATE time_slots SET slot_date = ?, weekday = ?, start_time = ?, end_time = ?, status = ? WHERE time_slot_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, timeSlot.getSlotDate());
            ps.setString(2, timeSlot.getWeekday());
            ps.setString(3, timeSlot.getStartTime());
            ps.setString(4, timeSlot.getEndTime());
            ps.setString(5, timeSlot.getStatus());
            ps.setString(6, timeSlot.getTimeSlotId());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新时段失败", e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 更新时段状态
     *
     * @param timeSlotId 时段编号
     * @param status     状态
     * @return 影响行数
     */
    public int updateStatus(String timeSlotId, String status) {
        String sql = "UPDATE time_slots SET status = ? WHERE time_slot_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setString(2, timeSlotId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新时段状态失败", e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 根据时段编号删除时段
     *
     * @param timeSlotId 时段编号
     * @return 影响行数
     */
    public int deleteById(String timeSlotId) {
        String sql = "DELETE FROM time_slots WHERE time_slot_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, timeSlotId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("删除时段失败", e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    private TimeSlot mapRow(ResultSet rs) throws SQLException {
        TimeSlot slot = new TimeSlot();
        slot.setTimeSlotId(rs.getString("time_slot_id"));
        slot.setSlotDate(rs.getString("slot_date"));
        slot.setWeekday(rs.getString("weekday"));
        slot.setStartTime(rs.getString("start_time"));
        slot.setEndTime(rs.getString("end_time"));
        slot.setStatus(rs.getString("status"));
        return slot;
    }
}