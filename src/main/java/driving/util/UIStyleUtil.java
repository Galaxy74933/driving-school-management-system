package driving.util;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * UI 样式工具类
 * 统一管理系统界面风格
 */
public class UIStyleUtil {

    // ==================== 全局颜色配置 ====================
    
    /** 主背景色 - 接近白色 */
    public static final Color BG_COLOR = new Color(248, 250, 252);
    
    /** 面板背景色 - 纯白 */
    public static final Color PANEL_BG = Color.WHITE;
    
    /** 边框颜色 - 浅灰蓝 */
    public static final Color BORDER_COLOR = new Color(203, 213, 225);
    
    /** 文字颜色 - 深灰色 */
    public static final Color TEXT_COLOR = new Color(31, 41, 55);
    
    /** 选中行颜色 - 柔和浅蓝色 */
    public static final Color SELECTED_ROW_COLOR = new Color(219, 234, 254);
    
    /** 表格网格线颜色 */
    public static final Color GRID_COLOR = new Color(229, 231, 235);
    
    // ==================== 主题色配置 ====================
    
    /** 柔和蓝色 - 学员管理、提交预约 */
    public static final Color THEME_BLUE = new Color(219, 234, 254);
    
    /** 柔和绿色 - 教练管理、累计学时 */
    public static final Color THEME_GREEN = new Color(220, 252, 231);
    
    /** 柔和紫色 - 预约信息管理、我的预约 */
    public static final Color THEME_PURPLE = new Color(237, 233, 254);
    
    /** 柔和橙色 - 学时记录管理、取消预约 */
    public static final Color THEME_ORANGE = new Color(255, 237, 213);
    
    /** 柔和青色 - 练车时段管理 */
    public static final Color THEME_CYAN = new Color(204, 251, 241);
    
    /** 柔和灰蓝 - 密码重置 */
    public static final Color THEME_GRAY_BLUE = new Color(226, 232, 240);
    
    /** 柔和红色 - 删除、危险操作 */
    public static final Color THEME_RED = new Color(254, 226, 226);
    
    // ==================== 字体配置 ====================
    
    /** 普通字体 - 微软雅黑 14 */
    public static final Font NORMAL_FONT = new Font("微软雅黑", Font.PLAIN, 14);
    
    /** 加粗字体 - 微软雅黑 14 加粗 */
    public static final Font BOLD_FONT = new Font("微软雅黑", Font.BOLD, 14);
    
    /** 标题字体 - 微软雅黑 16 加粗 */
    public static final Font TITLE_FONT = new Font("微软雅黑", Font.BOLD, 16);
    
    /** 大标题字体 - 微软雅黑 24 加粗 */
    public static final Font LARGE_TITLE_FONT = new Font("微软雅黑", Font.BOLD, 24);

    // ==================== 样式方法 ====================
    
    /**
     * 应用全局字体
     */
    public static void applyGlobalFont() {
        UIManager.put("Button.font", NORMAL_FONT);
        UIManager.put("Label.font", NORMAL_FONT);
        UIManager.put("TextField.font", NORMAL_FONT);
        UIManager.put("ComboBox.font", NORMAL_FONT);
        UIManager.put("Table.font", NORMAL_FONT);
        UIManager.put("TableHeader.font", BOLD_FONT);
        UIManager.put("TabbedPane.font", NORMAL_FONT);
        UIManager.put("OptionPane.font", NORMAL_FONT);
    }

    /**
     * 样式化普通按钮
     */
    public static void styleButton(JButton button) {
        button.setFont(NORMAL_FONT);
        button.setBackground(new Color(241, 245, 249));
        button.setForeground(TEXT_COLOR);
        button.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        button.setPreferredSize(new Dimension(90, 32));
        button.setMinimumSize(new Dimension(90, 32));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        // 悬停效果
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(226, 232, 240));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(241, 245, 249));
            }
        });
    }

    /**
     * 样式化危险按钮（删除、取消等）
     */
    public static void styleDangerButton(JButton button) {
        button.setFont(NORMAL_FONT);
        button.setBackground(THEME_RED);
        button.setForeground(new Color(185, 28, 28));
        button.setBorder(BorderFactory.createLineBorder(new Color(248, 113, 113), 1));
        button.setPreferredSize(new Dimension(90, 32));
        button.setMinimumSize(new Dimension(90, 32));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        // 悬停效果
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(new Color(253, 203, 203));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(THEME_RED);
            }
        });
    }

    /**
     * 样式化表格
     */
    public static void styleTable(JTable table, Color headerColor) {
        // 设置表格字体
        table.setFont(NORMAL_FONT);
        table.setForeground(TEXT_COLOR);
        
        // 设置表头样式
        JTableHeader header = table.getTableHeader();
        header.setFont(BOLD_FONT);
        header.setBackground(headerColor);
        header.setForeground(TEXT_COLOR);
        header.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        header.setReorderingAllowed(false);
        // 设置表头高度
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
        
        // 设置表格背景和选中效果
        table.setBackground(PANEL_BG);
        table.setSelectionBackground(SELECTED_ROW_COLOR);
        table.setSelectionForeground(TEXT_COLOR);
        
        // 设置网格线
        table.setGridColor(GRID_COLOR);
        table.setShowGrid(true);
        
        // 设置单元格间距
        table.setIntercellSpacing(new Dimension(1, 1));
        
        // 设置行高（增加行距，让表格更舒展）
        table.setRowHeight(30);
        
        // 设置单元格渲染器（垂直居中）
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setFont(NORMAL_FONT);
        renderer.setForeground(TEXT_COLOR);
        renderer.setBackground(PANEL_BG);
        renderer.setHorizontalAlignment(SwingConstants.CENTER);
        renderer.setVerticalAlignment(SwingConstants.CENTER);
        
        // 应用到所有列
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
    }

    /**
     * 样式化普通面板
     */
    public static void stylePanel(JPanel panel) {
        panel.setBackground(PANEL_BG);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    /**
     * 样式化带标题的分组面板
     */
    public static void styleTitledPanel(JPanel panel, String title, Color themeColor) {
        panel.setBackground(PANEL_BG);
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER_COLOR),
                title,
                TitledBorder.LEFT,
                TitledBorder.TOP,
                BOLD_FONT,
                TEXT_COLOR
        );
        panel.setBorder(BorderFactory.createCompoundBorder(
                border,
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
    }

    /**
     * 样式化输入框
     */
    public static void styleTextField(JTextField field) {
        field.setFont(NORMAL_FONT);
        field.setBackground(PANEL_BG);
        field.setForeground(TEXT_COLOR);
        field.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        field.setPreferredSize(new Dimension(200, 32));
    }

    /**
     * 样式化下拉框
     */
    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setFont(NORMAL_FONT);
        comboBox.setBackground(PANEL_BG);
        comboBox.setForeground(TEXT_COLOR);
        comboBox.setBorder(BorderFactory.createLineBorder(BORDER_COLOR, 1));
        comboBox.setPreferredSize(new Dimension(200, 32));
        
        // 设置下拉列表样式
        Object renderer = comboBox.getRenderer();
        if (renderer instanceof JLabel) {
            ((JLabel) renderer).setFont(NORMAL_FONT);
            ((JLabel) renderer).setForeground(TEXT_COLOR);
        }
    }

    /**
     * 样式化 TabbedPane
     */
    public static void styleTabbedPane(JTabbedPane tabbedPane) {
        tabbedPane.setFont(NORMAL_FONT);
        tabbedPane.setBackground(BG_COLOR);
        tabbedPane.setForeground(TEXT_COLOR);
        
        // 设置选中标签的背景色
        UIManager.put("TabbedPane.selected", THEME_BLUE);
        UIManager.put("TabbedPane.background", BG_COLOR);
        UIManager.put("TabbedPane.foreground", TEXT_COLOR);
    }

    /**
     * 样式化窗口
     */
    public static void styleFrame(JFrame frame, String title) {
        frame.setTitle(title);
        frame.setBackground(BG_COLOR);
        frame.getContentPane().setBackground(BG_COLOR);
    }
}
