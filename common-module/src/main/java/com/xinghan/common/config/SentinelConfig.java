package com.xinghan.common.config;

import com.alibaba.csp.sentinel.annotation.aspectj.SentinelResourceAspect;
import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRule;
import com.alibaba.csp.sentinel.slots.block.degrade.DegradeRuleManager;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.FlowRuleManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;

@Configuration
public class SentinelConfig {

    @Bean
    public SentinelResourceAspect sentinelResourceAspect() {
        return new SentinelResourceAspect();
    }

    @PostConstruct
    private void initFlowRules() {
        List<FlowRule> rules = new ArrayList<>();

        FlowRule couponReceiveRule = new FlowRule();
        couponReceiveRule.setResource("receiveCoupon");
        couponReceiveRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        couponReceiveRule.setCount(100);
        rules.add(couponReceiveRule);

        FlowRule activityCreateRule = new FlowRule();
        activityCreateRule.setResource("createActivity");
        activityCreateRule.setGrade(RuleConstant.FLOW_GRADE_QPS);
        activityCreateRule.setCount(50);
        rules.add(activityCreateRule);

        FlowRuleManager.loadRules(rules);
    }

    @PostConstruct
    private void initDegradeRules() {
        List<DegradeRule> rules = new ArrayList<>();

        DegradeRule couponDegradeRule = new DegradeRule();
        couponDegradeRule.setResource("receiveCoupon");
        couponDegradeRule.setGrade(RuleConstant.DEGRADE_GRADE_RT);
        couponDegradeRule.setCount(2000);
        couponDegradeRule.setTimeWindow(60);
        couponDegradeRule.setMinRequestAmount(20);
        couponDegradeRule.setStatIntervalMs(10000);
        rules.add(couponDegradeRule);

        DegradeRuleManager.loadRules(rules);
    }
}