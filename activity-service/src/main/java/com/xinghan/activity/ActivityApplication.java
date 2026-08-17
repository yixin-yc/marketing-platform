package com.xinghan.activity;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication(scanBasePackages = {"com.xinghan.activity", "com.xinghan.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = {"com.xinghan.activity", "com.xinghan.common.feign"})
@EnableTransactionManagement
public class ActivityApplication {
    public static void main(String[] args) {
        SpringApplication.run(ActivityApplication.class, args);
    }
}