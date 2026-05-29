package driving.strategy;

/**
 * 模拟考场策略
 * 原始学时按 1.2 倍计入
 */
public class SimulationPracticeStrategy implements HourCalculateStrategy {

    @Override
    public double calculate(double originalHours) {
        return originalHours * 1.2;
    }
}