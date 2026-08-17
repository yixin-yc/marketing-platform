package com.xinghan.point;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication(scanBasePackages = {"com.xinghan.point", "com.xinghan.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = {"com.xinghan.point", "com.xinghan.common.feign"})
@EnableTransactionManagement
public class PointApplication {
    public static void main(String[] args) {
        SpringApplication.run(PointApplication.class, args);
    }
}