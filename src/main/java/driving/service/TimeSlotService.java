package driving.service;

import driving.dao.TimeSlotDao;
import driving.exception.BusinessException;
import driving.model.TimeSlot;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.DayOfWeek;
import java.util.List;

/**
 * 练车时段服务类
 * 处理时段相关的业务逻辑。
 */
public class TimeSlotService {
    private final TimeSlotDao timeSlotDao = new TimeSlotDao();

    /**
     * 新增时段。
     *
     * @param timeSlot 时段对象
     */
    public void addTimeSlot(TimeSlot timeSlot) {
        if (timeSlot.getTimeSlotId() == null || timeSlot.getTimeSlotId().trim().isEmpty()) {
            throw new BusinessException("时段编号不能为空");
        }
        if (timeSlot.getSlotDate() == null || timeSlot.getSlotDate().trim().isEmpty()) {
            throw new BusinessException("日期不能为空");
        }
        
        validateDate(timeSlot.getSlotDate());
        
        String weekday = calculateWeekday(timeSlot.getSlotDate());
        timeSlot.setWeekday(weekday);

        if (timeSlot.getStartTime() == null || timeSlot.getStartTime().trim().isEmpty()) {
            throw new BusinessException("开始时间不能为空");
        }
        if (timeSlot.getEndTime() == null || timeSlot.getEndTime().trim().isEmpty()) {
            throw new BusinessException("结束时间不能为空");
        }

        if (timeSlotDao.findById(timeSlot.getTimeSlotId().trim()) != null) {
            throw new BusinessException("时段编号 " + timeSlot.getTimeSlotId() + " 已存在");
        }

        if (timeSlot.getStatus() == null || timeSlot.getStatus().trim().isEmpty()) {
            timeSlot.setStatus("ACTIVE");
        }

        timeSlotDao.add(timeSlot);
    }

    /**
     * 获取所有时段列表。
     *
     * @return 所有时段集合
     */
    public List<TimeSlot> listTimeSlots() {
        return timeSlotDao.findAll();
    }

    /**
     * 获取所有启用的时段列表。
     *
     * @return 启用的时段集合
     */
    public List<TimeSlot> listActiveTimeSlots() {
        return timeSlotDao.findActive();
    }

    /**
     * 根据时段编号获取时段对象。
     *
     * @param timeSlotId 时段编号
     * @return 时段对象，如果不存在返回 null
     */
    public TimeSlot getTimeSlotById(String timeSlotId) {
        if (timeSlotId == null || timeSlotId.trim().isEmpty()) {
            return null;
        }
        return timeSlotDao.findById(timeSlotId.trim());
    }

    /**
     * 修改时段信息。
     *
     * @param timeSlot 时段对象
     */
    public void updateTimeSlot(TimeSlot timeSlot) {
        if (timeSlot.getTimeSlotId() == null || timeSlot.getTimeSlotId().trim().isEmpty()) {
            throw new BusinessException("时段编号不能为空");
        }
        if (timeSlot.getSlotDate() == null || timeSlot.getSlotDate().trim().isEmpty()) {
            throw new BusinessException("日期不能为空");
        }
        
        validateDate(timeSlot.getSlotDate());
        
        String weekday = calculateWeekday(timeSlot.getSlotDate());
        timeSlot.setWeekday(weekday);

        if (timeSlot.getStartTime() == null || timeSlot.getStartTime().trim().isEmpty()) {
            throw new BusinessException("开始时间不能为空");
        }
        if (timeSlot.getEndTime() == null || timeSlot.getEndTime().trim().isEmpty()) {
            throw new BusinessException("结束时间不能为空");
        }

        TimeSlot existing = timeSlotDao.findById(timeSlot.getTimeSlotId().trim());
        if (existing == null) {
            throw new BusinessException("时段不存在");
        }

        timeSlotDao.update(timeSlot);
    }

    /**
     * 启用时段。
     *
     * @param timeSlotId 时段编号
     */
    public void enableTimeSlot(String timeSlotId) {
        if (timeSlotId == null || timeSlotId.trim().isEmpty()) {
            throw new BusinessException("时段编号不能为空");
        }

        TimeSlot timeSlot = timeSlotDao.findById(timeSlotId.trim());
        if (timeSlot == null) {
            throw new BusinessException("时段不存在");
        }

        timeSlotDao.updateStatus(timeSlotId.trim(), "ACTIVE");
    }

    /**
     * 停用时段。
     *
     * @param timeSlotId 时段编号
     */
    public void disableTimeSlot(String timeSlotId) {
        if (timeSlotId == null || timeSlotId.trim().isEmpty()) {
            throw new BusinessException("时段编号不能为空");
        }

        TimeSlot timeSlot = timeSlotDao.findById(timeSlotId.trim());
        if (timeSlot == null) {
            throw new BusinessException("时段不存在");
        }

        timeSlotDao.updateStatus(timeSlotId.trim(), "DISABLED");
    }

    /**
     * 停用时段（带活跃预约检查）。
     *
     * @param timeSlotId 时段编号
     * @param checkActiveBookings 是否检查活跃预约
     * @return 如果存在活跃预约返回数量，否则返回0
     */
    public int disableTimeSlotWithCheck(String timeSlotId, boolean checkActiveBookings) {
        if (timeSlotId == null || timeSlotId.trim().isEmpty()) {
            throw new BusinessException("时段编号不能为空");
        }

        TimeSlot timeSlot = timeSlotDao.findById(timeSlotId.trim());
        if (timeSlot == null) {
            throw new BusinessException("时段不存在");
        }

        if (checkActiveBookings) {
            BookingService bookingService = new BookingService();
            int activeCount = bookingService.countActiveBookingsByTimeSlot(timeSlotId);
            if (activeCount > 0) {
                return activeCount;
            }
        }

        timeSlotDao.updateStatus(timeSlotId.trim(), "DISABLED");
        return 0;
    }

    /**
     * 校验时段是否存在且启用。
     *
     * @param timeSlotId 时段编号
     */
    public void validateTimeSlot(String timeSlotId) {
        if (timeSlotId == null || timeSlotId.trim().isEmpty()) {
            throw new BusinessException("时段编号不能为空");
        }

        TimeSlot timeSlot = timeSlotDao.findById(timeSlotId.trim());
        if (timeSlot == null) {
            throw new BusinessException("时段不存在");
        }

        if (!"ACTIVE".equals(timeSlot.getStatus())) {
            throw new BusinessException("时段未启用");
        }
    }

    /**
     * 验证日期格式是否为 YYYY-MM-DD
     *
     * @param date 日期字符串
     */
    private void validateDate(String date) {
        if (date == null || date.trim().isEmpty()) {
            throw new BusinessException("日期不能为空");
        }
        try {
            LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new BusinessException("日期格式不正确，请使用 YYYY-MM-DD 格式");
        }
    }

    /**
     * 根据日期计算星期
     *
     * @param date 日期字符串（YYYY-MM-DD）
     * @return 星期（周一到周日）
     */
    private String calculateWeekday(String date) {
        LocalDate localDate = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE);
        DayOfWeek dayOfWeek = localDate.getDayOfWeek();
        
        switch (dayOfWeek) {
            case MONDAY:
                return "周一";
            case TUESDAY:
                return "周二";
            case WEDNESDAY:
                return "周三";
            case THURSDAY:
                return "周四";
            case FRIDAY:
                return "周五";
            case SATURDAY:
                return "周六";
            case SUNDAY:
                return "周日";
            default:
                return "";
        }
    }

    /**
     * 删除时段。
     *
     * @param timeSlotId 时段编号
     */
    public void deleteTimeSlot(String timeSlotId) {
        if (timeSlotId == null || timeSlotId.trim().isEmpty()) {
            throw new BusinessException("时段编号不能为空");
        }
        
        TimeSlot existing = timeSlotDao.findById(timeSlotId.trim());
        if (existing == null) {
            throw new BusinessException("时段不存在");
        }
        
        timeSlotDao.deleteById(timeSlotId.trim());
    }
}