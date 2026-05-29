package driving.view.swing;

import driving.model.Booking;
import driving.model.Coach;
import driving.model.Student;
import driving.model.TimeSlot;
import driving.model.User;
import driving.service.BookingService;
import driving.service.CoachService;
import driving.service.CoachTimeSlotService;
import driving.service.StudentService;
import driving.util.UIStyleUtil;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * 学员 Swing 窗口
 */
public class StudentFrame extends JFrame {
    private final User currentUser;
    private final BookingService bookingService = new BookingService();
    private final StudentService studentService = new StudentService();
    private final CoachService coachService = new CoachService();
    private final CoachTimeSlotService coachTimeSlotService = new CoachTimeSlotService();

    private final DefaultTableModel bookingTableModel = new DefaultTableModel(
            new Object[]{"预约编号", "教练编号", "预约日期", "时段", "状态"}, 0);

    // Tab面板
    private JTabbedPane tabbedPane;
    
    // 取消预约表格模型，用于刷新
    private DefaultTableModel cancelBookingTableModel;
    
    // 个人信息显示标签
    private JLabel lblStudentId = new JLabel("学员编号：");
    private JLabel lblName = new JLabel("姓名：");
    private JLabel lblCurrentCarType = new JLabel("当前车型：");
    private JLabel lblTargetCarType = new JLabel("目标车型：");
    private JLabel lblCurrentSubject = new JLabel("当前科目：");
    private JLabel lblStudyStatus = new JLabel("学车状态：");
    private JLabel lblTotalPracticeCount = new JLabel("累计练车次数：");
    private JLabel lblTotalEffectiveHours = new JLabel("累计有效学时：");

    public StudentFrame(User currentUser) {
        this.currentUser = currentUser;
        setTitle("学员端 - 驾校学员练车预约管理系统");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // 添加个人信息面板到左侧
        add(createProfilePanel(), BorderLayout.WEST);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("提交练车预约", createSubmitBookingPanel());
        tabbedPane.addTab("我的预约", createBookingListPanel());
        tabbedPane.addTab("取消预约", createCancelBookingPanel());
        tabbedPane.addTab("累计学时", createHoursPanel());
        add(tabbedPane, BorderLayout.CENTER);
        
        // 添加Tab切换监听器，切换到"取消预约"Tab时自动刷新
        tabbedPane.addChangeListener(e -> {
            int index = tabbedPane.getSelectedIndex();
            String title = tabbedPane.getTitleAt(index);
            if ("取消预约".equals(title)) {
                refreshCancelableBookings(cancelBookingTableModel);
            }
        });

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(UIStyleUtil.BG_COLOR);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 15));
        JButton logoutButton = new JButton("退出登录");
        logoutButton.setPreferredSize(new Dimension(90, 32));
        UIStyleUtil.styleButton(logoutButton);
        logoutButton.addActionListener(e -> logout());
        bottomPanel.add(logoutButton);
        add(bottomPanel, BorderLayout.SOUTH);

        // 加载个人信息（先刷新累计学时）
        refreshStudentLearningSummary();
        loadStudentProfile();
        refreshBookings();
    }

    private String getStudentId() {
        return currentUser.getAccount();
    }

    /**
     * 刷新学员累计学时（根据 hour_records 重新计算）
     */
    private void refreshStudentLearningSummary() {
        try {
            studentService.refreshStudentLearningSummary(getStudentId());
        } catch (Exception ex) {
            // 刷新失败不影响登录，只是学时可能不准确
        }
    }

    private void loadStudentProfile() {
        try {
            Student student = studentService.getStudentProfile(getStudentId());
            lblStudentId.setText("学员编号：" + student.getStudentId());
            lblName.setText("姓名：" + student.getName());
            lblCurrentCarType.setText("当前车型：" + (student.getCurrentCarType() == null ? "无" : student.getCurrentCarType()));
            lblTargetCarType.setText("目标车型：" + student.getTargetCarType());
            lblCurrentSubject.setText("当前科目：" + student.getCurrentSubject());
            lblStudyStatus.setText("学车状态：" + student.getStudyStatus());
            int practiceCount = student.getTotalPracticeCount() != null ? student.getTotalPracticeCount() : 0;
            lblTotalPracticeCount.setText("累计练车次数：" + practiceCount);
            double totalHours = student.getTotalEffectiveHours() != null ? student.getTotalEffectiveHours() : 0;
            lblTotalEffectiveHours.setText("累计有效学时：" + String.format("%.1f", totalHours) + " 小时");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "加载个人信息失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIStyleUtil.BG_COLOR);
        panel.setPreferredSize(new java.awt.Dimension(200, 0));
        
        // 个人信息标题
        JLabel titleLabel = new JLabel("个人信息");
        titleLabel.setFont(UIStyleUtil.BOLD_FONT);
        titleLabel.setForeground(UIStyleUtil.TEXT_COLOR);
        
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(UIStyleUtil.BG_COLOR);
        titlePanel.add(titleLabel);
        
        // 信息面板 - 使用更紧凑的布局
        JPanel infoPanel = new JPanel(new GridLayout(8, 1, 2, 3));
        infoPanel.setBackground(UIStyleUtil.BG_COLOR);
        lblStudentId.setFont(UIStyleUtil.NORMAL_FONT);
        lblName.setFont(UIStyleUtil.NORMAL_FONT);
        lblCurrentCarType.setFont(UIStyleUtil.NORMAL_FONT);
        lblTargetCarType.setFont(UIStyleUtil.NORMAL_FONT);
        lblCurrentSubject.setFont(UIStyleUtil.NORMAL_FONT);
        lblStudyStatus.setFont(UIStyleUtil.NORMAL_FONT);
        lblTotalPracticeCount.setFont(UIStyleUtil.NORMAL_FONT);
        lblTotalEffectiveHours.setFont(UIStyleUtil.NORMAL_FONT);
        
        infoPanel.add(lblStudentId);
        infoPanel.add(lblName);
        infoPanel.add(lblCurrentCarType);
        infoPanel.add(lblTargetCarType);
        infoPanel.add(lblCurrentSubject);
        infoPanel.add(lblStudyStatus);
        infoPanel.add(lblTotalPracticeCount);
        infoPanel.add(lblTotalEffectiveHours);

        // 按钮面板
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actionPanel.setBackground(UIStyleUtil.BG_COLOR);
        JButton refreshButton = new JButton("刷新个人信息");
        refreshButton.setPreferredSize(new Dimension(150, 30));
        UIStyleUtil.styleButton(refreshButton);
        refreshButton.addActionListener(e -> {
            refreshStudentLearningSummary();
            loadStudentProfile();
        });
        actionPanel.add(refreshButton);

        panel.add(titlePanel, BorderLayout.NORTH);
        panel.add(infoPanel, BorderLayout.CENTER);
        panel.add(actionPanel, BorderLayout.SOUTH);
        
        // 添加分隔线
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(10, 10, 10, 10),
                BorderFactory.createMatteBorder(0, 0, 0, 1, UIStyleUtil.BORDER_COLOR)
        ));
        return panel;
    }

    private JPanel createSubmitBookingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIStyleUtil.BG_COLOR);
        
        // 主表单区域 - 卡片式布局
        JPanel cardPanel = new JPanel(new BorderLayout(10, 15));
        cardPanel.setBackground(UIStyleUtil.PANEL_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyleUtil.BORDER_COLOR),
                BorderFactory.createEmptyBorder(15, 20, 20, 20)
        ));
        
        // 模块标题
        JLabel titleLabel = new JLabel("提交练车预约");
        titleLabel.setFont(UIStyleUtil.BOLD_FONT);
        titleLabel.setForeground(UIStyleUtil.TEXT_COLOR);
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(UIStyleUtil.PANEL_BG);
        titlePanel.add(titleLabel);
        
        // 表单区域
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 15, 12));
        formPanel.setBackground(UIStyleUtil.PANEL_BG);
        
        JLabel coachLabel = new JLabel("选择教练：");
        coachLabel.setFont(UIStyleUtil.NORMAL_FONT);
        JLabel timeSlotLabel = new JLabel("预约时段：");
        timeSlotLabel.setFont(UIStyleUtil.NORMAL_FONT);
        
        JComboBox<Coach> coachComboBox = new JComboBox<>();
        JComboBox<TimeSlot> timeSlotComboBox = new JComboBox<>();
        
        // 样式化下拉框
        UIStyleUtil.styleComboBox(coachComboBox);
        UIStyleUtil.styleComboBox(timeSlotComboBox);
        
        // 设置下拉框宽度
        coachComboBox.setPreferredSize(new Dimension(250, 32));
        timeSlotComboBox.setPreferredSize(new Dimension(250, 32));
        
        formPanel.add(coachLabel);
        formPanel.add(coachComboBox);
        formPanel.add(timeSlotLabel);
        formPanel.add(timeSlotComboBox);

        refreshCoachComboBox(coachComboBox);

        coachComboBox.addActionListener(e -> {
            Coach selectedCoach = (Coach) coachComboBox.getSelectedItem();
            if (selectedCoach != null) {
                refreshTimeSlotComboBoxByCoach(selectedCoach.getCoachId(), timeSlotComboBox);
            }
        });

        if (coachComboBox.getItemCount() > 0) {
            Coach firstCoach = (Coach) coachComboBox.getItemAt(0);
            refreshTimeSlotComboBoxByCoach(firstCoach.getCoachId(), timeSlotComboBox, false);
        }

        // 按钮区域
        JButton submitButton = new JButton("提交预约");
        submitButton.setPreferredSize(new Dimension(120, 32));
        UIStyleUtil.styleButton(submitButton);
        submitButton.addActionListener(e -> {
            Coach selectedCoach = (Coach) coachComboBox.getSelectedItem();
            TimeSlot selectedSlot = (TimeSlot) timeSlotComboBox.getSelectedItem();
            if (selectedCoach == null || selectedSlot == null) {
                JOptionPane.showMessageDialog(this, "请完整填写预约信息", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String coachId = selectedCoach.getCoachId();
            String timeSlotId = selectedSlot.getTimeSlotId();
            String bookingDate = selectedSlot.getSlotDate();
            try {
                Booking booking = bookingService.createBooking(getStudentId(), coachId, bookingDate, timeSlotId);
                String statusText = translateBookingStatus(booking.getStatus());
                JOptionPane.showMessageDialog(this,
                        "预约提交成功\n预约编号：" + booking.getBookingId() + "\n状态：" + statusText,
                        "成功",
                        JOptionPane.INFORMATION_MESSAGE);
                Coach currentCoach = (Coach) coachComboBox.getSelectedItem();
                if (currentCoach != null) {
                    refreshTimeSlotComboBoxByCoach(currentCoach.getCoachId(), timeSlotComboBox);
                }
                refreshBookings();
            } catch (Exception ex) {
                String errorMsg = ex.getMessage();
                if (ex.getCause() != null) {
                    errorMsg += "\n原因：" + ex.getCause().getMessage();
                }
                JOptionPane.showMessageDialog(this, errorMsg, "提交失败", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionPanel.setBackground(UIStyleUtil.PANEL_BG);
        actionPanel.add(submitButton);

        cardPanel.add(titlePanel, BorderLayout.NORTH);
        cardPanel.add(formPanel, BorderLayout.CENTER);
        cardPanel.add(actionPanel, BorderLayout.SOUTH);
        
        // 添加整体边距
        panel.add(cardPanel, BorderLayout.NORTH);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        return panel;
    }

    private void refreshCoachComboBox(JComboBox<Coach> comboBox) {
        comboBox.removeAllItems();
        try {
            // 获取学员信息
            Student student = studentService.getStudentProfile(getStudentId());
            String currentSubject = student.getCurrentSubject();
            String targetCarType = student.getTargetCarType();
            
            if (currentSubject == null || currentSubject.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "您当前科目未设置，请联系管理员", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            if (targetCarType == null || targetCarType.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "您目标车型未设置，请联系管理员", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // 只加载能教授当前科目且匹配目标车型的教练
            List<Coach> allCoaches = coachService.listAllCoaches();
            int availableCount = 0;
            for (Coach coach : allCoaches) {
                if (bookingService.canCoachTeachSubject(coach, currentSubject) 
                        && bookingService.canCoachTeachCarType(coach, targetCarType)) {
                    comboBox.addItem(coach);
                    availableCount++;
                }
            }
            
            if (availableCount == 0) {
                JOptionPane.showMessageDialog(this, "暂无符合当前车型和科目的可预约教练，请联系管理员", "提示", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "加载教练列表失败：" + e.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTimeSlotComboBoxByCoach(String coachId, JComboBox<TimeSlot> comboBox) {
        refreshTimeSlotComboBoxByCoach(coachId, comboBox, true);
    }

    private void refreshTimeSlotComboBoxByCoach(String coachId, JComboBox<TimeSlot> comboBox, boolean showMessage) {
        comboBox.removeAllItems();
        try {
            List<TimeSlot> slots = coachTimeSlotService.listAvailableTimeSlotsByCoachId(coachId);
            if (slots.isEmpty()) {
                if (showMessage) {
                    JOptionPane.showMessageDialog(this, "该教练暂无可预约时段", "提示", JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                for (TimeSlot slot : slots) {
                    comboBox.addItem(slot);
                }
            }
        } catch (Exception e) {
        }
    }

    private JPanel createBookingListPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIStyleUtil.BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTable bookingTable = new JTable(bookingTableModel);
        UIStyleUtil.styleTable(bookingTable, UIStyleUtil.THEME_PURPLE);
        panel.add(new JScrollPane(bookingTable), BorderLayout.CENTER);

        JButton refreshButton = new JButton("刷新");
        refreshButton.setPreferredSize(new Dimension(80, 32));
        UIStyleUtil.styleButton(refreshButton);
        refreshButton.addActionListener(e -> refreshBookings());
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionPanel.setBackground(UIStyleUtil.BG_COLOR);
        actionPanel.add(refreshButton);
        panel.add(actionPanel, BorderLayout.NORTH);
        return panel;
    }

    private JPanel createCancelBookingPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UIStyleUtil.BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 创建可取消预约表格
        String[] columnNames = {"预约编号", "日期", "时段", "教练", "状态"};
        cancelBookingTableModel = new DefaultTableModel(columnNames, 0);
        JTable cancelableTable = new JTable(cancelBookingTableModel);
        UIStyleUtil.styleTable(cancelableTable, UIStyleUtil.THEME_ORANGE);
        JScrollPane scrollPane = new JScrollPane(cancelableTable);
        
        // 样式化滚动面板边框
        scrollPane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(UIStyleUtil.BORDER_COLOR),
                        "可取消预约",
                        javax.swing.border.TitledBorder.LEFT,
                        javax.swing.border.TitledBorder.TOP,
                        UIStyleUtil.BOLD_FONT,
                        UIStyleUtil.TEXT_COLOR
                ),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        panel.add(scrollPane, BorderLayout.CENTER);

        // 按钮面板
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        actionPanel.setBackground(UIStyleUtil.BG_COLOR);
        
        JButton refreshButton = new JButton("刷新");
        refreshButton.setPreferredSize(new Dimension(80, 32));
        UIStyleUtil.styleButton(refreshButton);
        
        JButton cancelButton = new JButton("取消预约");
        cancelButton.setPreferredSize(new Dimension(100, 32));
        UIStyleUtil.styleButton(cancelButton);

        // 刷新按钮
        refreshButton.addActionListener(e -> refreshCancelableBookings(cancelBookingTableModel));

        // 取消预约按钮
        cancelButton.addActionListener(e -> {
            int selectedRow = cancelableTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请先选择一条预约记录", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String bookingId = (String) cancelBookingTableModel.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "确定要取消该预约吗？", "确认取消", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    Booking booking = bookingService.cancelBooking(bookingId, getStudentId());
                    String statusText = translateBookingStatus(booking.getStatus());
                    JOptionPane.showMessageDialog(this,
                            "取消预约成功\n预约编号：" + booking.getBookingId() + "\n状态：" + statusText,
                            "成功",
                            JOptionPane.INFORMATION_MESSAGE);
                    refreshCancelableBookings(cancelBookingTableModel);
                    refreshBookings();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "取消失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        actionPanel.add(refreshButton);
        actionPanel.add(cancelButton);
        panel.add(actionPanel, BorderLayout.SOUTH);

        // 初始化加载可取消预约
        refreshCancelableBookings(cancelBookingTableModel);

        return panel;
    }

    private void refreshCancelableBookings(DefaultTableModel tableModel) {
        tableModel.setRowCount(0);
        try {
            List<Booking> bookings = bookingService.listCancelableBookingsByStudentId(getStudentId());
            for (Booking booking : bookings) {
                String statusText = translateBookingStatus(booking.getStatus());
                Object[] row = {
                        booking.getBookingId(),
                        booking.getBookingDate(),
                        booking.getTimeSlotId(),
                        booking.getCoachId(),
                        statusText
                };
                tableModel.addRow(row);
            }
        } catch (Exception e) {
        }
    }

    private JPanel createHoursPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 15));
        panel.setBackground(UIStyleUtil.BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // 卡片式面板
        JPanel cardPanel = new JPanel(new BorderLayout(10, 15));
        cardPanel.setBackground(UIStyleUtil.PANEL_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyleUtil.BORDER_COLOR),
                BorderFactory.createEmptyBorder(15, 20, 20, 20)
        ));
        
        // 标题
        JLabel titleLabel = new JLabel("累计学时详情");
        titleLabel.setFont(UIStyleUtil.BOLD_FONT);
        titleLabel.setForeground(UIStyleUtil.TEXT_COLOR);
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(UIStyleUtil.PANEL_BG);
        titlePanel.add(titleLabel);

        // 信息面板
        JPanel infoPanel = new JPanel(new GridLayout(2, 1, 8, 8));
        infoPanel.setBackground(UIStyleUtil.PANEL_BG);
        
        JLabel hoursLabel = new JLabel("累计有效学时：" + String.format("%.1f", getTotalEffectiveHours()) + " 小时");
        hoursLabel.setFont(UIStyleUtil.NORMAL_FONT);
        hoursLabel.setForeground(UIStyleUtil.TEXT_COLOR);
        
        JLabel countLabel = new JLabel("累计练车次数：" + getTotalPracticeCount() + " 次");
        countLabel.setFont(UIStyleUtil.NORMAL_FONT);
        countLabel.setForeground(UIStyleUtil.TEXT_COLOR);
        
        infoPanel.add(hoursLabel);
        infoPanel.add(countLabel);

        // 按钮面板
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionPanel.setBackground(UIStyleUtil.PANEL_BG);
        
        JButton refreshButton = new JButton("刷新学时");
        refreshButton.setPreferredSize(new Dimension(100, 32));
        UIStyleUtil.styleButton(refreshButton);
        refreshButton.addActionListener(e -> refreshHours());
        
        actionPanel.add(refreshButton);

        cardPanel.add(titlePanel, BorderLayout.NORTH);
        cardPanel.add(infoPanel, BorderLayout.CENTER);
        cardPanel.add(actionPanel, BorderLayout.SOUTH);
        
        panel.add(cardPanel, BorderLayout.NORTH);
        return panel;
    }

    private double getTotalEffectiveHours() {
        try {
            return studentService.getStudentHours(getStudentId());
        } catch (Exception e) {
            return 0.0;
        }
    }

    private int getTotalPracticeCount() {
        try {
            Student student = studentService.getStudentProfile(getStudentId());
            return student.getTotalPracticeCount() != null ? student.getTotalPracticeCount() : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    private void refreshHours() {
        try {
            // 先根据 hour_records 刷新累计学时
            studentService.refreshStudentLearningSummary(getStudentId());
            
            // 获取最新数据
            double hours = studentService.getStudentHours(getStudentId());
            Student student = studentService.getStudentProfile(getStudentId());
            int count = student.getTotalPracticeCount() != null ? student.getTotalPracticeCount() : 0;
            
            JOptionPane.showMessageDialog(this, 
                    "累计有效学时：" + String.format("%.1f", hours) + " 小时\n累计练车次数：" + count + " 次", 
                    "学时已刷新", 
                    JOptionPane.INFORMATION_MESSAGE);
            
            // 同时刷新左侧个人信息面板
            loadStudentProfile();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "刷新学时失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshBookings() {
        try {
            List<Booking> bookings = bookingService.listBookingsByStudentId(getStudentId());
            bookingTableModel.setRowCount(0);
            for (Booking booking : bookings) {
                bookingTableModel.addRow(new Object[]{
                        booking.getBookingId(),
                        booking.getCoachId(),
                        booking.getBookingDate(),
                        booking.getTimeSlotId(),
                        translateBookingStatus(booking.getStatus())
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "查询失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String translateBookingStatus(String status) {
        switch (status) {
            case "PENDING": return "待审核";
            case "APPROVED": return "已通过";
            case "COMPLETED": return "已完成";
            case "CANCELLED": return "已取消";
            default: return status;
        }
    }

    private void logout() {
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}