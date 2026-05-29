package driving.view.swing;

import driving.exception.BusinessException;
import driving.model.Booking;
import driving.model.Coach;
import driving.model.TimeSlot;
import driving.model.HourRecord;
import driving.model.Student;
import driving.model.User;
import driving.service.AdminService;
import driving.service.BookingService;
import driving.service.CoachService;
import driving.service.CoachTimeSlotService;
import driving.service.StudentService;
import driving.service.TimeSlotService;
import driving.util.UIStyleUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * 管理员 Swing 窗口
 */
public class AdminFrame extends JFrame {
    private final AdminService adminService = new AdminService();
    private final StudentService studentService = new StudentService();
    private final CoachService coachService = new CoachService();
    private final CoachTimeSlotService coachTimeSlotService = new CoachTimeSlotService();
    private final TimeSlotService timeSlotService = new TimeSlotService();
    private final BookingService bookingService = new BookingService();
    @SuppressWarnings("unused")
    private final User currentUser;

    private final DefaultTableModel studentTableModel = new DefaultTableModel(
            new Object[]{"学员编号", "姓名", "目标准驾车型", "当前科目", "有效学时", "账号状态"}, 0);
    private final DefaultTableModel coachTableModel = new DefaultTableModel(
            new Object[]{"教练编号", "姓名", "执教车型", "可教授科目", "账号状态"}, 0);
    private final DefaultTableModel bookingTableModel = new DefaultTableModel(
            new Object[]{"预约编号", "学员编号", "教练编号", "申请车型/科目", "预约日期", "预约时段", "安排类型", "状态"}, 0);
    private final DefaultTableModel hourRecordTableModel = new DefaultTableModel(
            new Object[]{"记录编号", "学员编号", "教练编号", "练车日期", "科目", "原始学时", "有效学时"}, 0);
    private final DefaultTableModel timeSlotTableModel = new DefaultTableModel(
            new Object[]{"时段编号", "日期", "星期", "开始时间", "结束时间", "状态"}, 0);
    private JTable timeSlotTable;
    private DefaultTableModel availableSlotsModel;
    private DefaultTableModel coachSlotsModel;
    private String currentCoachIdForSlots;
    
    // 学员预约视角相关组件
    private final DefaultTableModel studentBookingTableModel = new DefaultTableModel(
            new Object[]{"预约编号", "教练", "申请车型/科目", "预约日期", "预约时段", "安排类型", "状态"}, 0);
    private JComboBox<StudentComboItem> studentBookingCombo;
    
    // 教练预约视角相关组件
    private final DefaultTableModel coachBookingTableModel = new DefaultTableModel(
            new Object[]{"预约编号", "学员", "申请车型/科目", "预约日期", "预约时段", "安排类型", "状态"}, 0);
    private JComboBox<CoachComboItem> coachBookingCombo;
    
    // 练车时段管理相关组件
    private JComboBox<String> coachTimeSlotCombo;

    public AdminFrame(User currentUser) {
        this.currentUser = currentUser;
        setTitle("管理员端 - 驾校学员练车预约管理系统");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // 设置窗口背景
        getContentPane().setBackground(UIStyleUtil.BG_COLOR);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBackground(UIStyleUtil.BG_COLOR);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 10));
        JLabel userLabel = new JLabel("当前用户：" + (currentUser == null ? "管理员" : currentUser.getName()));
        userLabel.setFont(UIStyleUtil.NORMAL_FONT);
        userLabel.setForeground(UIStyleUtil.TEXT_COLOR);
        topPanel.add(userLabel);
        add(topPanel, BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UIStyleUtil.NORMAL_FONT);
        tabbedPane.setBackground(UIStyleUtil.BG_COLOR);
        tabbedPane.setForeground(UIStyleUtil.TEXT_COLOR);
        tabbedPane.addTab("学员管理", createStudentManagementPanel());
        tabbedPane.addTab("教练管理", createCoachManagementPanel());
        tabbedPane.addTab("预约信息管理", createBookingListPanel());
        tabbedPane.addTab("学时记录管理", createHourRecordPanel());
        tabbedPane.addTab("练车时段管理", createTimeSlotPanel());
        tabbedPane.addTab("密码重置", createPasswordResetPanel());
        
        tabbedPane.addChangeListener(e -> {
            int selectedIndex = tabbedPane.getSelectedIndex();
            if (selectedIndex == 2) {
                refreshBookingTable();
            } else if (selectedIndex == 3) {
                refreshHourRecords();
            } else if (selectedIndex == 4) {
                refreshTimeSlots();
            }
        });
        
        add(tabbedPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setBackground(UIStyleUtil.BG_COLOR);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 15, 15));
        JButton logoutButton = new JButton("退出登录");
        UIStyleUtil.styleButton(logoutButton);
        logoutButton.addActionListener(e -> logout());
        bottomPanel.add(logoutButton);
        add(bottomPanel, BorderLayout.SOUTH);

        refreshStudents();
        refreshCoaches();
    }

    private JPanel createStudentManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIStyleUtil.BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTable table = new JTable(studentTableModel);
        UIStyleUtil.styleTable(table, UIStyleUtil.THEME_BLUE);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton addButton = new JButton("添加学员");
        UIStyleUtil.styleButton(addButton);
        addButton.addActionListener(e -> {
            JTextField studentIdField = new JTextField();
            JTextField nameField = new JTextField();
            JTextField targetCarTypeField = new JTextField();

            JPanel inputPanel = new JPanel(new GridLayout(3, 2, 8, 8));
            inputPanel.add(new JLabel("学员编号："));
            inputPanel.add(studentIdField);
            inputPanel.add(new JLabel("姓名："));
            inputPanel.add(nameField);
            inputPanel.add(new JLabel("目标车型："));
            inputPanel.add(targetCarTypeField);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    inputPanel,
                    "添加学员",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {
                String studentId = studentIdField.getText().trim();
                String name = nameField.getText().trim();
                String targetCarType = targetCarTypeField.getText().trim();
                if (studentId.isEmpty() || name.isEmpty() || targetCarType.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "请完整填写学员信息", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                try {
                    Student student = new Student();
                    student.setStudentId(studentId);
                    student.setName(name);
                    student.setTargetCarType(targetCarType);
                    student.setCurrentCarType("");
                    student.setCurrentSubject("科目一");
                    student.setTotalEffectiveHours(0.0);
                    student.setStudyStatus("学习中");
                    student.setTotalPracticeCount(0);
                    student.setLastPracticeTime(null);
                    adminService.addStudent(student);
                    JOptionPane.showMessageDialog(this, "添加学员成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    refreshStudents();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "添加失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton updateButton = new JButton("修改学员");
        UIStyleUtil.styleButton(updateButton);
        updateButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请先选择一名学员", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String studentId = (String) studentTableModel.getValueAt(selectedRow, 0);
            String currentName = (String) studentTableModel.getValueAt(selectedRow, 1);
            String currentTargetCarType = (String) studentTableModel.getValueAt(selectedRow, 2);
            String currentSubject = (String) studentTableModel.getValueAt(selectedRow, 3);
            Double currentHours = (Double) studentTableModel.getValueAt(selectedRow, 4);

            JTextField studentIdField = new JTextField(studentId);
            studentIdField.setEditable(false);
            JTextField nameField = new JTextField(currentName);
            JComboBox<String> targetCarTypeCombo = new JComboBox<>(new String[]{"C1", "C2"});
            targetCarTypeCombo.setSelectedItem(currentTargetCarType);
            JComboBox<String> subjectCombo = new JComboBox<>(new String[]{"科目一", "科目二", "科目三", "科目四"});
            subjectCombo.setSelectedItem(currentSubject);
            JTextField hoursField = new JTextField(currentHours != null ? currentHours.toString() : "0.0");

            JPanel inputPanel = new JPanel(new GridLayout(5, 2, 8, 8));
            inputPanel.add(new JLabel("学员编号："));
            inputPanel.add(studentIdField);
            inputPanel.add(new JLabel("姓名："));
            inputPanel.add(nameField);
            inputPanel.add(new JLabel("目标准驾车型："));
            inputPanel.add(targetCarTypeCombo);
            inputPanel.add(new JLabel("当前科目："));
            inputPanel.add(subjectCombo);
            inputPanel.add(new JLabel("有效学时："));
            inputPanel.add(hoursField);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    inputPanel,
                    "修改学员信息",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {
                String name = nameField.getText().trim();
                String targetCarType = (String) targetCarTypeCombo.getSelectedItem();
                String currentSubjectNew = (String) subjectCombo.getSelectedItem();
                
                Double totalEffectiveHours;
                try {
                    totalEffectiveHours = Double.parseDouble(hoursField.getText().trim());
                    if (totalEffectiveHours < 0) {
                        JOptionPane.showMessageDialog(this, "有效学时必须大于等于0", "输入错误", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "有效学时必须是数字", "输入错误", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (name.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "姓名不能为空", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                // 检查信息是否发生变化
                if (name.equals(currentName) && 
                    targetCarType.equals(currentTargetCarType) && 
                    currentSubjectNew.equals(currentSubject) && 
                    totalEffectiveHours.equals(currentHours)) {
                    JOptionPane.showMessageDialog(this, "信息未发生变化", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                try {
                    adminService.updateStudent(studentId, name, targetCarType, currentSubjectNew, totalEffectiveHours);
                    JOptionPane.showMessageDialog(this, "修改学员成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    refreshStudents();
                    refreshAllStudentRelatedViews(studentId);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "修改失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton deleteButton = new JButton("删除学员");
        UIStyleUtil.styleDangerButton(deleteButton);
        deleteButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请先选择一条记录", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String studentId = (String) studentTableModel.getValueAt(selectedRow, 0);
            String studentName = (String) studentTableModel.getValueAt(selectedRow, 1);

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "确认删除学员 " + studentName + "（编号：" + studentId + "）？",
                    "确认删除",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    adminService.deleteStudent(studentId);
                    JOptionPane.showMessageDialog(this, "删除学员成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    refreshStudents();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "删除失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton refreshButton = new JButton("刷新列表");
        UIStyleUtil.styleButton(refreshButton);
        refreshButton.addActionListener(e -> refreshStudents());

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionPanel.add(addButton);
        actionPanel.add(updateButton);
        actionPanel.add(deleteButton);
        actionPanel.add(refreshButton);
        panel.add(actionPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createCoachManagementPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIStyleUtil.BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTable table = new JTable(coachTableModel);
        UIStyleUtil.styleTable(table, UIStyleUtil.THEME_GREEN);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton addButton = new JButton("添加教练");
        addButton.addActionListener(e -> {
            JTextField coachIdField = new JTextField();
            JTextField nameField = new JTextField();
            
            // 执教车型改为多选
            JCheckBox carTypeC1Box = new JCheckBox("C1");
            JCheckBox carTypeC2Box = new JCheckBox("C2");
            
            JCheckBox subject1Box = new JCheckBox("科目一");
            JCheckBox subject2Box = new JCheckBox("科目二");
            JCheckBox subject3Box = new JCheckBox("科目三");
            JCheckBox subject4Box = new JCheckBox("科目四");
            subject2Box.setSelected(true);
            subject3Box.setSelected(true);

            JPanel inputPanel = new JPanel(new GridLayout(6, 2, 8, 8));
            inputPanel.add(new JLabel("教练编号："));
            inputPanel.add(coachIdField);
            inputPanel.add(new JLabel("姓名："));
            inputPanel.add(nameField);
            inputPanel.add(new JLabel("执教车型："));
            JPanel carTypePanel = new JPanel(new GridLayout(1, 2));
            carTypePanel.add(carTypeC1Box);
            carTypePanel.add(carTypeC2Box);
            inputPanel.add(carTypePanel);
            inputPanel.add(new JLabel("可教授科目："));
            JPanel subjectPanel = new JPanel(new GridLayout(2, 2));
            subjectPanel.add(subject1Box);
            subjectPanel.add(subject2Box);
            subjectPanel.add(subject3Box);
            subjectPanel.add(subject4Box);
            inputPanel.add(subjectPanel);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    inputPanel,
                    "添加教练",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {
                String coachId = coachIdField.getText().trim();
                String name = nameField.getText().trim();
                
                // 收集选中的执教车型
                StringBuilder carTypeBuilder = new StringBuilder();
                if (carTypeC1Box.isSelected()) carTypeBuilder.append("C1,");
                if (carTypeC2Box.isSelected()) carTypeBuilder.append("C2,");
                String teachCarType = carTypeBuilder.length() > 0 ? carTypeBuilder.substring(0, carTypeBuilder.length() - 1) : "";
                
                StringBuilder subjectsBuilder = new StringBuilder();
                if (subject1Box.isSelected()) subjectsBuilder.append("科目一,");
                if (subject2Box.isSelected()) subjectsBuilder.append("科目二,");
                if (subject3Box.isSelected()) subjectsBuilder.append("科目三,");
                if (subject4Box.isSelected()) subjectsBuilder.append("科目四,");
                
                String availableSubjects = subjectsBuilder.length() > 0 ? subjectsBuilder.substring(0, subjectsBuilder.length() - 1) : "";

                if (coachId.isEmpty() || name.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "教练编号和姓名不能为空", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                if (teachCarType.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "请至少选择一个执教车型", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                if (availableSubjects.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "请至少选择一个可教授科目", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                try {
                    Coach coach = new Coach();
                    coach.setCoachId(coachId);
                    coach.setName(name);
                    coach.setTeachCarType(teachCarType);
                    coach.setAvailableSubjects(availableSubjects);
                    coach.setUnavailableTime("");
                    adminService.addCoach(coach);
                    JOptionPane.showMessageDialog(this, "添加教练成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    refreshCoaches();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "添加失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton editButton = new JButton("修改教练");
        editButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请先选择一条记录", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String coachId = (String) coachTableModel.getValueAt(selectedRow, 0);
            String name = (String) coachTableModel.getValueAt(selectedRow, 1);
            String teachCarType = (String) coachTableModel.getValueAt(selectedRow, 2);
            String availableSubjects = (String) coachTableModel.getValueAt(selectedRow, 3);

            JTextField coachIdField = new JTextField(coachId);
            coachIdField.setEditable(false);
            JTextField nameField = new JTextField(name);
            
            // 执教车型改为多选，并根据已有值回显
            JCheckBox carTypeC1Box = new JCheckBox("C1");
            JCheckBox carTypeC2Box = new JCheckBox("C2");
            if (teachCarType != null) {
                carTypeC1Box.setSelected(teachCarType.contains("C1"));
                carTypeC2Box.setSelected(teachCarType.contains("C2"));
            }
            
            JCheckBox subject1Box = new JCheckBox("科目一");
            JCheckBox subject2Box = new JCheckBox("科目二");
            JCheckBox subject3Box = new JCheckBox("科目三");
            JCheckBox subject4Box = new JCheckBox("科目四");
            
            if (availableSubjects != null) {
                subject1Box.setSelected(availableSubjects.contains("科目一"));
                subject2Box.setSelected(availableSubjects.contains("科目二"));
                subject3Box.setSelected(availableSubjects.contains("科目三"));
                subject4Box.setSelected(availableSubjects.contains("科目四"));
            }

            JPanel inputPanel = new JPanel(new GridLayout(6, 2, 8, 8));
            inputPanel.add(new JLabel("教练编号："));
            inputPanel.add(coachIdField);
            inputPanel.add(new JLabel("姓名："));
            inputPanel.add(nameField);
            inputPanel.add(new JLabel("执教车型："));
            JPanel carTypePanel = new JPanel(new GridLayout(1, 2));
            carTypePanel.add(carTypeC1Box);
            carTypePanel.add(carTypeC2Box);
            inputPanel.add(carTypePanel);
            inputPanel.add(new JLabel("可教授科目："));
            JPanel subjectPanel = new JPanel(new GridLayout(2, 2));
            subjectPanel.add(subject1Box);
            subjectPanel.add(subject2Box);
            subjectPanel.add(subject3Box);
            subjectPanel.add(subject4Box);
            inputPanel.add(subjectPanel);

            int result = JOptionPane.showConfirmDialog(
                    this,
                    inputPanel,
                    "修改教练信息",
                    JOptionPane.OK_CANCEL_OPTION
            );

            if (result == JOptionPane.OK_OPTION) {
                String newName = nameField.getText().trim();
                
                // 收集选中的执教车型
                StringBuilder carTypeBuilder = new StringBuilder();
                if (carTypeC1Box.isSelected()) carTypeBuilder.append("C1,");
                if (carTypeC2Box.isSelected()) carTypeBuilder.append("C2,");
                String newTeachCarType = carTypeBuilder.length() > 0 ? carTypeBuilder.substring(0, carTypeBuilder.length() - 1) : "";
                
                StringBuilder subjectsBuilder = new StringBuilder();
                if (subject1Box.isSelected()) subjectsBuilder.append("科目一,");
                if (subject2Box.isSelected()) subjectsBuilder.append("科目二,");
                if (subject3Box.isSelected()) subjectsBuilder.append("科目三,");
                if (subject4Box.isSelected()) subjectsBuilder.append("科目四,");
                
                String newAvailableSubjects = subjectsBuilder.length() > 0 ? subjectsBuilder.substring(0, subjectsBuilder.length() - 1) : "";

                if (newName.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "姓名不能为空", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                if (newTeachCarType.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "请至少选择一个执教车型", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                
                if (newAvailableSubjects.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "请至少选择一个可教授科目", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                try {
                    Coach coach = new Coach();
                    coach.setCoachId(coachId);
                    coach.setName(newName);
                    coach.setTeachCarType(newTeachCarType);
                    coach.setAvailableSubjects(newAvailableSubjects);
                    coach.setUnavailableTime("");
                    adminService.updateCoach(coach);
                    JOptionPane.showMessageDialog(this, "修改教练信息成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    refreshCoaches();
                    refreshAllCoachRelatedViews(coachId);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "修改失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton enableButton = new JButton("启用账号");
        enableButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请先选择一条记录", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String coachId = (String) coachTableModel.getValueAt(selectedRow, 0);
            String coachName = (String) coachTableModel.getValueAt(selectedRow, 1);

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "确认启用教练 " + coachName + "（编号：" + coachId + "）的账号？",
                    "确认启用",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    adminService.enableUser(coachId);
                    JOptionPane.showMessageDialog(this, "启用账号成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    refreshCoaches();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "启用失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton disableButton = new JButton("停用账号");
        disableButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请先选择一条记录", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String coachId = (String) coachTableModel.getValueAt(selectedRow, 0);
            String coachName = (String) coachTableModel.getValueAt(selectedRow, 1);

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "确认停用教练 " + coachName + "（编号：" + coachId + "）的账号？\n停用后该账号将无法登录系统。",
                    "确认停用",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    adminService.disableUser(coachId);
                    JOptionPane.showMessageDialog(this, "停用账号成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    refreshCoaches();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "停用失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton refreshButton = new JButton("刷新列表");
        UIStyleUtil.styleButton(refreshButton);
        refreshButton.addActionListener(e -> refreshCoaches());

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionPanel.add(addButton);
        actionPanel.add(editButton);
        actionPanel.add(enableButton);
        actionPanel.add(disableButton);
        actionPanel.add(refreshButton);
        panel.add(actionPanel, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * 账号下拉框项，用于存储账号ID和显示名称
     */
    private class AccountItem {
        private String accountId;
        private String displayName;
        
        public AccountItem(String accountId, String displayName) {
            this.accountId = accountId;
            this.displayName = displayName;
        }
        
        public String getAccountId() {
            return accountId;
        }
        
        @Override
        public String toString() {
            return displayName;
        }
    }
    
    private JPanel createPasswordResetPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIStyleUtil.BG_COLOR);
        
        // 创建卡片式表单面板
        JPanel cardPanel = new JPanel(new BorderLayout(10, 15));
        cardPanel.setBackground(UIStyleUtil.PANEL_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIStyleUtil.BORDER_COLOR),
                BorderFactory.createEmptyBorder(20, 30, 25, 30)
        ));
        cardPanel.setPreferredSize(new Dimension(500, 280));
        
        // 模块标题
        JLabel titleLabel = new JLabel("密码重置");
        titleLabel.setFont(UIStyleUtil.BOLD_FONT);
        titleLabel.setForeground(UIStyleUtil.TEXT_COLOR);
        JPanel titlePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        titlePanel.setBackground(UIStyleUtil.PANEL_BG);
        titlePanel.add(titleLabel);
        
        // 表单区域
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UIStyleUtil.PANEL_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new java.awt.Insets(8, 5, 8, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // 账号类型
        JLabel roleLabel = new JLabel("账号类型：");
        roleLabel.setFont(UIStyleUtil.NORMAL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(roleLabel, gbc);
        
        String[] roleOptions = {"学员", "教练", "管理员"};
        JComboBox<String> roleComboBox = new JComboBox<>(roleOptions);
        UIStyleUtil.styleComboBox(roleComboBox);
        roleComboBox.setPreferredSize(new Dimension(220, 32));
        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        formPanel.add(roleComboBox, gbc);
        
        // 账号（下拉框）
        JLabel accountLabel = new JLabel("账号：");
        accountLabel.setFont(UIStyleUtil.NORMAL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(accountLabel, gbc);
        
        JComboBox<AccountItem> accountComboBox = new JComboBox<>();
        UIStyleUtil.styleComboBox(accountComboBox);
        accountComboBox.setPreferredSize(new Dimension(220, 32));
        gbc.gridx = 1;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(accountComboBox, gbc);
        
        // 新密码
        JLabel passwordLabel = new JLabel("新密码：");
        passwordLabel.setFont(UIStyleUtil.NORMAL_FONT);
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        formPanel.add(passwordLabel, gbc);
        
        JPasswordField newPasswordField = new JPasswordField();
        UIStyleUtil.styleTextField(newPasswordField);
        newPasswordField.setPreferredSize(new Dimension(220, 32));
        gbc.gridx = 1;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(newPasswordField, gbc);
        
        // 刷新账号下拉框方法
        Runnable refreshAccountComboBox = () -> {
            accountComboBox.removeAllItems();
            String roleText = (String) roleComboBox.getSelectedItem();
            String role = "";
            switch (roleText) {
                case "学员":
                    role = "STUDENT";
                    break;
                case "教练":
                    role = "COACH";
                    break;
                case "管理员":
                    role = "ADMIN";
                    break;
            }
            try {
                java.util.List<java.util.Map<String, String>> accounts = adminService.listResettableAccounts(role);
                for (java.util.Map<String, String> account : accounts) {
                    accountComboBox.addItem(new AccountItem(account.get("accountId"), account.get("displayName")));
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "加载账号列表失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        };
        
        // 账号类型变化时刷新账号下拉框
        roleComboBox.addActionListener(e -> refreshAccountComboBox.run());
        
        // 初始化时加载学员账号
        refreshAccountComboBox.run();
        
        // 按钮区域
        JButton resetButton = new JButton("重置密码");
        resetButton.setPreferredSize(new Dimension(120, 32));
        UIStyleUtil.styleButton(resetButton);
        resetButton.addActionListener(e -> {
            String roleText = (String) roleComboBox.getSelectedItem();
            AccountItem selectedAccount = (AccountItem) accountComboBox.getSelectedItem();
            String newPassword = new String(newPasswordField.getPassword()).trim();

            // 转换角色显示文本为后台角色值
            String role = "";
            switch (roleText) {
                case "学员":
                    role = "STUDENT";
                    break;
                case "教练":
                    role = "COACH";
                    break;
                case "管理员":
                    role = "ADMIN";
                    break;
            }

            if (selectedAccount == null) {
                JOptionPane.showMessageDialog(this, "请选择要重置密码的账号", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String account = selectedAccount.getAccountId();
            String displayName = selectedAccount.toString();
            
            if (newPassword.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请输入新密码", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "确认将" + roleText + "账号 " + displayName + " 的密码重置为 '" + newPassword + "'？",
                    "确认重置",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    adminService.resetPassword(role, account, newPassword);
                    JOptionPane.showMessageDialog(this, "密码重置成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    newPasswordField.setText("");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "重置失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actionPanel.setBackground(UIStyleUtil.PANEL_BG);
        actionPanel.add(resetButton);

        cardPanel.add(titlePanel, BorderLayout.NORTH);
        cardPanel.add(formPanel, BorderLayout.CENTER);
        cardPanel.add(actionPanel, BorderLayout.SOUTH);
        
        // 将卡片居中
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 60));
        centerPanel.setBackground(UIStyleUtil.BG_COLOR);
        centerPanel.add(cardPanel);
        
        panel.add(centerPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createBookingListPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        
        // 创建垂直分割面板
        JSplitPane verticalSplitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        verticalSplitPane.setResizeWeight(0.55); // 上半部分占55%
        
        // 上半部分：全局预约信息管理
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(UIStyleUtil.BG_COLOR);
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTable table = new JTable(bookingTableModel);
        UIStyleUtil.styleTable(table, UIStyleUtil.THEME_PURPLE);
        topPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshButton = new JButton("刷新预约");
        refreshButton.addActionListener(e -> refreshAllBookingTables());

        JButton addButton = new JButton("添加预约");
        addButton.addActionListener(e -> {
            JDialog dialog = new JDialog(this, "添加预约（直接安排练车）", true);
            dialog.setLayout(new BorderLayout());
            dialog.setSize(450, 280);
            dialog.setLocationRelativeTo(this);

            JPanel inputPanel = new JPanel(new GridLayout(4, 2, 8, 12));
            
            JComboBox<StudentComboItem> studentCombo = new JComboBox<>();
            JComboBox<String> coachCombo = new JComboBox<>();
            JComboBox<TimeSlot> timeSlotCombo = new JComboBox<>();
            JComboBox<String> statusCombo = new JComboBox<>(new String[]{"已通过", "待审核"});
            statusCombo.setSelectedItem("已通过");

            inputPanel.add(new JLabel("选择学员："));
            inputPanel.add(studentCombo);
            inputPanel.add(new JLabel("选择教练："));
            inputPanel.add(coachCombo);
            inputPanel.add(new JLabel("可用时段："));
            inputPanel.add(timeSlotCombo);
            inputPanel.add(new JLabel("预约状态："));
            inputPanel.add(statusCombo);

            loadStudentComboBox(studentCombo);
            refreshCoachComboBoxForBooking(coachCombo, null);

            // 学员选择变化时，刷新教练下拉框
            studentCombo.addActionListener(evt -> {
                StudentComboItem selectedStudent = (StudentComboItem) studentCombo.getSelectedItem();
                String studentId = selectedStudent != null ? selectedStudent.getStudentId() : null;
                refreshCoachComboBoxForBooking(coachCombo, studentId);
                timeSlotCombo.removeAllItems();
            });

            coachCombo.addActionListener(evt -> {
                String selectedCoach = (String) coachCombo.getSelectedItem();
                if (selectedCoach != null && !selectedCoach.isEmpty()) {
                    String coachId = selectedCoach.split(" ")[0];
                    refreshTimeSlotComboBoxForBooking(coachId, timeSlotCombo);
                } else {
                    timeSlotCombo.removeAllItems();
                }
            });

            // 初始化时，如果教练下拉框有选中项，自动加载可用时段
            if (coachCombo.getItemCount() > 0) {
                String defaultCoach = (String) coachCombo.getSelectedItem();
                if (defaultCoach != null && !defaultCoach.isEmpty()) {
                    String defaultCoachId = defaultCoach.split(" ")[0];
                    refreshTimeSlotComboBoxForBooking(defaultCoachId, timeSlotCombo);
                }
            }

            JButton confirmButton = new JButton("确认添加");
            JButton cancelButton = new JButton("取消");
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.add(confirmButton);
            buttonPanel.add(cancelButton);

            confirmButton.addActionListener(evt -> {
                StudentComboItem selectedStudent = (StudentComboItem) studentCombo.getSelectedItem();
                String selectedCoach = (String) coachCombo.getSelectedItem();
                TimeSlot selectedSlot = (TimeSlot) timeSlotCombo.getSelectedItem();
                String statusChinese = (String) statusCombo.getSelectedItem();
                String status = getStatusCodeFromChinese(statusChinese);

                if (selectedStudent == null) {
                    JOptionPane.showMessageDialog(dialog, "请选择学员", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (selectedCoach == null || selectedCoach.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "请选择教练", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (selectedSlot == null) {
                    JOptionPane.showMessageDialog(dialog, "请选择可用时段", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String studentId = selectedStudent.getStudentId();
                String coachId = selectedCoach.split(" ")[0];
                String timeSlotId = selectedSlot.getTimeSlotId();
                String bookingDate = selectedSlot.getSlotDate();

                try {
                    adminService.createAdminBooking(studentId, coachId, bookingDate, timeSlotId, status);
                    JOptionPane.showMessageDialog(dialog, "添加预约成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    refreshAllBookingTables();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, ex.getMessage(), "添加失败", JOptionPane.ERROR_MESSAGE);
                }
            });

            cancelButton.addActionListener(evt -> dialog.dispose());

            dialog.add(inputPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);
        });

        JButton updateButton = new JButton("修改预约");
        updateButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请先选择要修改的预约", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String bookingId = (String) bookingTableModel.getValueAt(selectedRow, 0);
            final String currentStudentId = (String) bookingTableModel.getValueAt(selectedRow, 1);
            final String originalCoachId = (String) bookingTableModel.getValueAt(selectedRow, 2);
            String currentCoachId = originalCoachId;
            String currentTimeSlotId = (String) bookingTableModel.getValueAt(selectedRow, 5);  // 修正：时段在索引5
            String currentStatusChinese = (String) bookingTableModel.getValueAt(selectedRow, 7);  // 修正：状态在索引7
            final String currentStatus = getStatusCodeFromChinese(currentStatusChinese);

            JDialog dialog = new JDialog(this, "修改预约信息", true);
            dialog.setLayout(new BorderLayout());
            dialog.setSize(450, 300);
            dialog.setLocationRelativeTo(this);

            JPanel inputPanel = new JPanel(new GridLayout(4, 2, 8, 12));

            JComboBox<StudentComboItem> studentCombo = new JComboBox<>();
            JComboBox<String> coachCombo = new JComboBox<>();
            JComboBox<TimeSlot> timeSlotCombo = new JComboBox<>();
            JComboBox<String> statusCombo = new JComboBox<>(new String[]{"待审核", "已通过", "已取消", "已完成"});
            statusCombo.setSelectedItem(currentStatusChinese);

            inputPanel.add(new JLabel("选择学员："));
            inputPanel.add(studentCombo);
            inputPanel.add(new JLabel("选择教练："));
            inputPanel.add(coachCombo);
            inputPanel.add(new JLabel("可用时段："));
            inputPanel.add(timeSlotCombo);
            inputPanel.add(new JLabel("预约状态："));
            inputPanel.add(statusCombo);

            loadStudentComboBox(studentCombo);
            // 尝试选中当前学员
            selectStudentByStudentId(studentCombo, currentStudentId);
            
            // 根据当前学员刷新教练下拉框
            refreshCoachComboBoxForBooking(coachCombo, currentStudentId);
            
            // 尝试选中当前教练，如果当前教练仍然符合条件
            String currentCoachName = "";
            String selectedCoachItem = null;
            try {
                Coach coach = coachService.getCoachById(currentCoachId);
                if (coach != null) {
                    currentCoachName = coach.getName();
                    selectedCoachItem = currentCoachId + " " + currentCoachName;
                }
            } catch (Exception ex) {
            }
            
            // 检查当前教练是否在下拉框中，如果不在则选择第一个
            boolean coachFound = false;
            for (int i = 0; i < coachCombo.getItemCount(); i++) {
                if (selectedCoachItem != null && selectedCoachItem.equals(coachCombo.getItemAt(i))) {
                    coachCombo.setSelectedItem(selectedCoachItem);
                    coachFound = true;
                    break;
                }
            }
            if (!coachFound && coachCombo.getItemCount() > 0) {
                coachCombo.setSelectedIndex(0);
                selectedCoachItem = (String) coachCombo.getSelectedItem();
                currentCoachId = selectedCoachItem != null ? selectedCoachItem.split(" ")[0] : "";
            }
            
            refreshTimeSlotComboBoxForBooking(currentCoachId, timeSlotCombo);

            TimeSlot currentSlot = findTimeSlotById(timeSlotCombo, currentTimeSlotId);
            if (currentSlot != null) {
                timeSlotCombo.setSelectedItem(currentSlot);
            } else {
                TimeSlot originalSlot = getOriginalTimeSlot(currentTimeSlotId);
                if (originalSlot != null) {
                    TimeSlot displaySlot = new TimeSlot();
                    displaySlot.setTimeSlotId(originalSlot.getTimeSlotId());
                    displaySlot.setSlotDate(originalSlot.getSlotDate());
                    displaySlot.setWeekday(originalSlot.getWeekday());
                    displaySlot.setStartTime(originalSlot.getStartTime());
                    displaySlot.setEndTime(originalSlot.getEndTime());
                    displaySlot.setStatus(originalSlot.getStatus());
                    timeSlotCombo.insertItemAt(displaySlot, 0);
                    timeSlotCombo.setSelectedIndex(0);
                }
            }

            // 学员变化时刷新教练下拉框
            studentCombo.addActionListener(evt -> {
                StudentComboItem selectedStudent = (StudentComboItem) studentCombo.getSelectedItem();
                String newStudentId = selectedStudent != null ? selectedStudent.getStudentId() : null;
                refreshCoachComboBoxForBooking(coachCombo, newStudentId);
                timeSlotCombo.removeAllItems();
            });

            coachCombo.addActionListener(evt -> {
                String selectedCoach = (String) coachCombo.getSelectedItem();
                if (selectedCoach != null && !selectedCoach.isEmpty()) {
                    String coachId = selectedCoach.split(" ")[0];
                    refreshTimeSlotComboBoxForBooking(coachId, timeSlotCombo);
                    // 教练变化时刷新时段下拉框
                    TimeSlot newCurrentSlot = findTimeSlotById(timeSlotCombo, currentTimeSlotId);
                    if (newCurrentSlot != null) {
                        timeSlotCombo.setSelectedItem(newCurrentSlot);
                    }
                } else {
                    timeSlotCombo.removeAllItems();
                }
            });

            JButton confirmButton = new JButton("确认修改");
            JButton cancelButton = new JButton("取消");
            JPanel buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.add(confirmButton);
            buttonPanel.add(cancelButton);

            confirmButton.addActionListener(evt -> {
                StudentComboItem selectedStudent = (StudentComboItem) studentCombo.getSelectedItem();
                String selectedCoach = (String) coachCombo.getSelectedItem();
                TimeSlot selectedSlot = (TimeSlot) timeSlotCombo.getSelectedItem();
                String newStatusChinese = (String) statusCombo.getSelectedItem();
                String newStatus = getStatusCodeFromChinese(newStatusChinese);

                if (selectedStudent == null) {
                    JOptionPane.showMessageDialog(dialog, "请选择学员", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (selectedCoach == null || selectedCoach.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "请选择教练", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if (selectedSlot == null) {
                    JOptionPane.showMessageDialog(dialog, "请选择可用时段", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                String studentId = selectedStudent.getStudentId();
                String coachId = selectedCoach.split(" ")[0];
                String timeSlotId = selectedSlot.getTimeSlotId();
                String bookingDate = selectedSlot.getSlotDate();

                boolean studentIdChanged = !currentStudentId.equals(studentId);
                boolean coachIdChanged = !originalCoachId.equals(coachId);
                boolean timeSlotIdChanged = !currentTimeSlotId.equals(timeSlotId);
                boolean statusChanged = !currentStatus.equals(newStatus);

                if (!studentIdChanged && !coachIdChanged && !timeSlotIdChanged && !statusChanged) {
                    JOptionPane.showMessageDialog(dialog, "预约信息未变化", "提示", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                if ("COMPLETED".equals(currentStatus) && !"COMPLETED".equals(newStatus)) {
                    int confirm = JOptionPane.showConfirmDialog(
                            dialog,
                            "该预约已完成，修改状态将删除对应学时记录并扣回学员累计学时，是否继续？",
                            "确认修改",
                            JOptionPane.YES_NO_OPTION
                    );
                    if (confirm != JOptionPane.YES_OPTION) {
                        return;
                    }
                    try {
                        adminService.updateBookingByAdmin(bookingId, studentId, coachId, bookingDate, timeSlotId, true);
                        adminService.updateBookingStatusByAdmin(bookingId, newStatus);
                        JOptionPane.showMessageDialog(dialog, "修改预约成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                        refreshAllBookingTables();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog, ex.getMessage(), "修改失败", JOptionPane.ERROR_MESSAGE);
                    }
                } else if (!"COMPLETED".equals(currentStatus) && "COMPLETED".equals(newStatus)) {
                    // 准备学时预览信息
                    Map<String, Object> hourPreview;
                    try {
                        hourPreview = adminService.prepareHourRecordPreview(bookingId);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog, ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    double originalHours = (Double) hourPreview.get("originalHours");
                    String subject = (String) hourPreview.get("subject");
                    
                    // 只读显示原始学时和科目
                    JTextField originalHoursField = new JTextField(String.format("%.1f", originalHours));
                    originalHoursField.setEditable(false);
                    originalHoursField.setBackground(new Color(240, 240, 240));
                    
                    JTextField subjectField = new JTextField(subject);
                    subjectField.setEditable(false);
                    subjectField.setBackground(new Color(240, 240, 240));
                    
                    JComboBox<String> practiceTypeCombo = new JComboBox<>(new String[]{"普通练车", "夜间练车", "节假日练车", "模拟考场"});

                    JPanel hourInputPanel = new JPanel(new GridLayout(4, 2, 8, 8));
                    hourInputPanel.add(new JLabel("原始学时："));
                    hourInputPanel.add(originalHoursField);
                    hourInputPanel.add(new JLabel("练车科目："));
                    hourInputPanel.add(subjectField);
                    hourInputPanel.add(new JLabel("练车类型："));
                    hourInputPanel.add(practiceTypeCombo);

                    int hourResult = JOptionPane.showConfirmDialog(
                            dialog,
                            hourInputPanel,
                            "录入学时信息",
                            JOptionPane.OK_CANCEL_OPTION
                    );

                    if (hourResult == JOptionPane.OK_OPTION) {
                        try {
                            String practiceTypeStr = (String) practiceTypeCombo.getSelectedItem();
                            String practiceType;
                            switch (practiceTypeStr) {
                                case "夜间练车": practiceType = "NIGHT"; break;
                                case "节假日练车": practiceType = "HOLIDAY"; break;
                                case "模拟考场": practiceType = "SIMULATION"; break;
                                default: practiceType = "NORMAL";
                            }

                            adminService.updateBookingByAdmin(bookingId, studentId, coachId, bookingDate, timeSlotId);
                            adminService.updateBookingStatusByAdmin(bookingId, newStatus, originalHours, subject, practiceType);
                            JOptionPane.showMessageDialog(dialog, "修改预约成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                            dialog.dispose();
                            refreshAllBookingTables();
                            refreshHourRecords(); // 刷新学时记录表
                            refreshStudents(); // 同步刷新学员累计学时
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(dialog, ex.getMessage(), "修改失败", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                } else {
                    try {
                        adminService.updateBookingByAdmin(bookingId, studentId, coachId, bookingDate, timeSlotId);
                        if (statusChanged) {
                            adminService.updateBookingStatusByAdmin(bookingId, newStatus);
                        }
                        JOptionPane.showMessageDialog(dialog, "修改预约成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                        dialog.dispose();
                        refreshAllBookingTables();
                        // 如果是从 COMPLETED 改回其他状态，需要刷新学时和学员列表
                        if ("COMPLETED".equals(currentStatus)) {
                            refreshHourRecords();
                            refreshStudents();
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(dialog, ex.getMessage(), "修改失败", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            cancelButton.addActionListener(evt -> dialog.dispose());

            dialog.add(inputPanel, BorderLayout.CENTER);
            dialog.add(buttonPanel, BorderLayout.SOUTH);
            dialog.setVisible(true);
        });

        JButton deleteButton = new JButton("删除预约");
        deleteButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请先选择要删除的预约", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String bookingId = (String) bookingTableModel.getValueAt(selectedRow, 0);
            String studentId = (String) bookingTableModel.getValueAt(selectedRow, 1);
            String bookingDate = (String) bookingTableModel.getValueAt(selectedRow, 4);  // 修正：预约日期在索引4
            String currentStatusChinese = (String) bookingTableModel.getValueAt(selectedRow, 7);  // 修正：状态在索引7
            String currentStatus = getStatusCodeFromChinese(currentStatusChinese);

            String confirmMessage;
            if ("COMPLETED".equals(currentStatus)) {
                confirmMessage = "该预约已有学时记录，删除预约将同时删除对应学时记录并扣回学员累计学时，是否继续？\n\n预约：" + bookingId + "（学员：" + studentId + "，日期：" + bookingDate + "）\n删除后不可恢复！";
            } else {
                confirmMessage = "确定要删除预约 " + bookingId + "（学员：" + studentId + "，日期：" + bookingDate + "）吗？\n删除后不可恢复！";
            }

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    confirmMessage,
                    "确认删除",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    adminService.deleteBookingByAdmin(bookingId);
                    JOptionPane.showMessageDialog(this, "删除预约成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    refreshAllBookingTables();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "删除失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionPanel.add(refreshButton);
        actionPanel.add(addButton);
        actionPanel.add(updateButton);
        actionPanel.add(deleteButton);
        topPanel.add(actionPanel, BorderLayout.NORTH);
        
        // 下半部分：学员和教练视角区域
        JPanel bottomPanel = new JPanel(new GridLayout(1, 2));
        
        // 左侧：学员预约视角
        JPanel studentBookingPanel = new JPanel(new BorderLayout());
        studentBookingPanel.setBorder(BorderFactory.createTitledBorder("学员预约视角"));
        
        JPanel studentComboPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        studentBookingCombo = new JComboBox<>();
        studentComboPanel.add(new JLabel("选择学员："));
        studentComboPanel.add(studentBookingCombo);
        
        JButton refreshStudentBookingButton = new JButton("刷新学员预约");
        refreshStudentBookingButton.addActionListener(e -> refreshStudentBookingTable());
        studentComboPanel.add(refreshStudentBookingButton);
        
        studentBookingPanel.add(studentComboPanel, BorderLayout.NORTH);
        JTable studentBookingTable = new JTable(studentBookingTableModel);
        UIStyleUtil.styleTable(studentBookingTable, UIStyleUtil.THEME_BLUE);
        studentBookingPanel.add(new JScrollPane(studentBookingTable), BorderLayout.CENTER);
        
        // 右侧：教练预约视角
        JPanel coachBookingPanel = new JPanel(new BorderLayout());
        coachBookingPanel.setBorder(BorderFactory.createTitledBorder("教练预约视角"));
        
        JPanel coachComboPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        coachBookingCombo = new JComboBox<>();
        coachComboPanel.add(new JLabel("选择教练："));
        coachComboPanel.add(coachBookingCombo);
        
        JButton refreshCoachBookingButton = new JButton("刷新教练预约");
        refreshCoachBookingButton.addActionListener(e -> refreshCoachBookingTable());
        coachComboPanel.add(refreshCoachBookingButton);
        
        coachBookingPanel.add(coachComboPanel, BorderLayout.NORTH);
        JTable coachBookingTable = new JTable(coachBookingTableModel);
        UIStyleUtil.styleTable(coachBookingTable, UIStyleUtil.THEME_GREEN);
        coachBookingPanel.add(new JScrollPane(coachBookingTable), BorderLayout.CENTER);
        
        bottomPanel.add(studentBookingPanel);
        bottomPanel.add(coachBookingPanel);
        
        // 组装分割面板
        verticalSplitPane.setTopComponent(topPanel);
        verticalSplitPane.setBottomComponent(bottomPanel);
        
        // 组装主面板
        panel.add(verticalSplitPane, BorderLayout.CENTER);
        
        // 添加下拉框选择事件监听
        studentBookingCombo.addActionListener(e -> {
            if (studentBookingCombo.getSelectedItem() != null) {
                refreshStudentBookingTable();
            }
        });
        
        coachBookingCombo.addActionListener(e -> {
            if (coachBookingCombo.getSelectedItem() != null) {
                refreshCoachBookingTable();
            }
        });
        
        // 初始化加载数据
        loadStudentBookingComboBox();
        loadCoachBookingComboBox();
        refreshBookingTable();
        
        return panel;
    }

    private void refreshBookingTable() {
        try {
            List<Booking> bookings = adminService.listAllBookings();
            bookingTableModel.setRowCount(0);
            for (Booking booking : bookings) {
                // 使用 booking 中保存的申请车型和科目（历史快照）
                String applyCarType = booking.getApplyCarType();
                String applySubject = booking.getApplySubject();
                String carTypeSubject = (applyCarType != null ? applyCarType : "未设置") 
                        + " / " + (applySubject != null ? applySubject : "未设置");
                bookingTableModel.addRow(new Object[]{
                        booking.getBookingId(),
                        booking.getStudentId(),
                        booking.getCoachId(),
                        carTypeSubject,
                        booking.getBookingDate(),
                        booking.getTimeSlotId(),
                        translateArrangementType(booking.getArrangementType()),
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



    private String getStatusCodeFromChinese(String chineseStatus) {
        switch (chineseStatus) {
            case "待审核": return "PENDING";
            case "已通过": return "APPROVED";
            case "已完成": return "COMPLETED";
            case "已取消": return "CANCELLED";
            default: return chineseStatus;
        }
    }

    private String translateArrangementType(String type) {
        switch (type) {
            case "APPLICATION": return "学员申请";
            case "ADMIN": return "管理员安排";
            default: return type;
        }
    }

    private JPanel createHourRecordPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIStyleUtil.BG_COLOR);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTable table = new JTable(hourRecordTableModel);
        UIStyleUtil.styleTable(table, UIStyleUtil.THEME_ORANGE);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshButton = new JButton("刷新");
        refreshButton.addActionListener(e -> refreshHourRecords());

        JButton deleteButton = new JButton("删除学时记录");
        deleteButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请先选中要删除的学时记录", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String recordId = (String) hourRecordTableModel.getValueAt(selectedRow, 0);
            String studentId = (String) hourRecordTableModel.getValueAt(selectedRow, 1);
            String effectiveHoursStr = (String) hourRecordTableModel.getValueAt(selectedRow, 6);

            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "确认删除学时记录 " + recordId + "（学员：" + studentId + "，有效学时：" + effectiveHoursStr + "）？\n" +
                    "删除后将同步扣减该学员的累计学时和练车次数。",
                    "确认删除",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    adminService.deleteHourRecord(recordId);
                    JOptionPane.showMessageDialog(this, "删除学时记录成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    refreshHourRecords();
                    refreshStudents(); // 同步刷新学员列表
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "删除失败", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actionPanel.add(refreshButton);
        actionPanel.add(deleteButton);
        panel.add(actionPanel, BorderLayout.NORTH);
        return panel;
    }

    private void refreshHourRecords() {
        try {
            List<HourRecord> hourRecords = adminService.listHourRecords();
            hourRecordTableModel.setRowCount(0);
            for (HourRecord hourRecord : hourRecords) {
                hourRecordTableModel.addRow(new Object[]{
                        hourRecord.getRecordId(),
                        hourRecord.getStudentId(),
                        hourRecord.getCoachId(),
                        hourRecord.getPracticeDate(),
                        hourRecord.getSubject(),
                        hourRecord.getOriginalHours(),
                        String.format("%.1f", hourRecord.getEffectiveHours())
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "查询失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshStudents() {
        try {
            // 先刷新所有学员的累计学时，再获取最新列表
            List<Student> students = adminService.listStudentsWithRefreshedHours();
            studentTableModel.setRowCount(0);
            for (Student student : students) {
                String statusText = adminService.getUserStatusTextByAccount(student.getStudentId());
                double totalHours = student.getTotalEffectiveHours() != null ? student.getTotalEffectiveHours() : 0;
                studentTableModel.addRow(new Object[]{
                        student.getStudentId(),
                        student.getName(),
                        student.getTargetCarType(),
                        student.getCurrentSubject(),
                        totalHours,  // 存储为 Double 类型
                        statusText
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "查询失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshCoaches() {
        try {
            List<Coach> coaches = adminService.listCoaches();
            coachTableModel.setRowCount(0);
            for (Coach coach : coaches) {
                String statusText = adminService.getUserStatusTextByAccount(coach.getCoachId());
                coachTableModel.addRow(new Object[]{
                        coach.getCoachId(),
                        coach.getName(),
                        coach.getTeachCarType(),
                        coach.getAvailableSubjects(),
                        statusText
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "查询失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 创建练车时段管理面板
     */
    private JPanel createTimeSlotPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel platformPanel = new JPanel(new BorderLayout());
        platformPanel.setBorder(BorderFactory.createTitledBorder("平台时段管理"));

        timeSlotTable = new JTable(timeSlotTableModel);
        timeSlotTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        timeSlotTable.setRowSelectionAllowed(true);
        timeSlotTable.setColumnSelectionAllowed(false);
        UIStyleUtil.styleTable(timeSlotTable, UIStyleUtil.THEME_CYAN);
        JScrollPane platformScrollPane = new JScrollPane(timeSlotTable);
        platformPanel.add(platformScrollPane, BorderLayout.CENTER);

        JPanel platformButtonPanel = new JPanel(new FlowLayout());

        JButton addButton = new JButton("新增时段");
        addButton.addActionListener(e -> addTimeSlot());
        platformButtonPanel.add(addButton);

        JButton modifyButton = new JButton("修改时段");
        modifyButton.addActionListener(e -> modifyTimeSlot());
        platformButtonPanel.add(modifyButton);

        JButton deleteButton = new JButton("删除时段");
        deleteButton.addActionListener(e -> {
            int selectedRow = timeSlotTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请先选择一条时段记录", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String timeSlotId = (String) timeSlotTableModel.getValueAt(selectedRow, 0);
            
            try {
                // 先检查是否有预约记录（由 Service 层处理）
                // 检查是否有教练可用时段关联
                int coachCount = coachTimeSlotService.countByTimeSlotId(timeSlotId);
                
                String confirmMessage;
                if (coachCount > 0) {
                    confirmMessage = "该时段已被教练设置为可用，删除后将同时移除教练可用时段关联，是否继续？";
                } else {
                    confirmMessage = "确定要删除该时段吗？";
                }
                
                int confirm = JOptionPane.showConfirmDialog(
                        this,
                        confirmMessage,
                        "确认删除",
                        JOptionPane.YES_NO_OPTION
                );
                
                if (confirm == JOptionPane.YES_OPTION) {
                    adminService.deleteTimeSlotByAdmin(timeSlotId);
                    JOptionPane.showMessageDialog(this, "删除时段成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                    refreshTimeSlots();
                }
            } catch (BusinessException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "删除失败", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "删除失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
            }
        });
        platformButtonPanel.add(deleteButton);

        JButton refreshButton = new JButton("刷新列表");
        refreshButton.addActionListener(e -> refreshTimeSlots());
        platformButtonPanel.add(refreshButton);

        platformPanel.add(platformButtonPanel, BorderLayout.SOUTH);

        JPanel coachTimeSlotPanel = new JPanel(new BorderLayout());
        coachTimeSlotPanel.setBorder(BorderFactory.createTitledBorder("教练可用时段管理"));

        JPanel coachSelectorPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        coachSelectorPanel.add(new JLabel("选择教练："));
        coachTimeSlotCombo = new JComboBox<>();
        coachSelectorPanel.add(coachTimeSlotCombo);
        coachTimeSlotPanel.add(coachSelectorPanel, BorderLayout.NORTH);

        JPanel tablesPanel = new JPanel(new GridLayout(1, 2));

        JPanel availableSlotsPanel = new JPanel(new BorderLayout());
        availableSlotsPanel.setBorder(BorderFactory.createTitledBorder("平台可选时段"));
        availableSlotsModel = new DefaultTableModel(
                new Object[]{"时段编号", "日期", "星期", "开始时间", "结束时间"}, 0);
        JTable availableSlotsTable = new JTable(availableSlotsModel);
        availableSlotsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UIStyleUtil.styleTable(availableSlotsTable, UIStyleUtil.THEME_CYAN);
        availableSlotsPanel.add(new JScrollPane(availableSlotsTable), BorderLayout.CENTER);
        tablesPanel.add(availableSlotsPanel);

        JPanel coachSlotsPanel = new JPanel(new BorderLayout());
        coachSlotsPanel.setBorder(BorderFactory.createTitledBorder("该教练已开放时段"));
        coachSlotsModel = new DefaultTableModel(
                new Object[]{"时段编号", "日期", "星期", "开始时间", "结束时间"}, 0);
        JTable coachSlotsTable = new JTable(coachSlotsModel);
        coachSlotsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UIStyleUtil.styleTable(coachSlotsTable, UIStyleUtil.THEME_GREEN);
        coachSlotsPanel.add(new JScrollPane(coachSlotsTable), BorderLayout.CENTER);
        tablesPanel.add(coachSlotsPanel);

        coachTimeSlotPanel.add(tablesPanel, BorderLayout.CENTER);

        JPanel coachButtonPanel = new JPanel(new FlowLayout());

        JButton enableCoachSlotButton = new JButton("设为该教练可用");
        enableCoachSlotButton.addActionListener(e -> {
            String selectedCoach = (String) coachTimeSlotCombo.getSelectedItem();
            if (selectedCoach == null || selectedCoach.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请先选择教练", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String coachId = selectedCoach.split(" ")[0];

            int selectedRow = availableSlotsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请先选择一个平台时段", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String timeSlotId = (String) availableSlotsModel.getValueAt(selectedRow, 0);

            try {
                coachTimeSlotService.enableTimeSlotForCoach(coachId, timeSlotId);
                JOptionPane.showMessageDialog(this, "设置成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                refreshCoachAvailableSlots(coachId, coachSlotsModel);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "操作失败", JOptionPane.ERROR_MESSAGE);
            }
        });
        coachButtonPanel.add(enableCoachSlotButton);

        JButton disableCoachSlotButton = new JButton("取消该教练可用");
        disableCoachSlotButton.addActionListener(e -> {
            String selectedCoach = (String) coachTimeSlotCombo.getSelectedItem();
            if (selectedCoach == null || selectedCoach.isEmpty()) {
                JOptionPane.showMessageDialog(this, "请先选择教练", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String coachId = selectedCoach.split(" ")[0];

            int selectedRow = coachSlotsTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "请先选择一个已开放时段", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String timeSlotId = (String) coachSlotsModel.getValueAt(selectedRow, 0);

            // 检查是否存在活跃预约
            try {
                int activeCount = bookingService.countActiveBookingsByCoachAndTimeSlot(coachId, timeSlotId);
                if (activeCount > 0) {
                    int confirm = JOptionPane.showConfirmDialog(this, 
                        "该教练该时段下存在 " + activeCount + " 条待审核或已通过预约，取消可用后不会影响已有预约，但该时段将不能被新预约。是否继续？", 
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
                coachTimeSlotService.disableTimeSlotForCoach(coachId, timeSlotId);
                JOptionPane.showMessageDialog(this, "取消成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                refreshCoachAvailableSlots(coachId, coachSlotsModel);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "操作失败", JOptionPane.ERROR_MESSAGE);
            }
        });
        coachButtonPanel.add(disableCoachSlotButton);

        JButton refreshCoachButton = new JButton("刷新教练时段");
        refreshCoachButton.addActionListener(e -> {
            // 刷新前保存当前选中的 coachId
            String oldCoachId = null;
            String currentSelected = (String) coachTimeSlotCombo.getSelectedItem();
            if (currentSelected != null && !currentSelected.isEmpty()) {
                oldCoachId = currentSelected.split(" ")[0];
            }
            
            // 刷新教练下拉框
            refreshCoachList(coachTimeSlotCombo);
            
            // 尝试恢复原来选中的教练
            if (oldCoachId != null && !oldCoachId.isEmpty()) {
                boolean found = false;
                for (int i = 0; i < coachTimeSlotCombo.getItemCount(); i++) {
                    String item = coachTimeSlotCombo.getItemAt(i);
                    if (item != null && item.startsWith(oldCoachId + " ")) {
                        coachTimeSlotCombo.setSelectedIndex(i);
                        found = true;
                        break;
                    }
                }
                // 如果原教练不存在，默认选中第一项
                if (!found && coachTimeSlotCombo.getItemCount() > 0) {
                    coachTimeSlotCombo.setSelectedIndex(0);
                }
            }
            
            // 刷新表格
            String selectedCoach = (String) coachTimeSlotCombo.getSelectedItem();
            if (selectedCoach != null && !selectedCoach.isEmpty()) {
                String coachId = selectedCoach.split(" ")[0];
                currentCoachIdForSlots = coachId;
                refreshEnabledSlots(availableSlotsModel);
                refreshCoachAvailableSlots(coachId, coachSlotsModel);
            }
        });
        coachButtonPanel.add(refreshCoachButton);

        coachTimeSlotPanel.add(coachButtonPanel, BorderLayout.SOUTH);

        coachTimeSlotCombo.addActionListener(e -> {
            String selectedCoach = (String) coachTimeSlotCombo.getSelectedItem();
            if (selectedCoach != null && !selectedCoach.isEmpty()) {
                String coachId = selectedCoach.split(" ")[0];
                currentCoachIdForSlots = coachId;
                refreshEnabledSlots(availableSlotsModel);
                refreshCoachAvailableSlots(coachId, coachSlotsModel);
            }
        });

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, platformPanel, coachTimeSlotPanel);
        splitPane.setResizeWeight(0.5);
        panel.add(splitPane, BorderLayout.CENTER);

        refreshTimeSlots();
        refreshCoachList(coachTimeSlotCombo);

        if (coachTimeSlotCombo.getItemCount() > 0) {
            coachTimeSlotCombo.setSelectedIndex(0);
            String selectedCoach = (String) coachTimeSlotCombo.getSelectedItem();
            if (selectedCoach != null && !selectedCoach.isEmpty()) {
                currentCoachIdForSlots = selectedCoach.split(" ")[0];
            }
        }

        return panel;
    }

    private void refreshCoachList(JComboBox<String> coachCombo) {
        coachCombo.removeAllItems();
        try {
            List<Coach> coaches = coachService.listAllCoaches();
            for (Coach coach : coaches) {
                coachCombo.addItem(coach.getCoachId() + " " + coach.getName());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "查询失败", JOptionPane.ERROR_MESSAGE);
        }
    }


    private void refreshCoachComboBoxForBooking(JComboBox<String> coachCombo, String studentId) {
        coachCombo.removeAllItems();
        try {
            List<Coach> coaches = coachService.listAllCoaches();
            
            if (studentId == null || studentId.isEmpty()) {
                // 没有指定学员，显示所有教练
                for (Coach coach : coaches) {
                    coachCombo.addItem(coach.getCoachId() + " " + coach.getName());
                }
            } else {
                // 根据学员过滤教练（车型和科目匹配）
                Student student = studentService.getStudentProfile(studentId);
                String targetCarType = student.getTargetCarType();
                String currentSubject = student.getCurrentSubject();
                
                for (Coach coach : coaches) {
                    if (bookingService.canCoachTeachCarType(coach, targetCarType) 
                            && bookingService.canCoachTeachSubject(coach, currentSubject)) {
                        coachCombo.addItem(coach.getCoachId() + " " + coach.getName());
                    }
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "查询失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTimeSlotComboBoxForBooking(String coachId, JComboBox<TimeSlot> timeSlotCombo) {
        timeSlotCombo.removeAllItems();
        try {
            List<TimeSlot> slots = coachTimeSlotService.listAvailableTimeSlotsByCoachId(coachId);
            for (TimeSlot slot : slots) {
                timeSlotCombo.addItem(slot);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "查询失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private TimeSlot findTimeSlotById(JComboBox<TimeSlot> combo, String timeSlotId) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            TimeSlot slot = combo.getItemAt(i);
            if (slot != null && timeSlotId.equals(slot.getTimeSlotId())) {
                return slot;
            }
        }
        return null;
    }

    private TimeSlot getOriginalTimeSlot(String timeSlotId) {
        try {
            return timeSlotService.getTimeSlotById(timeSlotId);
        } catch (Exception ex) {
            return null;
        }
    }

    private void refreshEnabledSlots(DefaultTableModel model) {
        model.setRowCount(0);
        try {
            List<TimeSlot> slots = coachTimeSlotService.listEnabledPlatformTimeSlots();
            for (TimeSlot slot : slots) {
                model.addRow(new Object[]{slot.getTimeSlotId(), 
                        slot.getSlotDate() != null ? slot.getSlotDate() : "", 
                        slot.getWeekday(), slot.getStartTime(), slot.getEndTime()});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "查询失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshCoachTimeSlotTables() {
        if (availableSlotsModel != null) {
            refreshEnabledSlots(availableSlotsModel);
        }
        if (coachSlotsModel != null && currentCoachIdForSlots != null && !currentCoachIdForSlots.isEmpty()) {
            refreshCoachAvailableSlots(currentCoachIdForSlots, coachSlotsModel);
        }
    }

    private void refreshCoachAvailableSlots(String coachId, DefaultTableModel model) {
        model.setRowCount(0);
        try {
            List<TimeSlot> slots = coachTimeSlotService.listAvailableTimeSlotsByCoachId(coachId);
            for (TimeSlot slot : slots) {
                model.addRow(new Object[]{slot.getTimeSlotId(), 
                        slot.getSlotDate() != null ? slot.getSlotDate() : "", 
                        slot.getWeekday(), slot.getStartTime(), slot.getEndTime()});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "查询失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 刷新时段列表
     */
    private void refreshTimeSlots() {
        try {
            List<TimeSlot> slots = timeSlotService.listTimeSlots();
            timeSlotTableModel.setRowCount(0);
            for (TimeSlot slot : slots) {
                timeSlotTableModel.addRow(new Object[]{
                        slot.getTimeSlotId(),
                        slot.getSlotDate() != null ? slot.getSlotDate() : "",
                        slot.getWeekday(),
                        slot.getStartTime(),
                        slot.getEndTime(),
                        translateTimeSlotStatus(slot.getStatus())
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "查询失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 转换时段状态为中文
     */
    private String translateTimeSlotStatus(String status) {
        if ("ACTIVE".equals(status)) {
            return "启用";
        } else if ("DISABLED".equals(status)) {
            return "停用";
        } else {
            return status;
        }
    }

    /**
     * 新增时段
     */
    private void addTimeSlot() {
        showAddTimeSlotDialog();
    }

    private void showAddTimeSlotDialog() {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "新增练车时段", true);
        dialog.setLayout(new BorderLayout());
        dialog.setSize(450, 400);
        dialog.setLocationRelativeTo(this);

        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 12));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JLabel idLabel = new JLabel("时段编号：");
        JTextField idField = new JTextField(20);

        JLabel dateLabel = new JLabel("日期：");
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        String[] years = {"2026", "2027", "2028", "2029", "2030"};
        String[] months = {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"};
        String[] days = new String[31];
        for (int i = 1; i <= 31; i++) {
            days[i - 1] = String.format("%02d", i);
        }
        JComboBox<String> yearCombo = new JComboBox<>(years);
        JComboBox<String> monthCombo = new JComboBox<>(months);
        JComboBox<String> dayCombo = new JComboBox<>(days);
        datePanel.add(yearCombo);
        datePanel.add(new JLabel("年"));
        datePanel.add(monthCombo);
        datePanel.add(new JLabel("月"));
        datePanel.add(dayCombo);
        datePanel.add(new JLabel("日"));

        JLabel weekdayLabel = new JLabel("星期：");
        JTextField weekdayField = new JTextField(10);
        weekdayField.setEditable(false);
        weekdayField.setBackground(getBackground());

        JLabel startLabel = new JLabel("开始时间(HH:mm)：");
        JTextField startField = new JTextField(20);

        JLabel endLabel = new JLabel("结束时间(HH:mm)：");
        JTextField endField = new JTextField(20);

        JLabel statusLabel = new JLabel("状态：");
        String[] statuses = {"启用", "停用"};
        JComboBox<String> statusBox = new JComboBox<>(statuses);

        formPanel.add(idLabel);
        formPanel.add(idField);
        formPanel.add(dateLabel);
        formPanel.add(datePanel);
        formPanel.add(weekdayLabel);
        formPanel.add(weekdayField);
        formPanel.add(startLabel);
        formPanel.add(startField);
        formPanel.add(endLabel);
        formPanel.add(endField);
        formPanel.add(statusLabel);
        formPanel.add(statusBox);

        yearCombo.addActionListener(e -> updateWeekday(yearCombo, monthCombo, dayCombo, weekdayField));
        monthCombo.addActionListener(e -> updateWeekday(yearCombo, monthCombo, dayCombo, weekdayField));
        dayCombo.addActionListener(e -> updateWeekday(yearCombo, monthCombo, dayCombo, weekdayField));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton confirmButton = new JButton("确认添加");
        JButton cancelButton = new JButton("取消");

        confirmButton.addActionListener(e -> {
            String timeSlotId = idField.getText().trim();
            String year = (String) yearCombo.getSelectedItem();
            String month = (String) monthCombo.getSelectedItem();
            String day = (String) dayCombo.getSelectedItem();
            String slotDate = year + "-" + month + "-" + day;
            String startTime = startField.getText().trim();
            String endTime = endField.getText().trim();
            String statusText = (String) statusBox.getSelectedItem();

            if (timeSlotId.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "时段编号不能为空", "输入错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (startTime.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "开始时间不能为空", "输入错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (endTime.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "结束时间不能为空", "输入错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!isValidTimeFormat(startTime)) {
                JOptionPane.showMessageDialog(dialog, "开始时间格式错误，请使用 HH:mm 格式，例如 08:00", "输入错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!isValidTimeFormat(endTime)) {
                JOptionPane.showMessageDialog(dialog, "结束时间格式错误，请使用 HH:mm 格式，例如 10:00", "输入错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!isStartBeforeEnd(startTime, endTime)) {
                JOptionPane.showMessageDialog(dialog, "开始时间必须早于结束时间", "输入错误", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String status = "启用".equals(statusText) ? "ACTIVE" : "DISABLED";

            TimeSlot timeSlot = new TimeSlot();
            timeSlot.setTimeSlotId(timeSlotId);
            timeSlot.setSlotDate(slotDate);
            timeSlot.setStartTime(startTime);
            timeSlot.setEndTime(endTime);
            timeSlot.setStatus(status);

            try {
                timeSlotService.addTimeSlot(timeSlot);
                dialog.dispose();
                refreshTimeSlots();
                refreshCoachTimeSlotTables();
                JOptionPane.showMessageDialog(this, "新增时段成功", "成功", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "新增失败", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void updateWeekday(JComboBox<String> yearCombo, JComboBox<String> monthCombo, 
                               JComboBox<String> dayCombo, JTextField weekdayField) {
        try {
            String year = (String) yearCombo.getSelectedItem();
            String month = (String) monthCombo.getSelectedItem();
            String day = (String) dayCombo.getSelectedItem();
            String dateStr = year + "-" + month + "-" + day;
            
            java.time.LocalDate date = java.time.LocalDate.parse(dateStr);
            java.time.DayOfWeek dayOfWeek = date.getDayOfWeek();
            String[] weekdays = {"周日", "周一", "周二", "周三", "周四", "周五", "周六"};
            weekdayField.setText(weekdays[dayOfWeek.getValue()]);
        } catch (Exception e) {
            weekdayField.setText("");
        }
    }

    private boolean isValidTimeFormat(String time) {
        if (time == null || time.isEmpty()) {
            return false;
        }
        if (!time.matches("^\\d{2}:\\d{2}$")) {
            return false;
        }
        String[] parts = time.split(":");
        int hour = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);
        return hour >= 0 && hour <= 23 && minute >= 0 && minute <= 59;
    }

    private boolean isStartBeforeEnd(String startTime, String endTime) {
        if (!isValidTimeFormat(startTime) || !isValidTimeFormat(endTime)) {
            return false;
        }
        return startTime.compareTo(endTime) < 0;
    }

    /**
     * 修改时段
     */
    private void modifyTimeSlot() {
        int selectedRow = timeSlotTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "请先选择一条时段记录", "提示", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = timeSlotTable.convertRowIndexToModel(selectedRow);
        String timeSlotId = timeSlotTableModel.getValueAt(modelRow, 0).toString();
        String currentSlotDate = timeSlotTableModel.getValueAt(modelRow, 1).toString();
        String currentWeekday = timeSlotTableModel.getValueAt(modelRow, 2).toString();
        String currentStartTime = timeSlotTableModel.getValueAt(modelRow, 3).toString();
        String currentEndTime = timeSlotTableModel.getValueAt(modelRow, 4).toString();
        String currentStatus = timeSlotTableModel.getValueAt(modelRow, 5).toString();

        JDialog dialog = new JDialog(this, "修改时段", true);
        dialog.setLayout(new GridLayout(8, 2, 10, 8));
        dialog.setSize(450, 380);
        dialog.setLocationRelativeTo(this);

        JLabel idLabel = new JLabel("时段编号：");
        JTextField idField = new JTextField(timeSlotId);
        idField.setEditable(false);

        JLabel dateLabel = new JLabel("日期：");
        JPanel datePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        String[] years = {"2026", "2027", "2028", "2029", "2030"};
        String[] months = {"01", "02", "03", "04", "05", "06", "07", "08", "09", "10", "11", "12"};
        String[] days = new String[31];
        for (int i = 1; i <= 31; i++) {
            days[i - 1] = String.format("%02d", i);
        }
        JComboBox<String> yearCombo = new JComboBox<>(years);
        JComboBox<String> monthCombo = new JComboBox<>(months);
        JComboBox<String> dayCombo = new JComboBox<>(days);
        if (currentSlotDate != null && !currentSlotDate.isEmpty() && !"null".equals(currentSlotDate)) {
            String[] dateParts = currentSlotDate.split("-");
            if (dateParts.length == 3) {
                yearCombo.setSelectedItem(dateParts[0]);
                monthCombo.setSelectedItem(dateParts[1]);
                dayCombo.setSelectedItem(dateParts[2]);
            }
        }
        datePanel.add(yearCombo);
        datePanel.add(new JLabel("年"));
        datePanel.add(monthCombo);
        datePanel.add(new JLabel("月"));
        datePanel.add(dayCombo);
        datePanel.add(new JLabel("日"));

        JLabel weekdayLabel = new JLabel("星期：");
        JTextField weekdayField = new JTextField(10);
        weekdayField.setEditable(false);
        weekdayField.setBackground(getBackground());
        weekdayField.setText(currentWeekday);

        JLabel startTimeLabel = new JLabel("开始时间：");
        JTextField startTimeField = new JTextField(currentStartTime);

        JLabel endTimeLabel = new JLabel("结束时间：");
        JTextField endTimeField = new JTextField(currentEndTime);

        JLabel statusLabel = new JLabel("状态：");
        String[] statusOptions = {"启用", "停用"};
        JComboBox<String> statusCombo = new JComboBox<>(statusOptions);
        statusCombo.setSelectedItem("启用".equals(currentStatus) ? "启用" : "停用");

        yearCombo.addActionListener(e -> updateWeekday(yearCombo, monthCombo, dayCombo, weekdayField));
        monthCombo.addActionListener(e -> updateWeekday(yearCombo, monthCombo, dayCombo, weekdayField));
        dayCombo.addActionListener(e -> updateWeekday(yearCombo, monthCombo, dayCombo, weekdayField));

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton confirmButton = new JButton("确认保存");
        JButton cancelButton = new JButton("取消");

        confirmButton.addActionListener(e -> {
            String year = (String) yearCombo.getSelectedItem();
            String month = (String) monthCombo.getSelectedItem();
            String day = (String) dayCombo.getSelectedItem();
            String slotDate = year + "-" + month + "-" + day;
            String startTime = startTimeField.getText().trim();
            String endTime = endTimeField.getText().trim();
            String status = (String) statusCombo.getSelectedItem();

            if (startTime.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "开始时间不能为空", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (endTime.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "结束时间不能为空", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!isValidTimeFormat(startTime)) {
                JOptionPane.showMessageDialog(dialog, "开始时间格式不正确，请输入 HH:mm 格式", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!isValidTimeFormat(endTime)) {
                JOptionPane.showMessageDialog(dialog, "结束时间格式不正确，请输入 HH:mm 格式", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (!isStartBeforeEnd(startTime, endTime)) {
                JOptionPane.showMessageDialog(dialog, "开始时间必须早于结束时间", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (status == null || status.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "状态不能为空", "提示", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String dbStatus = "启用".equals(status) ? "ACTIVE" : "DISABLED";
            String currentDbStatus = "启用".equals(currentStatus) ? "ACTIVE" : "DISABLED";

            boolean hasChanged = !slotDate.equals(currentSlotDate) ||
                    !startTime.equals(currentStartTime) ||
                    !endTime.equals(currentEndTime) ||
                    !dbStatus.equals(currentDbStatus);

            if (!hasChanged) {
                JOptionPane.showMessageDialog(dialog, "信息未发生变化", "提示", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            TimeSlot timeSlot = new TimeSlot();
            timeSlot.setTimeSlotId(timeSlotId);
            timeSlot.setSlotDate(slotDate);
            timeSlot.setStartTime(startTime);
            timeSlot.setEndTime(endTime);
            timeSlot.setStatus(dbStatus);

            try {
                timeSlotService.updateTimeSlot(timeSlot);
                JOptionPane.showMessageDialog(dialog, "修改时段成功", "成功", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                refreshTimeSlots();
                refreshCoachTimeSlotTables();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, ex.getMessage(), "修改失败", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelButton.addActionListener(e -> {
            dialog.dispose();
        });

        buttonPanel.add(confirmButton);
        buttonPanel.add(cancelButton);

        dialog.add(idLabel);
        dialog.add(idField);
        dialog.add(dateLabel);
        dialog.add(datePanel);
        dialog.add(weekdayLabel);
        dialog.add(weekdayField);
        dialog.add(startTimeLabel);
        dialog.add(startTimeField);
        dialog.add(endTimeLabel);
        dialog.add(endTimeField);
        dialog.add(statusLabel);
        dialog.add(statusCombo);
        dialog.add(new JLabel());
        dialog.add(buttonPanel);

        dialog.setVisible(true);
    }


    private void logout() {
        dispose();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    /**
     * 学员下拉框项包装类
     */
    class StudentComboItem {
        private final String studentId;
        private final String name;

        public StudentComboItem(String studentId, String name) {
            this.studentId = studentId;
            this.name = name;
        }

        public String getStudentId() {
            return studentId;
        }

        @Override
        public String toString() {
            return studentId + " " + name;
        }
    }

    /**
     * 加载学员下拉框
     */
    private void loadStudentComboBox(JComboBox<StudentComboItem> studentCombo) {
        studentCombo.removeAllItems();
        try {
            List<Student> students = adminService.listStudents();
            for (Student student : students) {
                studentCombo.addItem(new StudentComboItem(student.getStudentId(), student.getName()));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "加载学员列表失败", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 根据学员ID选中对应的学员
     */
    private void selectStudentByStudentId(JComboBox<StudentComboItem> studentCombo, String studentId) {
        if (studentId == null || studentId.isEmpty()) {
            return;
        }
        for (int i = 0; i < studentCombo.getItemCount(); i++) {
            StudentComboItem item = studentCombo.getItemAt(i);
            if (item != null && studentId.equals(item.getStudentId())) {
                studentCombo.setSelectedIndex(i);
                return;
            }
        }
        // 如果找不到对应的学员，默认选中第一项
        if (studentCombo.getItemCount() > 0) {
            studentCombo.setSelectedIndex(0);
        }
    }

    /**
     * 刷新所有预约表格
     */
    private void refreshAllBookingTables() {
        refreshBookingTable();
        refreshStudentBookingTable();
        refreshCoachBookingTable();
    }

    /**
     * 加载学员预约下拉框
     */
    private void loadStudentBookingComboBox() {
        studentBookingCombo.removeAllItems();
        try {
            List<Student> students = adminService.listStudents();
            for (Student student : students) {
                studentBookingCombo.addItem(new StudentComboItem(student.getStudentId(), student.getName()));
            }
            // 默认选中第一项
            if (studentBookingCombo.getItemCount() > 0) {
                studentBookingCombo.setSelectedIndex(0);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "加载学员列表失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 加载教练预约下拉框
     */
    private void loadCoachBookingComboBox() {
        coachBookingCombo.removeAllItems();
        try {
            List<Coach> coaches = adminService.listCoaches();
            for (Coach coach : coaches) {
                coachBookingCombo.addItem(new CoachComboItem(coach.getCoachId(), coach.getName()));
            }
            // 默认选中第一项
            if (coachBookingCombo.getItemCount() > 0) {
                coachBookingCombo.setSelectedIndex(0);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "加载教练列表失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 刷新学员预约表格
     */
    private void refreshStudentBookingTable() {
        StudentComboItem selectedItem = (StudentComboItem) studentBookingCombo.getSelectedItem();
        if (selectedItem == null) {
            return;
        }
        
        try {
            String studentId = selectedItem.getStudentId();
            List<Booking> bookings = adminService.listBookingsByStudent(studentId);
            studentBookingTableModel.setRowCount(0);
            
            for (Booking booking : bookings) {
                String coachInfo = booking.getCoachId();
                try {
                    Coach coach = coachService.getCoachById(booking.getCoachId());
                    if (coach != null) {
                        coachInfo = booking.getCoachId() + " " + coach.getName();
                    }
                } catch (Exception ex) {
                    // 如果查询教练信息失败，只显示教练编号
                }
                
                // 使用 booking 中保存的申请车型和科目（历史快照）
                String applyCarType = booking.getApplyCarType();
                String applySubject = booking.getApplySubject();
                String carTypeSubject = (applyCarType != null ? applyCarType : "未设置") 
                        + " / " + (applySubject != null ? applySubject : "未设置");
                
                studentBookingTableModel.addRow(new Object[]{
                        booking.getBookingId(),
                        coachInfo,
                        carTypeSubject,
                        booking.getBookingDate(),
                        booking.getTimeSlotId(),
                        getArrangementTypeChinese(booking.getArrangementType()),
                        getStatusChinese(booking.getStatus())
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "刷新学员预约失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 刷新教练预约表格
     */
    private void refreshCoachBookingTable() {
        CoachComboItem selectedItem = (CoachComboItem) coachBookingCombo.getSelectedItem();
        if (selectedItem == null) {
            return;
        }
        
        try {
            String coachId = selectedItem.getCoachId();
            List<Booking> bookings = adminService.listBookingsByCoach(coachId);
            coachBookingTableModel.setRowCount(0);
            
            for (Booking booking : bookings) {
                String studentInfo = booking.getStudentId();
                // 使用 booking 中保存的申请车型和科目（历史快照）
                String applyCarType = booking.getApplyCarType();
                String applySubject = booking.getApplySubject();
                String carTypeSubject = (applyCarType != null ? applyCarType : "未设置") 
                        + " / " + (applySubject != null ? applySubject : "未设置");
                
                try {
                    Student student = studentService.getStudentProfile(booking.getStudentId());
                    if (student != null) {
                        studentInfo = booking.getStudentId() + " " + student.getName();
                    }
                } catch (Exception ex) {
                    // 如果查询学员信息失败，只显示学员编号
                }
                
                coachBookingTableModel.addRow(new Object[]{
                        booking.getBookingId(),
                        studentInfo,
                        carTypeSubject,
                        booking.getBookingDate(),
                        booking.getTimeSlotId(),
                        getArrangementTypeChinese(booking.getArrangementType()),
                        getStatusChinese(booking.getStatus())
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "刷新教练预约失败：" + ex.getMessage(), "错误", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * 获取安排类型中文
     */
    private String getArrangementTypeChinese(String type) {
        if (type == null) {
            return "";
        }
        switch (type) {
            case "STUDENT":
            case "APPLICATION":
                return "学员申请";
            case "ADMIN":
                return "管理员安排";
            default:
                return type;
        }
    }

    /**
     * 获取状态中文
     */
    private String getStatusChinese(String status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case "PENDING":
                return "待审核";
            case "APPROVED":
                return "已通过";
            case "CANCELLED":
                return "已取消";
            case "COMPLETED":
                return "已完成";
            default:
                return status;
        }
    }

    /**
     * 教练下拉框项类
     */
    public static class CoachComboItem {
        private final String coachId;
        private final String name;

        public CoachComboItem(String coachId, String name) {
            this.coachId = coachId;
            this.name = name;
        }

        public String getCoachId() {
            return coachId;
        }

        public String getName() {
            return name;
        }

        @Override
        public String toString() {
            return coachId + " " + name;
        }
    }
    
    /**
     * 刷新所有与学员相关的视图
     * 当学员信息（如姓名）修改后调用
     *
     * @param studentId 修改的学员ID，用于保持下拉框选中状态
     */
    private void refreshAllStudentRelatedViews(String studentId) {
        // 刷新全局预约表格
        refreshBookingTable();
        
        // 刷新学员预约视角相关组件
        if (studentBookingCombo != null) {
            // 记录当前选中的学员ID
            String selectedStudentId = null;
            if (studentBookingCombo.getSelectedItem() != null) {
                StudentComboItem selected = (StudentComboItem) studentBookingCombo.getSelectedItem();
                selectedStudentId = selected.getStudentId();
            }
            
            // 重新加载学员下拉框
            loadStudentBookingComboBox();
            
            // 恢复选中状态，如果原选中的学员仍存在
            if (selectedStudentId != null) {
                for (int i = 0; i < studentBookingCombo.getItemCount(); i++) {
                    StudentComboItem item = (StudentComboItem) studentBookingCombo.getItemAt(i);
                    if (item.getStudentId().equals(selectedStudentId)) {
                        studentBookingCombo.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }
        
        // 刷新学员预约视角表格
        refreshStudentBookingTable();
    }
    
    /**
     * 刷新所有与教练相关的视图
     * 当教练信息（如姓名）修改后调用
     *
     * @param coachId 修改的教练ID，用于保持下拉框选中状态
     */
    private void refreshAllCoachRelatedViews(String coachId) {
        // 刷新全局预约表格
        refreshBookingTable();
        
        // 刷新教练预约视角相关组件
        if (coachBookingCombo != null) {
            // 记录当前选中的教练ID
            String selectedCoachId = null;
            if (coachBookingCombo.getSelectedItem() != null) {
                CoachComboItem selected = (CoachComboItem) coachBookingCombo.getSelectedItem();
                selectedCoachId = selected.getCoachId();
            }
            
            // 重新加载教练下拉框
            loadCoachBookingComboBox();
            
            // 恢复选中状态，如果原选中的教练仍存在
            if (selectedCoachId != null) {
                for (int i = 0; i < coachBookingCombo.getItemCount(); i++) {
                    CoachComboItem item = (CoachComboItem) coachBookingCombo.getItemAt(i);
                    if (item != null && item.getCoachId().equals(selectedCoachId)) {
                        coachBookingCombo.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }
        
        // 刷新教练预约视角表格
        refreshCoachBookingTable();
        
        // 刷新练车时段管理中的教练下拉框
        if (coachTimeSlotCombo != null) {
            // 记录当前选中的教练ID
            String selectedCoachId = null;
            if (coachTimeSlotCombo.getSelectedItem() != null) {
                String selected = (String) coachTimeSlotCombo.getSelectedItem();
                if (selected != null && !selected.isEmpty()) {
                    selectedCoachId = selected.split(" ")[0];
                }
            }
            
            // 重新加载教练下拉框
            refreshCoachList(coachTimeSlotCombo);
            
            // 恢复选中状态，如果原选中的教练仍存在
            if (selectedCoachId != null) {
                for (int i = 0; i < coachTimeSlotCombo.getItemCount(); i++) {
                    String item = (String) coachTimeSlotCombo.getItemAt(i);
                    if (item != null && item.startsWith(selectedCoachId + " ")) {
                        coachTimeSlotCombo.setSelectedIndex(i);
                        // 刷新该教练的时段表格
                        refreshCoachTimeSlotTables();
                        break;
                    }
                }
            }
        }
    }
}