package driving.strategy;

/**
 * 学时计算策略接口
 * 定义不同练车类型的学时计算方法
 */
public interface HourCalculateStrategy {

    /**
     * 计算有效学时
     * @param originalHours 原始练车时长（小时）
     * @return 有效学时
     */
    double calculate(double originalHours);
}