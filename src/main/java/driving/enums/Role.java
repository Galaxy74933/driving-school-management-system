package driving.enums;

/**
 * 用户角色枚举
 * 用于区分系统中的三种用户角色
 */
public enum Role {
    /** 学员 */
    STUDENT("学员"),
    /** 教练 */
    COACH("教练"),
    /** 管理员 */
    ADMIN("管理员");
    
    private final String description;
    
    Role(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    public static Role fromDescription(String description) {
        for (Role role : values()) {
            if (role.description.equals(description)) {
                return role;
            }
        }
        return null;
    }
}