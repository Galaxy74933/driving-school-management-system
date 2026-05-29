package driving.model;

/**
 * 用户基础信息类
 * 用于存储系统用户的基本信息，包括登录账号、密码、姓名等
 */
public class User {
    /** 用户ID，系统主键 */
    private String userId;
    /** 登录账号（学员/教练编号） */
    private String account;
    /** 登录密码 */
    private String password;
    /** 用户真实姓名 */
    private String name;
    /** 用户角色：学员/教练/管理员 */
    private String role;
    /** 联系电话 */
    private String phone;
    /** 用户状态：待注册/已注册/已禁用 */
    private String status;

    public User() {}

    public User(String userId, String account, String password, String name, String role, String phone, String status) {
        this.userId = userId;
        this.account = account;
        this.password = password;
        this.name = name;
        this.role = role;
        this.phone = phone;
        this.status = status;
    }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return "User{" + "userId='" + userId + '\'' + ", account='" + account + '\'' + ", name='" + name + '\'' + ", role='" + role + '\'' + '}';
    }
}