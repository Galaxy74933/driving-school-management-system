package driving.enums;

/**
 * 安排类型枚举
 * 用于区分预约的来源
 */
public enum ArrangementType {
    /** 学员申请 - 学员主动提交的预约申请 */
    APPLICATION("学员申请"),
    /** 管理员安排 - 管理员直接安排的练车（不可被学员/教练修改） */
    ADMIN("管理员安排");
    
    private final String description;
    
    ArrangementType(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
    
    public static ArrangementType fromDescription(String description) {
        for (ArrangementType type : values()) {
            if (type.description.equals(description)) {
                return type;
            }
        }
        return null;
    }
}