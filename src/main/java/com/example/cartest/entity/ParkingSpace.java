package com.example.cartest.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ParkingSpace {
    private Integer id;
    private String spaceNumber;   // 车位编号
    private String zone;          // 区域
    private String status;        // 状态：FREE/OCCUPIED
    private String carNumber;     // 当前停放车牌号
    private String carType;       // 车辆类型
    private LocalDateTime entryTime; // 入场时间
    private LocalDateTime createTime;
    
    // 构造方法
    public ParkingSpace() {}
    
    public ParkingSpace(String spaceNumber, String zone) {
        this.spaceNumber = spaceNumber;
        this.zone = zone;
        this.status = "FREE";
    }
}