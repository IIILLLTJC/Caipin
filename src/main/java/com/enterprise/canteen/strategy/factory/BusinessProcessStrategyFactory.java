package com.enterprise.canteen.strategy.factory;

import com.enterprise.canteen.common.exception.BusinessException;
import com.enterprise.canteen.common.result.ResultCode;
import com.enterprise.canteen.strategy.BusinessProcessStrategy;
import com.enterprise.canteen.strategy.BusinessProcessType;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class BusinessProcessStrategyFactory {

    private final Map<BusinessProcessType, BusinessProcessStrategy<?, ?>> strategyMap = new EnumMap<>(BusinessProcessType.class);

    public BusinessProcessStrategyFactory(List<BusinessProcessStrategy<?, ?>> strategies) {
        for (BusinessProcessStrategy<?, ?> strategy : strategies) {
            strategyMap.put(strategy.getType(), strategy);
        }
    }

    @SuppressWarnings("unchecked")
    public <C, R> BusinessProcessStrategy<C, R> getStrategy(BusinessProcessType type) {
        BusinessProcessStrategy<?, ?> strategy = strategyMap.get(type);
        if (strategy == null) {
            throw new BusinessException(ResultCode.INTERNAL_ERROR.getCode(), "no strategy found for type: " + type);
        }
        return (BusinessProcessStrategy<C, R>) strategy;
    }

    public <C, R> R execute(BusinessProcessType type, C context) {
        BusinessProcessStrategy<C, R> strategy = getStrategy(type);
        return strategy.process(context);
    }
}