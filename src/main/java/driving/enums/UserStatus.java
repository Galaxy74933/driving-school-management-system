package driving.enums;

/**
 * 用户状态枚举
 * 用于标识用户的注册状态
 */
public enum UserStatus {
    /** 待注册 - 管理员已录入信息但用户未注册 */
    UNREGISTERED("待注册"),
    /** 已注册 - 用户已完成注册，可正常登录 */
    REGISTERED("已注册"),
    /** 已禁用 - 用户账号被管理员停用 */
    DISABLED("已禁用");
    
    private final String description;
    
    UserStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    public static UserStatus fromDescription(String description) {
        for (UserStatus status : values()) {
            if (status.description.equals(description)) {
                return status;
            }
        }
        return null;
    }
}