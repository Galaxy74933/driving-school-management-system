package driving.dao;

import driving.model.Coach;
import driving.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 教练数据访问层（MySQL）
 */
public class CoachDao {

    /**
     * 新增教练
     *
     * @param coach 教练对象
     * @return 影响行数
     */
    public int add(Coach coach) {
        String sql = "INSERT INTO coaches (coach_id, user_id, name, teach_car_type, available_subjects, unavailable_time) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, coach.getCoachId());
            ps.setString(2, coach.getUserId());
            ps.setString(3, coach.getName());
            ps.setString(4, coach.getTeachCarType());
            ps.setString(5, coach.getAvailableSubjects());
            ps.setString(6, coach.getUnavailableTime());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("新增教练失败", e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 根据教练编号查询
     *
     * @param coachId 教练编号
     * @return 教练对象，不存在返回 null
     */
    public Coach findById(String coachId) {
        String sql = "SELECT coach_id, user_id, name, teach_car_type, available_subjects, unavailable_time "
                + "FROM coaches WHERE coach_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, coachId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("根据编号查询教练失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 更新教练
     *
     * @param coach 教练对象
     * @return 影响行数
     */
    public int update(Coach coach) {
        String sql = "UPDATE coaches SET user_id = ?, name = ?, teach_car_type = ?, available_subjects = ?, "
                + "unavailable_time = ? WHERE coach_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, coach.getUserId());
            ps.setString(2, coach.getName());
            ps.setString(3, coach.getTeachCarType());
            ps.setString(4, coach.getAvailableSubjects());
            ps.setString(5, coach.getUnavailableTime());
            ps.setString(6, coach.getCoachId());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新教练失败", e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 根据教练编号删除
     *
     * @param coachId 教练编号
     * @return 影响行数
     */
    public int deleteById(String coachId) {
        String sql = "DELETE FROM coaches WHERE coach_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, coachId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("删除教练失败", e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 查询所有教练
     *
     * @return 教练列表
     */
    public List<Coach> findAll() {
        String sql = "SELECT coach_id, user_id, name, teach_car_type, available_subjects, unavailable_time FROM coaches";
        List<Coach> coaches = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                coaches.add(mapRow(rs));
            }
            return coaches;
        } catch (SQLException e) {
            throw new RuntimeException("查询所有教练失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    private Coach mapRow(ResultSet rs) throws SQLException {
        Coach coach = new Coach();
        coach.setCoachId(rs.getString("coach_id"));
        coach.setUserId(rs.getString("user_id"));
        coach.setName(rs.getString("name"));
        coach.setTeachCarType(rs.getString("teach_car_type"));
        coach.setAvailableSubjects(rs.getString("available_subjects"));
        coach.setUnavailableTime(rs.getString("unavailable_time"));
        return coach;
    }
}
