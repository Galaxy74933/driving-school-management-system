package driving.strategy;

/**
 * 普通练车策略
 * 原始学时按 1.0 倍计入（即不变）
 */
public class NormalPracticeStrategy implements HourCalculateStrategy {

    @Override
    public double calculate(double originalHours) {
        return originalHours * 1.0;
    }
}