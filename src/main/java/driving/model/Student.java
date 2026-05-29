package driving.model;

/**
 * 学员信息类
 * 用于存储学员的详细信息，包括学车进度、准驾车型、学时等
 */
public class Student {
    /** 学员编号，系统主键 */
    private String studentId;
    /** 关联的User表ID */
    private String userId;
    /** 学员姓名 */
    private String name;
    /** 当前准驾车型（已持有的驾照类型） */
    private String currentCarType;
    /** 目标准驾车型（正在学习的驾照类型） */
    private String targetCarType;
    /** 当前学习科目 */
    private String currentSubject;
    /** 累计有效学时 */
    private Double totalEffectiveHours;
    /** 学习状态 */
    private String studyStatus;
    /** 累计练车次数 */
    private Integer totalPracticeCount;
    /** 最后练车时间 */
    private String lastPracticeTime;

    public Student() {}

    public Student(String studentId, String userId, String name, String currentCarType, String targetCarType,
                   String currentSubject, Double totalEffectiveHours, String studyStatus,
                   Integer totalPracticeCount, String lastPracticeTime) {
        this.studentId = studentId;
        this.userId = userId;
        this.name = name;
        this.currentCarType = currentCarType;
        this.targetCarType = targetCarType;
        this.currentSubject = currentSubject;
        this.totalEffectiveHours = totalEffectiveHours;
        this.studyStatus = studyStatus;
        this.totalPracticeCount = totalPracticeCount;
        this.lastPracticeTime = lastPracticeTime;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCurrentCarType() { return currentCarType; }
    public void setCurrentCarType(String currentCarType) { this.currentCarType = currentCarType; }
    public String getTargetCarType() { return targetCarType; }
    public void setTargetCarType(String targetCarType) { this.targetCarType = targetCarType; }
    public String getCurrentSubject() { return currentSubject; }
    public void setCurrentSubject(String currentSubject) { this.currentSubject = currentSubject; }
    public Double getTotalEffectiveHours() { return totalEffectiveHours; }
    public void setTotalEffectiveHours(Double totalEffectiveHours) { this.totalEffectiveHours = totalEffectiveHours; }
    public String getStudyStatus() { return studyStatus; }
    public void setStudyStatus(String studyStatus) { this.studyStatus = studyStatus; }
    public Integer getTotalPracticeCount() { return totalPracticeCount; }
    public void setTotalPracticeCount(Integer totalPracticeCount) { this.totalPracticeCount = totalPracticeCount; }
    public String getLastPracticeTime() { return lastPracticeTime; }
    public void setLastPracticeTime(String lastPracticeTime) { this.lastPracticeTime = lastPracticeTime; }

    @Override
    public String toString() {
        return "Student{" + "studentId='" + studentId + '\'' + ", userId='" + userId + '\'' + ", targetCarType='" + targetCarType + '\'' + ", totalEffectiveHours=" + totalEffectiveHours + '}';
    }
}