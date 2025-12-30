package com.example.cartest.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 停车记录实体类（对应数据库parking_record表）
 */
@Data // Lombok注解，自动生成get/set/toString等方法
public class ParkingRecord {
    // 主键ID
    private Long id;
    // 车牌号
    private String carNumber;
    // 车辆类型（小型车/大型车）
    private String carType;
    // 入场时间
    private LocalDateTime entryTime;
    // 出场时间
    private LocalDateTime exitTime;
    // 停车费用
    private BigDecimal parkingFee;
    // 新增：车位编号
    private String spaceNumber;

    // 构造方法（可选）
    public ParkingRecord() {}

    public ParkingRecord(String carNumber, String carType) {
        this.carNumber = carNumber;
        this.carType = carType;
        this.entryTime = LocalDateTime.now();
    }
}