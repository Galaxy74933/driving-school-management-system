package driving.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 数据库工具类
 */
public final class DBUtil {
    private static final String CONFIG_FILE = "config.properties";
    private static final String DB_URL_KEY = "db.url";
    private static final String DB_USERNAME_KEY = "db.username";
    private static final String DB_PASSWORD_KEY = "db.password";
    private static final String DB_DRIVER_KEY = "db.driver";

    private static String dbUrl;
    private static String dbUsername;
    private static String dbPassword;

    static {
        loadConfig();
    }

    private DBUtil() {
    }

    private static void loadConfig() {
        Properties properties = new Properties();
        try (InputStream inputStream = DBUtil.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (inputStream == null) {
                throw new RuntimeException("未找到数据库配置文件: " + CONFIG_FILE + "（应位于 resources 目录）");
            }
            properties.load(inputStream);
            dbUrl = getRequiredProperty(properties, DB_URL_KEY);
            dbUsername = getRequiredProperty(properties, DB_USERNAME_KEY);
            dbPassword = getRequiredProperty(properties, DB_PASSWORD_KEY);
            String dbDriver = getRequiredProperty(properties, DB_DRIVER_KEY);
            Class.forName(dbDriver);
        } catch (IOException e) {
            throw new RuntimeException("读取数据库配置失败", e);
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("数据库驱动加载失败", e);
        }
    }

    private static String getRequiredProperty(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            throw new RuntimeException("数据库配置缺失或为空: " + key);
        }
        return value.trim();
    }

    /**
     * 获取数据库连接
     *
     * @return Connection
     */
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(dbUrl, dbUsername, dbPassword);
        } catch (SQLException e) {
            throw new RuntimeException("获取数据库连接失败", e);
        }
    }

    /**
     * 关闭数据库资源
     *
     * @param conn 连接
     * @param ps 预编译语句
     * @param rs 结果集
     */
    public static void close(Connection conn, PreparedStatement ps, ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (ps != null) {
            try {
                ps.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
