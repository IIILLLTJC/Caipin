package com.enterprise.canteen.strategy;

public interface BusinessProcessStrategy<C, R> {

    BusinessProcessType getType();

    R process(C context);
}