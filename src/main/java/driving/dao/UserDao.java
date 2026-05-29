package driving.dao;

import driving.model.User;
import driving.util.DBUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * 用户数据访问层（MySQL）
 */
public class UserDao {

    /**
     * 新增用户
     *
     * @param user 用户对象
     * @return 影响行数
     */
    public int add(User user) {
        String sql = "INSERT INTO users (user_id, account, password, name, role, phone, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, user.getUserId());
            ps.setString(2, user.getAccount());
            ps.setString(3, user.getPassword());
            ps.setString(4, user.getName());
            ps.setString(5, user.getRole());
            ps.setString(6, user.getPhone());
            ps.setString(7, user.getStatus());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("新增用户失败", e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 根据账号查询用户
     *
     * @param account 账号
     * @return 用户对象，不存在返回 null
     */
    public User findByAccount(String account) {
        String sql = "SELECT user_id, account, password, name, role, phone, status FROM users WHERE account = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, account);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("根据账号查询用户失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 根据用户ID查询用户
     *
     * @param userId 用户ID
     * @return 用户对象，不存在返回 null
     */
    public User findById(String userId) {
        String sql = "SELECT user_id, account, password, name, role, phone, status FROM users WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("根据ID查询用户失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    /**
     * 更新用户信息
     *
     * @param user 用户对象
     * @return 影响行数
     */
    public int update(User user) {
        String sql = "UPDATE users SET account = ?, password = ?, name = ?, role = ?, phone = ?, status = ? WHERE user_id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, user.getAccount());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getName());
            ps.setString(4, user.getRole());
            ps.setString(5, user.getPhone());
            ps.setString(6, user.getStatus());
            ps.setString(7, user.getUserId());
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新用户失败", e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 根据账号更新密码
     *
     * @param account 账号
     * @param newPassword 新密码
     * @return 影响行数
     */
    public int updatePassword(String account, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE account = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, newPassword);
            ps.setString(2, account);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新密码失败", e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 根据账号更新用户状态
     *
     * @param account 账号
     * @param status 状态（REGISTERED/DISABLED）
     * @return 影响行数
     */
    public int updateStatus(String account, String status) {
        String sql = "UPDATE users SET status = ? WHERE account = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setString(2, account);
            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("更新用户状态失败", e);
        } finally {
            DBUtil.close(conn, ps, null);
        }
    }

    /**
     * 查询全部用户
     *
     * @return 用户列表
     */
    public List<User> findAll() {
        String sql = "SELECT user_id, account, password, name, role, phone, status FROM users";
        List<User> users = new ArrayList<>();
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBUtil.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                users.add(mapRow(rs));
            }
            return users;
        } catch (SQLException e) {
            throw new RuntimeException("查询所有用户失败", e);
        } finally {
            DBUtil.close(conn, ps, rs);
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getString("user_id"));
        user.setAccount(rs.getString("account"));
        user.setPassword(rs.getString("password"));
        user.setName(rs.getString("name"));
        user.setRole(rs.getString("role"));
        user.setPhone(rs.getString("phone"));
        user.setStatus(rs.getString("status"));
        return user;
    }
}
