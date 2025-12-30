package com.example.cartest.config;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * 停车场收费规则配置
 */
@Data
@Component
@ConfigurationProperties(prefix = "parking.fee")
public class ParkingFeeRule {

    // 免费时段配置
    private int freeMinutes = 30; // 免费时长（分钟）

    // 新能源汽车优惠
    private int newEnergyCarFreeHours = 2; // 新能源汽车免费小时数

    // 日间时段配置
    private LocalTime dayStartTime = LocalTime.of(7, 0);   // 日间开始时间
    private LocalTime dayEndTime = LocalTime.of(22, 0);    // 日间结束时间
    private BigDecimal firstHourFee = new BigDecimal("5"); // 首小时费用
    private BigDecimal perQuarterHourFee = new BigDecimal("1.5"); // 每15分钟费用

    // 夜间时段配置
    private BigDecimal nightPerTimeFee = new BigDecimal("10"); // 夜间每次费用

    // 24小时封顶
    private BigDecimal dailyMaxFee = new BigDecimal("36"); // 单日最高费用

    // 计费规则
    private boolean dailyMaxEnabled = true; // 是否启用24小时封顶
    private boolean newEnergyCarDiscount = true; // 是否启用新能源汽车优惠
}
