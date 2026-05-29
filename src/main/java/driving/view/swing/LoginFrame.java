package driving.view.swing;

import driving.exception.BusinessException;
import driving.model.User;
import driving.service.AuthService;
import driving.util.UIStyleUtil;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * 登录窗口 - 卡片式布局
 */
public class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    
    private transient final AuthService authService = new AuthService();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel containerPanel = new JPanel(cardLayout);

    // 登录面板组件
    private final JTextField loginAccountField = new JTextField();
    private final JPasswordField loginPasswordField = new JPasswordField();

    // 注册面板组件
    private final JComboBox<String> roleComboBox = new JComboBox<>(new String[]{"学员", "教练"});
    private final JTextField registerIdField = new JTextField();
    private final JTextField registerNameField = new JTextField();
    private final JPasswordField registerPasswordField = new JPasswordField();

    // 字体设置
    private final Font titleFont = new Font("微软雅黑", Font.BOLD, 32);
    private final Font cardTitleFont = new Font("微软雅黑", Font.BOLD, 22);

    @SuppressWarnings("this-escape")
    public LoginFrame() {
        initComponents();
    }
    
    @SuppressWarnings("this-escape")
    private void initComponents() {
        setTitle("驾校学员练车预约管理系统");
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        // 主窗口背景 - 使用统一背景色
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(UIStyleUtil.BG_COLOR);
        setContentPane(contentPane);

        // 顶部标题 - 所有页面共享
        JLabel titleLabel = new JLabel("驾校学员练车预约管理系统");
        titleLabel.setFont(titleFont);
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        titleLabel.setForeground(UIStyleUtil.TEXT_COLOR);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(30, 0, 25, 0));
        contentPane.add(titleLabel, BorderLayout.NORTH);

        // 卡片容器
        contentPane.add(containerPanel, BorderLayout.CENTER);

        createHomePanel();
        createLoginPanel();
        createRegisterPanel();
    }

    private void createHomePanel() {
        JPanel homePanel = new JPanel(new BorderLayout());
        homePanel.setBackground(UIStyleUtil.BG_COLOR);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(UIStyleUtil.BG_COLOR);
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 80, 0));

        JButton loginButton = createLargeButton("登 录");
        JButton registerButton = createLargeButton("注 册");

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(UIStyleUtil.BG_COLOR);
        centerPanel.add(buttonPanel, BorderLayout.CENTER);
        centerPanel.setBorder(BorderFactory.createEmptyBorder(80, 0, 0, 0));

        homePanel.add(centerPanel, BorderLayout.CENTER);

        loginButton.addActionListener(e -> cardLayout.show(containerPanel, "login"));
        registerButton.addActionListener(e -> cardLayout.show(containerPanel, "register"));

        containerPanel.add(homePanel, "home");
    }

    private void createLoginPanel() {
        // 外层容器
        JPanel loginPanel = new JPanel(new BorderLayout());
        loginPanel.setBackground(UIStyleUtil.BG_COLOR);
        loginPanel.setBorder(BorderFactory.createEmptyBorder(20, 200, 20, 200));

        // 卡片面板
        JPanel cardPanel = new JPanel(new BorderLayout(0, 30));
        cardPanel.setBackground(UIStyleUtil.PANEL_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyleUtil.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(45, 50, 45, 50)
        ));

        // 卡片标题
        JLabel cardTitle = new JLabel("登 录");
        cardTitle.setFont(cardTitleFont);
        cardTitle.setHorizontalAlignment(JLabel.CENTER);
        cardTitle.setForeground(UIStyleUtil.TEXT_COLOR);

        // 表单面板 - 使用 GridLayout，足够的行间距
        JPanel formPanel = new JPanel(new GridLayout(2, 1, 0, 25));
        formPanel.setBackground(UIStyleUtil.PANEL_BG);

        // 账号行
        JPanel accountRow = new JPanel(new BorderLayout(15, 0));
        accountRow.setBackground(UIStyleUtil.PANEL_BG);
        JLabel accountLabel = new JLabel("账 号：");
        accountLabel.setFont(UIStyleUtil.NORMAL_FONT);
        accountLabel.setForeground(UIStyleUtil.TEXT_COLOR);
        loginAccountField.setFont(UIStyleUtil.NORMAL_FONT);
        loginAccountField.setBorder(BorderFactory.createLineBorder(UIStyleUtil.BORDER_COLOR, 1));
        loginAccountField.setMargin(new Insets(12, 15, 12, 15));
        loginAccountField.setPreferredSize(new java.awt.Dimension(300, 45));
        accountRow.add(accountLabel, BorderLayout.WEST);
        accountRow.add(loginAccountField, BorderLayout.CENTER);

        // 密码行
        JPanel passwordRow = new JPanel(new BorderLayout(15, 0));
        passwordRow.setBackground(UIStyleUtil.PANEL_BG);
        JLabel passwordLabel = new JLabel("密 码：");
        passwordLabel.setFont(UIStyleUtil.NORMAL_FONT);
        passwordLabel.setForeground(UIStyleUtil.TEXT_COLOR);
        loginPasswordField.setFont(UIStyleUtil.NORMAL_FONT);
        loginPasswordField.setBorder(BorderFactory.createLineBorder(UIStyleUtil.BORDER_COLOR, 1));
        loginPasswordField.setMargin(new Insets(12, 15, 12, 15));
        loginPasswordField.setPreferredSize(new java.awt.Dimension(300, 45));
        passwordRow.add(passwordLabel, BorderLayout.WEST);
        passwordRow.add(loginPasswordField, BorderLayout.CENTER);

        formPanel.add(accountRow);
        formPanel.add(passwordRow);

        // 按钮面板 - 单独放在最下面
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 0));
        buttonPanel.setBackground(UIStyleUtil.PANEL_BG);
        JButton confirmButton = createActionButton("确认登录");
        JButton backButton = createActionButton("返 回");
        buttonPanel.add(confirmButton);
        buttonPanel.add(backButton);

        cardPanel.add(cardTitle, BorderLayout.NORTH);
        cardPanel.add(formPanel, BorderLayout.CENTER);
        cardPanel.add(buttonPanel, BorderLayout.SOUTH);

        loginPanel.add(cardPanel, BorderLayout.CENTER);

        confirmButton.addActionListener(e -> handleLogin());
        backButton.addActionListener(e -> {
            clearLoginFields();
            cardLayout.show(containerPanel, "home");
        });

        containerPanel.add(loginPanel, "login");
    }

    private void createRegisterPanel() {
        // 外层容器
        JPanel registerPanel = new JPanel(new BorderLayout());
        registerPanel.setBackground(UIStyleUtil.BG_COLOR);
        registerPanel.setBorder(BorderFactory.createEmptyBorder(20, 200, 20, 200));

        // 卡片面板
        JPanel cardPanel = new JPanel(new BorderLayout(0, 25));
        cardPanel.setBackground(UIStyleUtil.PANEL_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyleUtil.BORDER_COLOR, 1),
                BorderFactory.createEmptyBorder(40, 50, 40, 50)
        ));

        // 卡片标题
        JLabel cardTitle = new JLabel("注 册");
        cardTitle.setFont(cardTitleFont);
        cardTitle.setHorizontalAlignment(JLabel.CENTER);
        cardTitle.setForeground(UIStyleUtil.TEXT_COLOR);

        // 表单面板 - 使用 GridLayout，足够的行间距
        JPanel formPanel = new JPanel(new GridLayout(4, 1, 0, 20));
        formPanel.setBackground(UIStyleUtil.PANEL_BG);

        // 角色行
        JPanel roleRow = new JPanel(new BorderLayout(15, 0));
        roleRow.setBackground(UIStyleUtil.PANEL_BG);
        JLabel roleLabel = new JLabel("角 色：");
        roleLabel.setFont(UIStyleUtil.NORMAL_FONT);
        roleLabel.setForeground(UIStyleUtil.TEXT_COLOR);
        roleComboBox.setFont(UIStyleUtil.NORMAL_FONT);
        roleComboBox.setBorder(BorderFactory.createLineBorder(UIStyleUtil.BORDER_COLOR, 1));
        roleComboBox.setPreferredSize(new java.awt.Dimension(300, 45));
        roleRow.add(roleLabel, BorderLayout.WEST);
        roleRow.add(roleComboBox, BorderLayout.CENTER);

        // 编号行
        JPanel idRow = new JPanel(new BorderLayout(15, 0));
        idRow.setBackground(UIStyleUtil.PANEL_BG);
        JLabel idLabel = new JLabel("编 号：");
        idLabel.setFont(UIStyleUtil.NORMAL_FONT);
        idLabel.setForeground(UIStyleUtil.TEXT_COLOR);
        registerIdField.setFont(UIStyleUtil.NORMAL_FONT);
        registerIdField.setBorder(BorderFactory.createLineBorder(UIStyleUtil.BORDER_COLOR, 1));
        registerIdField.setMargin(new Insets(12, 15, 12, 15));
        registerIdField.setPreferredSize(new java.awt.Dimension(300, 45));
        idRow.add(idLabel, BorderLayout.WEST);
        idRow.add(registerIdField, BorderLayout.CENTER);

        // 姓名行
        JPanel nameRow = new JPanel(new BorderLayout(15, 0));
        nameRow.setBackground(UIStyleUtil.PANEL_BG);
        JLabel nameLabel = new JLabel("姓 名：");
        nameLabel.setFont(UIStyleUtil.NORMAL_FONT);
        nameLabel.setForeground(UIStyleUtil.TEXT_COLOR);
        registerNameField.setFont(UIStyleUtil.NORMAL_FONT);
        registerNameField.setBorder(BorderFactory.createLineBorder(UIStyleUtil.BORDER_COLOR, 1));
        registerNameField.setMargin(new Insets(12, 15, 12, 15));
        registerNameField.setPreferredSize(new java.awt.Dimension(300, 45));
        nameRow.add(nameLabel, BorderLayout.WEST);
        nameRow.add(registerNameField, BorderLayout.CENTER);

        // 密码行
        JPanel passwordRow = new JPanel(new BorderLayout(15, 0));
        passwordRow.setBackground(UIStyleUtil.PANEL_BG);
        JLabel passwordLabel = new JLabel("密 码：");
        passwordLabel.setFont(UIStyleUtil.NORMAL_FONT);
        passwordLabel.setForeground(UIStyleUtil.TEXT_COLOR);
        registerPasswordField.setFont(UIStyleUtil.NORMAL_FONT);
        registerPasswordField.setBorder(BorderFactory.createLineBorder(UIStyleUtil.BORDER_COLOR, 1));
        registerPasswordField.setMargin(new Insets(12, 15, 12, 15));
        registerPasswordField.setPreferredSize(new java.awt.Dimension(300, 45));
        passwordRow.add(passwordLabel, BorderLayout.WEST);
        passwordRow.add(registerPasswordField, BorderLayout.CENTER);

        formPanel.add(roleRow);
        formPanel.add(idRow);
        formPanel.add(nameRow);
        formPanel.add(passwordRow);

        // 按钮面板 - 单独放在最下面
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 0));
        buttonPanel.setBackground(UIStyleUtil.PANEL_BG);
        JButton confirmButton = createActionButton("确认注册");
        JButton backButton = createActionButton("返 回");
        buttonPanel.add(confirmButton);
        buttonPanel.add(backButton);

        cardPanel.add(cardTitle, BorderLayout.NORTH);
        cardPanel.add(formPanel, BorderLayout.CENTER);
        cardPanel.add(buttonPanel, BorderLayout.SOUTH);

        registerPanel.add(cardPanel, BorderLayout.CENTER);

        confirmButton.addActionListener(e -> handleRegister());
        backButton.addActionListener(e -> {
            clearRegisterFields();
            cardLayout.show(containerPanel, "home");
        });

        containerPanel.add(registerPanel, "register");
    }

    private JButton createLargeButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 18));
        button.setBackground(new Color(59, 130, 246));
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setPreferredSize(new java.awt.Dimension(200, 60));
        button.setFocusPainted(false);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return button;
    }

    private JButton createActionButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("微软雅黑", Font.BOLD, 16));
        button.setBackground(new Color(59, 130, 246));
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder());
        button.setPreferredSize(new java.awt.Dimension(140, 45));
        button.setFocusPainted(false);
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return button;
    }

    private void clearLoginFields() {
        loginAccountField.setText("");
        loginPasswordField.setText("");
    }

    private void clearRegisterFields() {
        roleComboBox.setSelectedIndex(0);
        registerIdField.setText("");
        registerNameField.setText("");
        registerPasswordField.setText("");
    }

    private void handleLogin() {
        String account = loginAccountField.getText().trim();
        String password = new String(loginPasswordField.getPassword()).trim();

        if (account.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "账号和密码不能为空", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = authService.login(account, password);
            openRoleFrame(user);
        } catch (BusinessException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "登录失败", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "登录失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openRoleFrame(User user) {
        String role = user.getRole();
        dispose();
        try {
            if ("ADMIN".equals(role)) {
                Class<?> clazz = Class.forName("driving.view.swing.AdminFrame");
                JFrame frame = (JFrame) clazz.getConstructor(User.class).newInstance(user);
                frame.setVisible(true);
            } else if ("STUDENT".equals(role)) {
                Class<?> clazz = Class.forName("driving.view.swing.StudentFrame");
                JFrame frame = (JFrame) clazz.getConstructor(User.class).newInstance(user);
                frame.setVisible(true);
            } else if ("COACH".equals(role)) {
                Class<?> clazz = Class.forName("driving.view.swing.CoachFrame");
                JFrame frame = (JFrame) clazz.getConstructor(User.class).newInstance(user);
                frame.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(null, "未知角色：" + role, "错误", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "打开角色窗口失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegister() {
        String role = (String) roleComboBox.getSelectedItem();
        String id = registerIdField.getText().trim();
        String name = registerNameField.getText().trim();
        String password = new String(registerPasswordField.getPassword()).trim();

        if (id.isEmpty() || name.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "注册信息不能为空", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if ("学员".equals(role)) {
                authService.registerStudent(id, name, password);
                JOptionPane.showMessageDialog(this, "学员注册成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                clearRegisterFields();
                cardLayout.show(containerPanel, "home");
            } else if ("教练".equals(role)) {
                authService.registerCoach(id, name, password);
                JOptionPane.showMessageDialog(this, "教练注册成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                clearRegisterFields();
                cardLayout.show(containerPanel, "home");
            }
        } catch (BusinessException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "注册失败", JOptionPane.ERROR_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "注册失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}