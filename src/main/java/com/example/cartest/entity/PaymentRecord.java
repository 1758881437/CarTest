package com.example.cartest.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 收费记录实体类
 */
@Data
public class PaymentRecord {
    private Long id;
    private Long parkingRecordId;     // 停车记录ID
    private String carNumber;         // 车牌号
    private String carType;           // 车型
    private LocalDateTime entryTime;  // 入场时间
    private LocalDateTime exitTime;   // 出场时间
    private Integer parkingMinutes;   // 停车时长(分钟)
    
    // 费用信息
    private BigDecimal totalFee;      // 应收总费用
    private BigDecimal actualFee;     // 实收金额
    
    // 支付信息
    private String paymentMethod;     // 支付方式：CASH/WECHAT/ALIPAY
    private String paymentStatus;     // 支付状态：UNPAID/PAID/REFUNDED
    private LocalDateTime paymentTime; // 支付时间
    
    // 操作信息
    private Integer operatorId;       // 操作员ID
    private String operatorName;      // 操作员姓名
    private String remark;            // 备注
    
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    
    // 状态常量
    public static final String STATUS_UNPAID = "UNPAID";
    public static final String STATUS_PAID = "PAID";
    public static final String STATUS_REFUNDED = "REFUNDED";
    
    // 支付方式常量
    public static final String METHOD_CASH = "CASH";
    public static final String METHOD_WECHAT = "WECHAT";
    public static final String METHOD_ALIPAY = "ALIPAY";
}