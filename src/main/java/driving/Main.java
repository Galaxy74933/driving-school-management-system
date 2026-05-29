package driving;

import driving.util.DataInitializer;
import driving.util.DatabaseInitializer;
import driving.util.UIStyleUtil;
import driving.view.swing.LoginFrame;
import javax.swing.SwingUtilities;

/**
 * 驾校学员练车预约管理系统主入口
 */
public class Main {
    public static void main(String[] args) {
        // 初始化数据库表结构
        DatabaseInitializer.initialize();

        // 初始化演示数据
        DataInitializer.init();

        // 应用全局样式
        UIStyleUtil.applyGlobalFont();

        // 启动 Swing 登录窗口
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}