package driving.view.swing;

import driving.model.Booking;
import driving.model.Student;
import driving.model.TimeSlot;
import driving.model.User;
import driving.service.BookingService;
import driving.service.CoachService;
import driving.service.CoachTimeSlotService;
import driving.service.StudentService;
import driving.service.TimeSlotService;
import driving.util.UIStyleUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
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
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * 教练 Swing 窗口
 */
public class CoachFrame extends JFrame {
    private final User currentUser;
    private final CoachService coachService = new CoachService();
    private final CoachTimeSlotService coachTimeSlotService = new CoachTimeSlotService();
    private final TimeSlotService timeSlotService = new TimeSlotService();
    private final StudentService studentService = new StudentService();
    private final BookingService bookingService = new BookingService();

    private final DefaultTableModel bookingTableModel = new DefaultTableModel(
            new Object[]{"预约编号", "学员编号", "学员姓名", "申请车型/科目", "预约日期", "预约时段", "安排类型", "状态"}, 0);
    private final DefaultTableModel platformTimeSlotTableModel = new DefaultTableModel(
            new Object[]{"时段编号", "日期", "开始时间", "结束时间", "星期", "状态"}, 0);
    private final DefaultTableModel myTimeSlotTableModel = new DefaultTableModel(
            new Object[]{"时段编号", "日期", "开始时间", "结束时间", "星期", "状态"}, 0);
    private JTable bookingTable;
    private JTable platformTimeSlotTable;
    private JTable myTimeSlotTable;

    public CoachFrame(User currentUser) {
        this.currentUser = currentUser;
        setTitle("教练端 - 驾校学员练车预约管理系统");
        setSize(920, 780);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("当前用户：" + (currentUser == null ? "" : currentUser.getName())));
        add(topPanel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("预约管理", createBookingManagementPanel());
        tabbedPane.addTab("我的时段管理", createMyTimeSlotPanel());
        add(tabbedPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutButton = new JButton("退出登录");
        logoutButton.addActionListener(e -> logout());
        bottomPanel.add(logoutButton);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private String getCoachId() {
        return currentUser.getAccount();
    }

    /**
     * 创建预约管理面板
     */
    private JPanel createBookingManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // 顶部按钮区
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton refreshButton = new JButton("刷新预约");
        JButton approveButton = new JButton("审核通过");
        JButton cancelButton = new JButton("取消预约");
        JButton completeButton = new JButton("标记完成");

        refreshButton.addActionListener(e -> refreshBookingTable());
        approveButton.addActionListener(e -> handleApproveBooking());
        cancelButton.addActionListener(e -> handleCancelBooking());
        completeButton.addActionListener(e -> handleCompleteBooking());

        buttonPanel.add(refreshButton);
        buttonPanel.add(approveButton);
        buttonPanel.add(cancelButton);
        buttonPanel.add(completeButton);
        panel.add(buttonPanel, BorderLayout.NORTH);

        // 中间预约表格
        bookingTable = new JTable(bookingTableModel);
        UIStyleUtil.styleTable(bookingTable, UIStyleUtil.THEME_BLUE);
        panel.add(new JScrollPane(bookingTable), BorderLayout.CENTER);

        // 初始化时刷新表格
        refreshBookingTable();

        return panel;
    }

    /**
     * 刷新预约表格
     */
    private void refreshBookingTable() {
        try {
            List<Booking> bookings = coachService.listBookingsForCoach(getCoachId());
            bookingTableModel.setRowCount(0);
            for (Booking booking : bookings) {
                // 获取时段描述
                String timeSlotDesc = "";
                try {
                    TimeSlot timeSlot = timeSlotService.getTimeSlotById(booking.getTimeSlotId());
                    if (timeSlot != null) {
                        timeSlotDesc = timeSlot.getStartTime() + "-" + timeSlot.getEndTime();
                    }
                } catch (Exception ignored) {}

                // 获取学员姓名
                String studentName = "";
                try {
                    Student student = studentService.getStudentProfile(booking.getStudentId());
                    if (student != null) {
                        studentName = student.getName();
                    }
                } catch (Exception ignored) {}

                // 获取安排类型描述
                String bookingTypeDesc = "APPLICATION".equals(booking.getArrangementType()) ? "学员申请" : "管理员安排";

                bookingTableModel.addRow(new Object[]{
                        booking.getBookingId(),
                        booking.getStudentId(),
                        studentName,
                        booking.getApplyCarType() + "/" + booking.getApplySubject(),
                        booking.getBookingDate(),
                        timeSlotDesc,
                        bookingTypeDesc,
                        translateBookingStatus(booking.getStatus())
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "查询失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 处理审核通过
     */
    private void handleApproveBooking() {
        int selectedRow = bookingTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一条预约", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = bookingTable.convertRowIndexToModel(selectedRow);
        String bookingId = (String) bookingTableModel.getValueAt(modelRow, 0);
        String currentStatus = (String) bookingTableModel.getValueAt(modelRow, 7);

        // 检查当前状态是否为待审核
        if (!"待审核".equals(currentStatus)) {
            JOptionPane.showMessageDialog(this, "只有待审核的预约才能审核通过", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            coachService.approveBookingByCoach(getCoachId(), bookingId);
            JOptionPane.showMessageDialog(this, "审核通过成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            refreshBookingTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "审核失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 处理取消预约
     */
    private void handleCancelBooking() {
        int selectedRow = bookingTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一条预约", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = bookingTable.convertRowIndexToModel(selectedRow);
        String bookingId = (String) bookingTableModel.getValueAt(modelRow, 0);
        String currentStatus = (String) bookingTableModel.getValueAt(modelRow, 7);

        // 检查当前状态
        if ("已完成".equals(currentStatus)) {
            JOptionPane.showMessageDialog(this, "已完成预约不能由教练取消，请联系管理员处理", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if ("已取消".equals(currentStatus)) {
            JOptionPane.showMessageDialog(this, "该预约已取消", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            coachService.cancelBookingByCoach(getCoachId(), bookingId);
            JOptionPane.showMessageDialog(this, "取消预约成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            refreshBookingTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "取消失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 处理标记完成
     */
    private void handleCompleteBooking() {
        int selectedRow = bookingTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一条预约", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = bookingTable.convertRowIndexToModel(selectedRow);
        String bookingId = (String) bookingTableModel.getValueAt(modelRow, 0);
        String currentStatus = (String) bookingTableModel.getValueAt(modelRow, 7);
        String applySubject = (String) bookingTableModel.getValueAt(modelRow, 3);

        // 检查当前状态
        if (!"已通过".equals(currentStatus)) {
            if ("待审核".equals(currentStatus)) {
                JOptionPane.showMessageDialog(this, "待审核预约请先审核通过", "提示", JOptionPane.WARNING_MESSAGE);
            } else if ("已取消".equals(currentStatus)) {
                JOptionPane.showMessageDialog(this, "已取消预约不能完成", "提示", JOptionPane.WARNING_MESSAGE);
            } else if ("已完成".equals(currentStatus)) {
                JOptionPane.showMessageDialog(this, "该预约已完成", "提示", JOptionPane.WARNING_MESSAGE);
            }
            return;
        }

        // 获取原始学时（从时段计算）
        double originalHours = 0;
        String subject = "";
        try {
            Booking booking = coachService.listBookingsForCoach(getCoachId()).stream()
                    .filter(b -> bookingId.equals(b.getBookingId()))
                    .findFirst()
                    .orElse(null);
            if (booking != null) {
                TimeSlot timeSlot = timeSlotService.getTimeSlotById(booking.getTimeSlotId());
                if (timeSlot != null) {
                    originalHours = coachService.calculateHours(timeSlot.getStartTime(), timeSlot.getEndTime());
                }
                subject = booking.getApplySubject();
                if (subject == null || subject.trim().isEmpty()) {
                    subject = applySubject != null ? applySubject.split("/")[1] : "";
                }
            }
        } catch (Exception ignored) {}

        // 显示录入学时窗口
        showCompleteBookingDialog(bookingId, originalHours, subject);
    }

    /**
     * 显示完成预约对话框
     */
    private void showCompleteBookingDialog(String bookingId, double originalHours, String subject) {
        JTextField originalHoursField = new JTextField(String.format("%.1f", originalHours));
        originalHoursField.setEditable(false);

        JTextField subjectField = new JTextField(subject);
        subjectField.setEditable(false);

        JComboBox<String> practiceTypeCombo = new JComboBox<>(new String[]{
                "普通练车", "夜间练车", "节假日练车", "模拟考场"
        });
        practiceTypeCombo.setSelectedIndex(0);

        JPanel inputPanel = new JPanel(new GridLayout(3, 2, 8, 8));
        inputPanel.add(new JLabel("原始学时（小时）："));
        inputPanel.add(originalHoursField);
        inputPanel.add(new JLabel("练车科目："));
        inputPanel.add(subjectField);
        inputPanel.add(new JLabel("练车类型："));
        inputPanel.add(practiceTypeCombo);

        int result = JOptionPane.showConfirmDialog(
                this,
                inputPanel,
                "录入学时信息",
                JOptionPane.OK_CANCEL_OPTION
        );

        if (result == JOptionPane.OK_OPTION) {
            String practiceType = (String) practiceTypeCombo.getSelectedItem();
            try {
                coachService.completeBookingByCoach(getCoachId(), bookingId, practiceType);
                JOptionPane.showMessageDialog(this, "完成预约成功，学时已录入", "成功", JOptionPane.INFORMATION_MESSAGE);
                refreshBookingTable();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "完成失败", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * 创建我的时段管理面板
     */
    private JPanel createMyTimeSlotPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(5, 5, 5, 5);

        // 上方：平台可选时段
        JPanel topSection = new JPanel(new BorderLayout(5, 5));
        topSection.add(new JLabel("平台可选时段（仅显示已启用时段）"), BorderLayout.NORTH);
        platformTimeSlotTable = new JTable(platformTimeSlotTableModel);
        UIStyleUtil.styleTable(platformTimeSlotTable, UIStyleUtil.THEME_CYAN);
        JScrollPane platformScrollPane = new JScrollPane(platformTimeSlotTable);
        platformScrollPane.setBorder(BorderFactory.createTitledBorder("平台可选时段"));
        topSection.add(platformScrollPane, BorderLayout.CENTER);
        gbc.gridy = 0;
        gbc.weighty = 1.0;
        panel.add(topSection, gbc);

        // 中间：按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 8));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("操作"));
        JButton enableButton = new JButton("设为可用");
        JButton disableButton = new JButton("取消可用");
        JButton refreshButton = new JButton("刷新");
        enableButton.addActionListener(e -> setTimeSlotAvailable());
        disableButton.addActionListener(e -> setTimeSlotUnavailable());
        refreshButton.addActionListener(e -> {
            refreshPlatformTimeSlots();
            refreshMyTimeSlots();
        });
        buttonPanel.add(enableButton);
        buttonPanel.add(disableButton);
        buttonPanel.add(refreshButton);
        gbc.gridy = 1;
        gbc.weighty = 0.0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(buttonPanel, gbc);

        // 下方：我的可用时段
        JPanel bottomSection = new JPanel(new BorderLayout(5, 5));
        bottomSection.add(new JLabel("我的可用时段"), BorderLayout.NORTH);
        myTimeSlotTable = new JTable(myTimeSlotTableModel);
        UIStyleUtil.styleTable(myTimeSlotTable, UIStyleUtil.THEME_GREEN);
        JScrollPane myScrollPane = new JScrollPane(myTimeSlotTable);
        myScrollPane.setBorder(BorderFactory.createTitledBorder("我的可用时段"));
        bottomSection.add(myScrollPane, BorderLayout.CENTER);
        gbc.gridy = 2;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(bottomSection, gbc);

        refreshPlatformTimeSlots();
        refreshMyTimeSlots();

        return panel;
    }

    private void refreshPlatformTimeSlots() {
        try {
            List<TimeSlot> slots = coachTimeSlotService.listEnabledPlatformTimeSlots();
            platformTimeSlotTableModel.setRowCount(0);
            for (TimeSlot slot : slots) {
                platformTimeSlotTableModel.addRow(new Object[]{
                        slot.getTimeSlotId(),
                        slot.getSlotDate() != null ? slot.getSlotDate() : "",
                        slot.getStartTime(),
                        slot.getEndTime(),
                        slot.getWeekday(),
                        translateTimeSlotStatus(slot.getStatus())
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "查询失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshMyTimeSlots() {
        try {
            List<TimeSlot> slots = coachTimeSlotService.listAvailableTimeSlotsByCoachId(getCoachId());
            myTimeSlotTableModel.setRowCount(0);
            for (TimeSlot slot : slots) {
                myTimeSlotTableModel.addRow(new Object[]{
                        slot.getTimeSlotId(),
                        slot.getSlotDate() != null ? slot.getSlotDate() : "",
                        slot.getStartTime(),
                        slot.getEndTime(),
                        slot.getWeekday(),
                        translateTimeSlotStatus(slot.getStatus())
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "查询失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setTimeSlotAvailable() {
        int selectedRow = platformTimeSlotTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个平台时段", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = platformTimeSlotTable.convertRowIndexToModel(selectedRow);
        String timeSlotId = platformTimeSlotTableModel.getValueAt(modelRow, 0).toString();
        try {
            coachTimeSlotService.enableTimeSlotForCoach(getCoachId(), timeSlotId);
            JOptionPane.showMessageDialog(this, "设置可用时段成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            refreshPlatformTimeSlots();
            refreshMyTimeSlots();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "设置失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setTimeSlotUnavailable() {
        int selectedRow = myTimeSlotTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一个已开放时段", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = myTimeSlotTable.convertRowIndexToModel(selectedRow);
        String timeSlotId = myTimeSlotTableModel.getValueAt(modelRow, 0).toString();

        try {
            int activeCount = bookingService.countActiveBookingsByCoachAndTimeSlot(getCoachId(), timeSlotId);
            if (activeCount > 0) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "该时段下存在 " + activeCount + " 条待审核或已通过预约，取消可用后不会影响已有预约，但该时段将不能被新预约。是否继续？",
                        "确认取消", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "检查预约状态失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            coachTimeSlotService.disableTimeSlotForCoach(getCoachId(), timeSlotId);
            JOptionPane.showMessageDialog(this, "取消可用时段成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            refreshPlatformTimeSlots();
            refreshMyTimeSlots();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "取消失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String translateTimeSlotStatus(String status) {
        if ("ACTIVE".equals(status)) {
            return "启用";
        } else if ("DISABLED".equals(status)) {
            return "停用";
        } else if ("AVAILABLE".equals(status)) {
            return "可用";
        } else if ("UNAVAILABLE".equals(status)) {
            return "不可用";
        }
        return status;
    }

    private String translateBookingStatus(String status) {
        if ("PENDING".equals(status)) {
            return "待审核";
        } else if ("APPROVED".equals(status)) {
            return "已通过";
        } else if ("CANCELLED".equals(status)) {
            return "已取消";
        } else if ("COMPLETED".equals(status)) {
            return "已完成";
        }
        return status;
    }

    private void logout() {
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
