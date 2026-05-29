package driving.strategy;

import driving.enums.PracticeType;
import java.util.HashMap;
import java.util.Map;

/**
 * 学时策略工厂类
 * 根据练车类型获取对应的学时计算策略
 */
public class HourStrategyFactory {

    private static final Map<PracticeType, HourCalculateStrategy> STRATEGY_MAP = new HashMap<>();

    static {
        STRATEGY_MAP.put(PracticeType.NORMAL, new NormalPracticeStrategy());
        STRATEGY_MAP.put(PracticeType.NIGHT, new NightPracticeStrategy());
        STRATEGY_MAP.put(PracticeType.HOLIDAY, new HolidayPracticeStrategy());
        STRATEGY_MAP.put(PracticeType.SIMULATION, new SimulationPracticeStrategy());
    }

    private HourStrategyFactory() {
    }

    /**
     * 根据练车类型获取策略对象
     * @param practiceType 练车类型
     * @return 对应的学时计算策略
     */
    public static HourCalculateStrategy getStrategy(PracticeType practiceType) {
        HourCalculateStrategy strategy = STRATEGY_MAP.get(practiceType);
        if (strategy == null) {
            return new NormalPracticeStrategy();
        }
        return strategy;
    }
}