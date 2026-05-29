package driving.service;

import driving.dao.HourRecordDao;
import driving.dao.StudentDao;
import driving.exception.BusinessException;
import driving.model.HourRecord;
import driving.model.Student;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * 学员查询服务类
 * 提供学员信息与学时查询能力。
 */
public class StudentService {
    private final StudentDao studentDao = new StudentDao();
    private final HourRecordDao hourRecordDao = new HourRecordDao();

    /**
     * 查询学员档案信息
     *
     * @param studentId 学员编号
     * @return 学员对象
     */
    public Student getStudentProfile(String studentId) {
        Student student = studentDao.findById(studentId);
        if (student == null) {
            throw new BusinessException("未找到学员信息");
        }
        return student;
    }

    /**
     * 查询学员累计有效学时
     *
     * @param studentId 学员编号
     * @return 累计有效学时
     */
    public double getStudentHours(String studentId) {
        Student student = getStudentProfile(studentId);
        return student.getTotalEffectiveHours() == null ? 0.0 : student.getTotalEffectiveHours();
    }

    /**
     * 根据 hour_records 刷新学员累计学时和练车次数
     * 
     * @param studentId 学员编号
     * @return 更新后的学员对象
     */
    public Student refreshStudentLearningSummary(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new BusinessException("学员编号不能为空");
        }

        Student student = studentDao.findById(studentId);
        if (student == null) {
            throw new BusinessException("学员不存在");
        }

        // 查询该学员所有学时记录
        List<HourRecord> hourRecords = hourRecordDao.findByStudentId(studentId);

        // 计算累计有效学时（保留1位小数）
        BigDecimal totalEffectiveHours = BigDecimal.ZERO;
        for (HourRecord record : hourRecords) {
            if (record.getEffectiveHours() != null) {
                totalEffectiveHours = totalEffectiveHours.add(BigDecimal.valueOf(record.getEffectiveHours()));
            }
        }
        totalEffectiveHours = totalEffectiveHours.setScale(1, RoundingMode.HALF_UP);

        // 计算累计练车次数
        int totalPracticeCount = hourRecords.size();

        // 更新学员对象
        student.setTotalEffectiveHours(totalEffectiveHours.doubleValue());
        student.setTotalPracticeCount(totalPracticeCount);

        // 保存到数据库
        studentDao.update(student);

        return student;
    }

    /**
     * 批量刷新所有学员的累计学时和练车次数
     */
    public void refreshAllStudentLearningSummary() {
        List<Student> students = studentDao.findAll();
        for (Student student : students) {
            try {
                refreshStudentLearningSummary(student.getStudentId());
            } catch (Exception e) {
                // 单个学员刷新失败不影响其他学员
            }
        }
    }

    /**
     * 获取学员学时统计信息
     * 
     * @param studentId 学员编号
     * @return 包含 totalEffectiveHours 和 totalPracticeCount 的数组
     */
    public double[] getStudentLearningStats(String studentId) {
        List<HourRecord> hourRecords = hourRecordDao.findByStudentId(studentId);
        
        BigDecimal totalEffectiveHours = BigDecimal.ZERO;
        for (HourRecord record : hourRecords) {
            if (record.getEffectiveHours() != null) {
                totalEffectiveHours = totalEffectiveHours.add(BigDecimal.valueOf(record.getEffectiveHours()));
            }
        }
        totalEffectiveHours = totalEffectiveHours.setScale(1, RoundingMode.HALF_UP);

        return new double[]{totalEffectiveHours.doubleValue(), hourRecords.size()};
    }
}
