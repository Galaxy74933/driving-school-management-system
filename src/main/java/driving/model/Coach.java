package driving.model;

/**
 * 教练信息类
 * 用于存储教练的详细信息，包括执教车型、可教授科目等
 */
public class Coach {
    /** 教练编号，系统主键 */
    private String coachId;
    /** 关联的User表ID */
    private String userId;
    /** 教练姓名 */
    private String name;
    /** 执教车型 */
    private String teachCarType;
    /** 可教授的科目 */
    private String availableSubjects;
    /** 不可预约的时间段 */
    private String unavailableTime;

    public Coach() {}

    public Coach(String coachId, String userId, String name, String teachCarType, String availableSubjects, String unavailableTime) {
        this.coachId = coachId;
        this.userId = userId;
        this.name = name;
        this.teachCarType = teachCarType;
        this.availableSubjects = availableSubjects;
        this.unavailableTime = unavailableTime;
    }

    public String getCoachId() { return coachId; }
    public void setCoachId(String coachId) { this.coachId = coachId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getTeachCarType() { return teachCarType; }
    public void setTeachCarType(String teachCarType) { this.teachCarType = teachCarType; }
    public String getAvailableSubjects() { return availableSubjects; }
    public void setAvailableSubjects(String availableSubjects) { this.availableSubjects = availableSubjects; }
    public String getUnavailableTime() { return unavailableTime; }
    public void setUnavailableTime(String unavailableTime) { this.unavailableTime = unavailableTime; }

    @Override
    public String toString() {
        return coachId + " - " + name;
    }
}