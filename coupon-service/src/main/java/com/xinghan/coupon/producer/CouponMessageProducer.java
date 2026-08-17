package com.xinghan.coupon.producer;

import com.xinghan.common.config.RabbitMQConfig;
import com.xinghan.common.message.CouponReceiveMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class CouponMessageProducer {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void sendCouponReceiveMessage(Long userId, Long couponId, Long userCouponId,
                                         Integer rewardPoints, Long tenantId) {
        try {
            CouponReceiveMessage message = new CouponReceiveMessage();
            message.setUserId(userId);
            message.setCouponId(couponId);
            message.setUserCouponId(userCouponId);
            message.setRewardPoints(rewardPoints);
            message.setTenantId(tenantId);
            message.setTimestamp(System.currentTimeMillis());

            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.COUPON_EXCHANGE,
                    RabbitMQConfig.COUPON_RECEIVE_ROUTING_KEY,
                    message
            );

            log.info("发送领券消息成功: userId={}, couponId={}", userId, couponId);
        } catch (Exception e) {
            log.error("发送领券消息失败: {}", e.getMessage(), e);
        }
    }
}