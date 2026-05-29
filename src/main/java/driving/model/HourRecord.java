package driving.model;

/**
 * 学时记录类
 * 用于存储学员每次练车的学时记录，包括原始学时和有效学时
 */
public class HourRecord {
    private String recordId;
    private String studentId;
    private String bookingId;
    private String practiceDate;
    private Double originalHours;
    private Double effectiveHours;
    private String subject;
    private String coachId;
    private String recordTime;

    public HourRecord() {}

    public HourRecord(String recordId, String studentId, String bookingId, String practiceDate, Double originalHours,
                      Double effectiveHours, String subject, String coachId, String recordTime) {
        this.recordId = recordId;
        this.studentId = studentId;
        this.bookingId = bookingId;
        this.practiceDate = practiceDate;
        this.originalHours = originalHours;
        this.effectiveHours = effectiveHours;
        this.subject = subject;
        this.coachId = coachId;
        this.recordTime = recordTime;
    }

    public String getRecordId() { return recordId; }
    public void setRecordId(String recordId) { this.recordId = recordId; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public String getPracticeDate() { return practiceDate; }
    public void setPracticeDate(String practiceDate) { this.practiceDate = practiceDate; }
    public Double getOriginalHours() { return originalHours; }
    public void setOriginalHours(Double originalHours) { this.originalHours = originalHours; }
    public Double getEffectiveHours() { return effectiveHours; }
    public void setEffectiveHours(Double effectiveHours) { this.effectiveHours = effectiveHours; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getCoachId() { return coachId; }
    public void setCoachId(String coachId) { this.coachId = coachId; }
    public String getRecordTime() { return recordTime; }
    public void setRecordTime(String recordTime) { this.recordTime = recordTime; }

    @Override
    public String toString() {
        return "HourRecord{" + "recordId='" + recordId + '\'' + ", studentId='" + studentId + '\'' + ", bookingId='" + bookingId + '\'' + ", originalHours=" + originalHours + ", effectiveHours=" + effectiveHours + '}';
    }
}