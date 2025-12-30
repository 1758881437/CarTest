package com.example.cartest.dto;

import java.time.LocalDateTime;
import lombok.Data; // 如果使用Lombok

@Data // 自动生成getter/setter等方法
public class ParkingSpaceDTO {
    private String spaceNumber;
    private String zone;
    private String status;
    private String carNumber;
    private String carType;
    private LocalDateTime entryTime;

    // 如果不使用Lombok，需要手动添加getter/setter
    // 省略构造器和其他方法...
}