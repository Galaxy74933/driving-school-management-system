package driving.enums;

/**
 * 预约状态枚举
 * 用于标识练车预约的状态流转
 */
public enum BookingStatus {
    PENDING("待审核"),
    APPROVED("已通过"),
    CANCELLED("已取消"),
    COMPLETED("已完成");

    private final String description;

    BookingStatus(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public static BookingStatus fromDescription(String description) {
        for (BookingStatus status : values()) {
            if (status.description.equals(description)) {
                return status;
            }
        }
        return null;
    }
}