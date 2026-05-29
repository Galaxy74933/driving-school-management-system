package driving.strategy;

/**
 * 节假日练车策略
 * 原始学时按 1.1 倍计入（福利加成）
 */
public class HolidayPracticeStrategy implements HourCalculateStrategy {

    @Override
    public double calculate(double originalHours) {
        return originalHours * 1.1;
    }
}