package driving.model;

/**
 * 练车预约类
 * 用于存储学员的练车预约信息，包括预约的教练、时间、练车类型等
 */
public class Booking {
    /** 预约编号，系统主键 */
    private String bookingId;
    /** 学员编号（外键） */
    private String studentId;
    /** 教练编号（外键） */
    private String coachId;
    /** 预约练车日期 */
    private String bookingDate;
    /** 时段ID */
    private String timeSlotId;
    /** 安排类型：学员申请/管理员安排 */
    private String arrangementType;
    /** 预约状态：待审核/已通过/已拒绝/已完成/已取消 */
    private String status;
    /** 是否夜间练车（影响学时折算） */
    private Boolean isNightPractice;
    /** 是否节假日练车（影响学时折算） */
    private Boolean isHolidayPractice;
    /** 是否模拟考场训练（影响学时折算） */
    private Boolean isSimulationExam;
    /** 申请车型（预约创建时的目标车型，作为历史快照） */
    private String applyCarType;
    /** 申请科目（预约创建时的当前科目，作为历史快照） */
    private String applySubject;

    public Booking() {}

    public Booking(String bookingId, String studentId, String coachId, String bookingDate,
                   String timeSlotId, String arrangementType, String status,
                   Boolean isNightPractice, Boolean isHolidayPractice, Boolean isSimulationExam) {
        this.bookingId = bookingId;
        this.studentId = studentId;
        this.coachId = coachId;
        this.bookingDate = bookingDate;
        this.timeSlotId = timeSlotId;
        this.arrangementType = arrangementType;
        this.status = status;
        this.isNightPractice = isNightPractice;
        this.isHolidayPractice = isHolidayPractice;
        this.isSimulationExam = isSimulationExam;
    }

    public String getApplyCarType() { return applyCarType; }
    public void setApplyCarType(String applyCarType) { this.applyCarType = applyCarType; }
    public String getApplySubject() { return applySubject; }
    public void setApplySubject(String applySubject) { this.applySubject = applySubject; }

    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getCoachId() { return coachId; }
    public void setCoachId(String coachId) { this.coachId = coachId; }
    public String getBookingDate() { return bookingDate; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }
    public String getTimeSlotId() { return timeSlotId; }
    public void setTimeSlotId(String timeSlotId) { this.timeSlotId = timeSlotId; }
    public String getArrangementType() { return arrangementType; }
    public void setArrangementType(String arrangementType) { this.arrangementType = arrangementType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Boolean getIsNightPractice() { return isNightPractice; }
    public void setIsNightPractice(Boolean isNightPractice) { this.isNightPractice = isNightPractice; }
    public Boolean getIsHolidayPractice() { return isHolidayPractice; }
    public void setIsHolidayPractice(Boolean isHolidayPractice) { this.isHolidayPractice = isHolidayPractice; }
    public Boolean getIsSimulationExam() { return isSimulationExam; }
    public void setIsSimulationExam(Boolean isSimulationExam) { this.isSimulationExam = isSimulationExam; }

    @Override
    public String toString() {
        return "Booking{" + "bookingId='" + bookingId + '\'' + ", studentId='" + studentId + '\'' + ", coachId='" + coachId + '\'' + ", bookingDate='" + bookingDate + '\'' + ", status='" + status + '\'' + '}';
    }
}