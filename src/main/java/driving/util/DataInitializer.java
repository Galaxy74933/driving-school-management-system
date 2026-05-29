package driving.util;

import driving.dao.CoachDao;
import driving.dao.StudentDao;
import driving.dao.UserDao;
import driving.enums.Role;
import driving.enums.UserStatus;
import driving.model.Coach;
import driving.model.Student;
import driving.model.User;

/**
 * 演示数据初始化工具类
 */
public final class DataInitializer {
    private static final UserDao USER_DAO = new UserDao();
    private static final StudentDao STUDENT_DAO = new StudentDao();
    private static final CoachDao COACH_DAO = new CoachDao();

    private DataInitializer() {
    }

    /**
     * 初始化系统演示数据。
     */
    public static synchronized void init() {
        initAdmin();
        initStudents();
        initCoaches();
    }

    private static void initAdmin() {
        if (USER_DAO.findByAccount("admin") != null) {
            return;
        }
        User admin = new User();
        admin.setUserId("U_ADMIN");
        admin.setAccount("admin");
        admin.setPassword("123456");
        admin.setName("管理员");
        admin.setRole(Role.ADMIN.name());
        admin.setStatus(UserStatus.REGISTERED.name());
        USER_DAO.add(admin);
    }

    private static void initStudents() {
        // S001 王小放 - C1 - 科目三 - 0.0学时 - 已启用
        if (STUDENT_DAO.findById("S001") == null) {
            Student student1 = new Student();
            student1.setStudentId("S001");
            student1.setName("王小放");
            student1.setTargetCarType("C1");
            student1.setTotalEffectiveHours(0.0);
            student1.setTotalPracticeCount(0);
            student1.setCurrentSubject("科目三");
            student1.setStudyStatus("学习中");
            STUDENT_DAO.add(student1);
        }
        initStudentUser("S001", "王小放", Role.STUDENT, UserStatus.REGISTERED);

        // S002 酷小滕 - C2 - 科目三 - 6.0学时 - 待注册
        if (STUDENT_DAO.findById("S002") == null) {
            Student student2 = new Student();
            student2.setStudentId("S002");
            student2.setName("酷小滕");
            student2.setTargetCarType("C2");
            student2.setTotalEffectiveHours(6.0);
            student2.setTotalPracticeCount(0);
            student2.setCurrentSubject("科目三");
            student2.setStudyStatus("学习中");
            STUDENT_DAO.add(student2);
        }
        initStudentUser("S002", "酷小滕", Role.STUDENT, UserStatus.REGISTERED);

        // S100 杨小光 - C1 - 科目二 - 0.0学时 - 已启用
        if (STUDENT_DAO.findById("S100") == null) {
            Student student3 = new Student();
            student3.setStudentId("S100");
            student3.setName("杨小光");
            student3.setTargetCarType("C1");
            student3.setTotalEffectiveHours(0.0);
            student3.setTotalPracticeCount(0);
            student3.setCurrentSubject("科目二");
            student3.setStudyStatus("学习中");
            STUDENT_DAO.add(student3);
        }
        initStudentUser("S100", "杨小光", Role.STUDENT, UserStatus.REGISTERED);

        // S101 李小磊 - C2 - 科目一 - 0.0学时 - 待注册
        if (STUDENT_DAO.findById("S101") == null) {
            Student student4 = new Student();
            student4.setStudentId("S101");
            student4.setName("李小磊");
            student4.setTargetCarType("C2");
            student4.setTotalEffectiveHours(0.0);
            student4.setTotalPracticeCount(0);
            student4.setCurrentSubject("科目一");
            student4.setStudyStatus("学习中");
            STUDENT_DAO.add(student4);
        }
        initStudentUser("S101", "李小磊", Role.STUDENT, UserStatus.REGISTERED);
    }
    
    private static void initStudentUser(String studentId, String name, Role role, UserStatus status) {
        if (USER_DAO.findByAccount(studentId) != null) {
            return;
        }
        User user = new User();
        user.setUserId("U_" + studentId);
        user.setAccount(studentId);
        user.setPassword("123456");
        user.setName(name);
        user.setRole(role.name());
        user.setStatus(status.name());
        USER_DAO.add(user);
    }

    private static void initCoaches() {
        // C001 王教练 - C1 - 科目一,科目二,科目三,科目四 - 待注册
        if (COACH_DAO.findById("C001") == null) {
            Coach coach1 = new Coach();
            coach1.setCoachId("C001");
            coach1.setName("王教练");
            coach1.setTeachCarType("C1");
            coach1.setAvailableSubjects("科目一,科目二,科目三,科目四");
            COACH_DAO.add(coach1);
        }
        initCoachUser("C001", "王教练", Role.COACH, UserStatus.REGISTERED);

        // C002 赵教练 - C2 - 科目一,科目二,科目三,科目四 - 待注册
        if (COACH_DAO.findById("C002") == null) {
            Coach coach2 = new Coach();
            coach2.setCoachId("C002");
            coach2.setName("赵教练");
            coach2.setTeachCarType("C2");
            coach2.setAvailableSubjects("科目一,科目二,科目三,科目四");
            COACH_DAO.add(coach2);
        }
        initCoachUser("C002", "赵教练", Role.COACH, UserStatus.REGISTERED);

        // C100 李教练 - C2 - 科目一,科目二,科目三,科目四 - 已启用
        if (COACH_DAO.findById("C100") == null) {
            Coach coach3 = new Coach();
            coach3.setCoachId("C100");
            coach3.setName("李教练");
            coach3.setTeachCarType("C2");
            coach3.setAvailableSubjects("科目一,科目二,科目三,科目四");
            COACH_DAO.add(coach3);
        }
        initCoachUser("C100", "李教练", Role.COACH, UserStatus.REGISTERED);

        // C101 张教练 - C2 - 科目一 - 待注册
        if (COACH_DAO.findById("C101") == null) {
            Coach coach4 = new Coach();
            coach4.setCoachId("C101");
            coach4.setName("张教练");
            coach4.setTeachCarType("C2");
            coach4.setAvailableSubjects("科目一");
            COACH_DAO.add(coach4);
        }
        initCoachUser("C101", "张教练", Role.COACH, UserStatus.REGISTERED);
    }
    
    private static void initCoachUser(String coachId, String name, Role role, UserStatus status) {
        if (USER_DAO.findByAccount(coachId) != null) {
            return;
        }
        User user = new User();
        user.setUserId("U_" + coachId);
        user.setAccount(coachId);
        user.setPassword("123456");
        user.setName(name);
        user.setRole(role.name());
        user.setStatus(status.name());
        USER_DAO.add(user);
    }
}
