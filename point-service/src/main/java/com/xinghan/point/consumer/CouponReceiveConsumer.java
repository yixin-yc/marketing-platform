package com.xinghan.point.consumer;

import com.rabbitmq.client.Channel;
import com.xinghan.common.message.CouponReceiveMessage;
import com.xinghan.point.service.PointService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Slf4j
@Component
public class CouponReceiveConsumer {

    @Autowired
    private PointService pointService;

    @RabbitListener(queues = "coupon.receive.queue")
    public void handleCouponReceive(CouponReceiveMessage message, Channel channel, Message msg) throws IOException {
        try {
            log.info("接收到领券消息: {}", message);
            pointService.handleCouponReceive(message);
            channel.basicAck(msg.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception e) {
            log.error("处理领券消息失败: {}", e.getMessage(), e);
            channel.basicNack(msg.getMessageProperties().getDeliveryTag(), false, true);
        }
    }
}