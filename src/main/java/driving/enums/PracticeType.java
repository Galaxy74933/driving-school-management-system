package driving.enums;

/**
 * 练车类型枚举
 * 用于区分不同的练车类型，对应不同的学时折算策略
 */
public enum PracticeType {
    /** 普通练车 - 学时按原始时长统计 */
    NORMAL("普通练车", 1.0),
    /** 夜间练车 - 学时按1.1倍计入（福利加成） */
    NIGHT("夜间练车", 1.1),
    /** 节假日练车 - 学时按1.1倍计入（福利加成） */
    HOLIDAY("节假日练车", 1.1),
    /** 模拟考场 - 学时按1.2倍计入 */
    SIMULATION("模拟考场", 1.2);
    
    private final String description;
    private final double multiplier;
    
    PracticeType(String description, double multiplier) {
        this.description = description;
        this.multiplier = multiplier;
    }
    
    public String getDescription() {
        return description;
    }
    
    /** 获取学时折算系数 */
    public double getMultiplier() {
        return multiplier;
    }
    
    public static PracticeType fromDescription(String description) {
        for (PracticeType type : values()) {
            if (type.description.equals(description)) {
                return type;
            }
        }
        return null;
    }
    
    public static PracticeType fromMultiplier(double multiplier) {
        for (PracticeType type : values()) {
            if (type.multiplier == multiplier) {
                return type;
            }
        }
        return null;
    }
}