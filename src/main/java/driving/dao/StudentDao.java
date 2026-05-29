package driving.dao;

import driving.model.Student;
import driving.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 学员数据访问层（MySQL）
 */
public class StudentDao {

    /**
     * 新增学员
     *
     * @param student 学员对象
     * @return 影响行数
     */
    public int add(Student student) {
        String sql = "INSERT INTO students (student_id, user_id, name, current_car_type, target_car_type, "
                + "current_subject, total_effective_hours, study_status, total_practice_count, last_practice_time) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, student.getStudentId());
            ps.setString(2, student.getUserId());
            ps.setString(3, student.getName());
            ps.setString(4, student.getCurrentCarType());
            ps.setString(5, student.getTargetCarType());
            ps.setString(6, student.getCurrentSubject());
            if (student.getTotalEffectiveHours() == null) {
                ps.setNull(7, java.sql.Types.DOUBLE);
            } else {
                ps.setDouble(7, student.getTotalEffectiveHours());
            }
            ps.setString(8, student.getStudyStatus());
            if (student.getTotalPracticeCount() == null) {
                ps.setNull(9, java.sql.Types.INTEGER);
            } else {
                ps.setInt(9, student.getTotalPracticeCount());
            }
            ps.setString(10, student.getLastPracticeTime());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("新增学员失败", e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 根据学员编号查询
     *
     * @param studentId 学员编号
     * @return 学员对象，不存在返回 null
     */
    public Student findById(String studentId) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return findById(conn, studentId);
        } finally {
            DBUtil.close(conn, null, null);
        }
    }

    public Student findById(Connection conn, String studentId) {
        String sql = "SELECT student_id, user_id, name, current_car_type, target_car_type, current_subject, "
                + "total_effective_hours, study_status, total_practice_count, last_practice_time "
                + "FROM students WHERE student_id = ?";
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, studentId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("根据编号查询学员失败", e);
        } finally {
            DBUtil.close(null, ps, rs);
        }
    }

    /**
     * 更新学员
     *
     * @param student 学员对象
     * @return 影响行数
     */
    public int update(Student student) {
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            return update(conn, student);
        } finally {
            DBUtil.close(conn, null, null);
        }
    }

    public int update(Connection conn, Student student) {
        String sql = "UPDATE students SET user_id = ?, name = ?, current_car_type = ?, target_car_type = ?, "
                + "current_subject = ?, total_effective_hours = ?, study_status = ?, total_practice_count = ?, "
                + "last_practice_time = ? WHERE student_id = ?";
        PreparedStatement ps = null;
        try {
            ps = conn.prepareStatement(sql);
            ps.setString(1, student.getUserId());
            ps.setString(2, student.getName());
            ps.setString(3, student.getCurrentCarType());
            ps.setString(4, student.getTargetCarType());
            ps.setString(5, student.getCurrentSubject());
            if (student.getTotalEffectiveHours() == null) {
                ps.setNull(6, java.sql.Types.DOUBLE);
            } else {
                ps.setDouble(6, student.getTotalEffectiveHours());
            }
            ps.setString(7, student.getStudyStatus());
            if (student.getTotalPracticeCount() == null) {
                ps.setNull(8, java.sql.Types.INTEGER);
            } else {
                ps.setInt(8, student.getTotalPracticeCount());
            }
            ps.setString(9, student.getLastPracticeTime());
            ps.setString(10, student.getStudentId());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新学员失败", e);
        } finally {
            DBUtil.close(null, ps, null);
        }
    }

    /**
     * 根据学员编号删除
     *
     * @param studentId 学员编号
     * @return 影响行数
     */
    public int deleteById(String studentId) {
        String sql = "DELETE FROM students WHERE student_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, studentId);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("删除学员失败", e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 查询所有学员
     *
     * @return 学员列表
     */
    public List<Student> findAll() {
        String sql = "SELECT student_id, user_id, name, current_car_type, target_car_type, current_subject, "
                + "total_effective_hours, study_status, total_practice_count, last_practice_time FROM students";
        List<Student> students = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                students.add(mapRow(rs));
            }
            return students;
        } catch (SQLException e) {
            throw new RuntimeException("查询所有学员失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setStudentId(rs.getString("student_id"));
        student.setUserId(rs.getString("user_id"));
        student.setName(rs.getString("name"));
        student.setCurrentCarType(rs.getString("current_car_type"));
        student.setTargetCarType(rs.getString("target_car_type"));
        student.setCurrentSubject(rs.getString("current_subject"));

        double totalEffectiveHours = rs.getDouble("total_effective_hours");
        if (rs.wasNull()) {
            student.setTotalEffectiveHours(null);
        } else {
            student.setTotalEffectiveHours(totalEffectiveHours);
        }

        student.setStudyStatus(rs.getString("study_status"));

        int totalPracticeCount = rs.getInt("total_practice_count");
        if (rs.wasNull()) {
            student.setTotalPracticeCount(null);
        } else {
            student.setTotalPracticeCount(totalPracticeCount);
        }

        student.setLastPracticeTime(rs.getString("last_practice_time"));
        return student;
    }
}
