package driving.dao;

import driving.model.User;
import driving.model.Student;
import driving.model.Coach;
import driving.model.Booking;
import driving.model.HourRecord;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 内存数据库类
 * 使用 HashMap 模拟数据库存储，所有数据存储在内存中
 */
public class MemoryDatabase {

    /** 用户表 */
    public static final Map<String, User> users = new HashMap<>();

    /** 学员表 */
    public static final Map<String, Student> students = new LinkedHashMap<>();

    /** 教练表 */
    public static final Map<String, Coach> coaches = new LinkedHashMap<>();

    /** 预约表 */
    public static final Map<String, Booking> bookings = new HashMap<>();

    /** 学时记录表 */
    public static final Map<String, HourRecord> hourRecords = new HashMap<>();

    private MemoryDatabase() {
    }
}
