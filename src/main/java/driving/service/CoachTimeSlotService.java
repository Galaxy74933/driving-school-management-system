package driving.service;

import driving.dao.CoachTimeSlotDao;
import driving.dao.TimeSlotDao;
import driving.exception.BusinessException;
import driving.model.CoachTimeSlot;
import driving.model.TimeSlot;

import java.util.List;

/**
 * 教练可选时段服务类
 */
public class CoachTimeSlotService {
    private final CoachTimeSlotDao coachTimeSlotDao = new CoachTimeSlotDao();
    private final TimeSlotDao timeSlotDao = new TimeSlotDao();

    /**
     * 查询平台已启用时段
     */
    public List<TimeSlot> listEnabledPlatformTimeSlots() {
        return timeSlotDao.findActive();
    }

    /**
     * 查询当前教练已设为可用的时段
     */
    public List<TimeSlot> listAvailableTimeSlotsByCoachId(String coachId) {
        if (coachId == null || coachId.trim().isEmpty()) {
            throw new BusinessException("教练编号不能为空");
        }
        return coachTimeSlotDao.findAvailableTimeSlotsByCoachId(coachId);
    }

    /**
     * 将某个时段设为该教练可用
     */
    public void enableTimeSlotForCoach(String coachId, String timeSlotId) {
        if (coachId == null || coachId.trim().isEmpty()) {
            throw new BusinessException("教练编号不能为空");
        }
        if (timeSlotId == null || timeSlotId.trim().isEmpty()) {
            throw new BusinessException("时段编号不能为空");
        }

        TimeSlot slot = timeSlotDao.findById(timeSlotId.trim());
        if (slot == null) {
            throw new BusinessException("时段不存在");
        }
        if (!"ACTIVE".equals(slot.getStatus())) {
            throw new BusinessException("该时段未启用，无法设置");
        }

        CoachTimeSlot existing = coachTimeSlotDao.findByCoachAndTimeSlot(coachId, timeSlotId);
        if (existing != null) {
            if ("AVAILABLE".equals(existing.getStatus())) {
                throw new BusinessException("该时段已设置为可用");
            } else {
                coachTimeSlotDao.updateStatus(coachId, timeSlotId, "AVAILABLE");
            }
        } else {
            CoachTimeSlot newCts = new CoachTimeSlot();
            newCts.setCoachId(coachId);
            newCts.setTimeSlotId(timeSlotId);
            newCts.setStatus("AVAILABLE");
            coachTimeSlotDao.add(newCts);
        }
    }

    /**
     * 将某个时段取消可用
     */
    public void disableTimeSlotForCoach(String coachId, String timeSlotId) {
        if (coachId == null || coachId.trim().isEmpty()) {
            throw new BusinessException("教练编号不能为空");
        }
        if (timeSlotId == null || timeSlotId.trim().isEmpty()) {
            throw new BusinessException("时段编号不能为空");
        }

        CoachTimeSlot existing = coachTimeSlotDao.findByCoachAndTimeSlot(coachId, timeSlotId);
        if (existing == null) {
            throw new BusinessException("该时段未设置，无需取消");
        }
        if ("UNAVAILABLE".equals(existing.getStatus())) {
            throw new BusinessException("该时段已经是不可用状态");
        }

        coachTimeSlotDao.updateStatus(coachId, timeSlotId, "UNAVAILABLE");
    }

    /**
     * 将某个时段取消可用（带活跃预约检查）
     *
     * @param coachId 教练编号
     * @param timeSlotId 时段编号
     * @param checkActiveBookings 是否检查活跃预约
     * @return 如果存在活跃预约返回数量，否则返回0
     */
    public int disableTimeSlotForCoachWithCheck(String coachId, String timeSlotId, boolean checkActiveBookings) {
        if (coachId == null || coachId.trim().isEmpty()) {
            throw new BusinessException("教练编号不能为空");
        }
        if (timeSlotId == null || timeSlotId.trim().isEmpty()) {
            throw new BusinessException("时段编号不能为空");
        }

        CoachTimeSlot existing = coachTimeSlotDao.findByCoachAndTimeSlot(coachId, timeSlotId);
        if (existing == null) {
            throw new BusinessException("该时段未设置，无需取消");
        }
        if ("UNAVAILABLE".equals(existing.getStatus())) {
            throw new BusinessException("该时段已经是不可用状态");
        }

        if (checkActiveBookings) {
            BookingService bookingService = new BookingService();
            int activeCount = bookingService.countActiveBookingsByCoachAndTimeSlot(coachId, timeSlotId);
            if (activeCount > 0) {
                return activeCount;
            }
        }

        coachTimeSlotDao.updateStatus(coachId, timeSlotId, "UNAVAILABLE");
        return 0;
    }

    /**
     * 校验教练时段是否可用（预约时使用）
     */
    public void validateCoachTimeSlot(String coachId, String timeSlotId) {
        if (coachId == null || coachId.trim().isEmpty()) {
            throw new BusinessException("教练编号不能为空");
        }
        if (timeSlotId == null || timeSlotId.trim().isEmpty()) {
            throw new BusinessException("时段编号不能为空");
        }

        TimeSlot slot = timeSlotDao.findById(timeSlotId.trim());
        if (slot == null) {
            throw new BusinessException("时段不存在");
        }
        if (!"ACTIVE".equals(slot.getStatus())) {
            throw new BusinessException("该时段未启用，无法预约");
        }

        CoachTimeSlot cts = coachTimeSlotDao.findByCoachAndTimeSlot(coachId, timeSlotId);
        if (cts == null) {
            throw new BusinessException("该教练当前时段不可预约");
        }
        if (!"AVAILABLE".equals(cts.getStatus())) {
            throw new BusinessException("该教练当前时段不可预约");
        }
    }

    /**
     * 根据时段编号统计教练可用时段关联数量
     *
     * @param timeSlotId 时段编号
     * @return 关联数量
     */
    public int countByTimeSlotId(String timeSlotId) {
        if (timeSlotId == null || timeSlotId.trim().isEmpty()) {
            throw new BusinessException("时段编号不能为空");
        }
        return coachTimeSlotDao.countByTimeSlotId(timeSlotId.trim());
    }

    /**
     * 根据时段编号删除所有教练可用时段关联
     *
     * @param timeSlotId 时段编号
     */
    public void deleteByTimeSlotId(String timeSlotId) {
        if (timeSlotId == null || timeSlotId.trim().isEmpty()) {
            throw new BusinessException("时段编号不能为空");
        }
        coachTimeSlotDao.deleteByTimeSlotId(timeSlotId.trim());
    }
}