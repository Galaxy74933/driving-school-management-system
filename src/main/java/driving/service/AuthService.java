package driving.service;

import driving.dao.CoachDao;
import driving.dao.StudentDao;
import driving.dao.UserDao;
import driving.enums.Role;
import driving.enums.UserStatus;
import driving.exception.BusinessException;
import driving.model.Coach;
import driving.model.Student;
import driving.model.User;

/**
 * 认证服务类
 * 处理用户注册和登录相关业务逻辑。
 */
public class AuthService {
    private final UserDao userDao = new UserDao();
    private final StudentDao studentDao = new StudentDao();
    private final CoachDao coachDao = new CoachDao();

    /**
     * 学员注册。
     *
     * @param studentId 学员编号
     * @param name 姓名
     * @param password 密码
     * @return 注册成功的用户对象
     */
    public User registerStudent(String studentId, String name, String password) {
        if (isAccountRegistered(studentId)) {
            throw new BusinessException("该学员已注册，请直接登录");
        }
        Student student = studentDao.findById(studentId);
        if (student == null) {
            throw new BusinessException("学员编号不存在");
        }
        if (!student.getName().equals(name)) {
            throw new BusinessException("姓名与编号不匹配");
        }
        User user = new User();
        user.setUserId("U_" + studentId);
        user.setAccount(studentId);
        user.setPassword(password);
        user.setName(name);
        user.setRole(Role.STUDENT.name());
        user.setStatus(UserStatus.REGISTERED.name());
        userDao.add(user);
        student.setUserId(user.getUserId());
        studentDao.update(student);
        return user;
    }

    /**
     * 教练注册。
     *
     * @param coachId 教练编号
     * @param name 姓名
     * @param password 密码
     * @return 注册成功的用户对象
     */
    public User registerCoach(String coachId, String name, String password) {
        if (isAccountRegistered(coachId)) {
            throw new BusinessException("该教练已注册，请直接登录");
        }
        Coach coach = coachDao.findById(coachId);
        if (coach == null) {
            throw new BusinessException("教练编号不存在");
        }
        if (!coach.getName().equals(name)) {
            throw new BusinessException("姓名与编号不匹配");
        }
        User user = new User();
        user.setUserId("U_" + coachId);
        user.setAccount(coachId);
        user.setPassword(password);
        user.setName(name);
        user.setRole(Role.COACH.name());
        user.setStatus(UserStatus.REGISTERED.name());
        userDao.add(user);
        coach.setUserId(user.getUserId());
        coachDao.update(coach);
        return user;
    }

    /**
     * 用户登录。
     *
     * @param account 账号
     * @param password 密码
     * @return 登录成功的用户对象
     */
    public User login(String account, String password) {
        User user = userDao.findByAccount(account);
        if (user == null || !password.equals(user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }
        if (UserStatus.DISABLED.name().equals(user.getStatus())) {
            throw new BusinessException("账号已停用，请联系管理员");
        }
        return user;
    }

    private boolean isAccountRegistered(String account) {
        return userDao.findByAccount(account) != null;
    }
}
