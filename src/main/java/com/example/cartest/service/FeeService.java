package com.example.cartest.service;

import com.example.cartest.entity.ParkingRecord;
import com.example.cartest.entity.PaymentRecord;
import com.example.cartest.entity.User;
import com.example.cartest.mapper.ParkingRecordMapper;
import com.example.cartest.mapper.PaymentRecordMapper;
import com.example.cartest.util.ParkingFeeCalculator;
import com.example.cartest.util.SessionUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FeeService {
    
    @Resource
    private PaymentRecordMapper paymentRecordMapper;
    
    @Resource
    private ParkingRecordMapper parkingRecordMapper;
    
    @Resource
    private ParkingFeeCalculator parkingFeeCalculator;
    
    /**
     * 创建收费记录（车辆出场时调用）
     */
    @Transactional
    public PaymentRecord createPaymentRecord(Long parkingRecordId) {
        // 1. 获取停车记录
        List<ParkingRecord> allRecords = parkingRecordMapper.listAllParkingRecords();
        ParkingRecord parkingRecord = allRecords.stream()
                .filter(record -> record.getId().equals(parkingRecordId))
                .findFirst()
                .orElse(null);
        
        if (parkingRecord == null) {
            throw new RuntimeException("停车记录不存在");
        }
        
        // 2. 检查是否已存在收费记录
        PaymentRecord existing = paymentRecordMapper.selectByParkingRecordId(parkingRecordId);
        if (existing != null) {
            return existing;
        }
        
        // 3. 计算停车费用
        BigDecimal totalFee = parkingFeeCalculator.calculateFee(
                parkingRecord.getCarNumber(),
                parkingRecord.getCarType(),
                parkingRecord.getEntryTime(),
                parkingRecord.getExitTime()
        );
        
        // 4. 创建收费记录
        PaymentRecord paymentRecord = new PaymentRecord();
        paymentRecord.setParkingRecordId(parkingRecordId);
        paymentRecord.setCarNumber(parkingRecord.getCarNumber());
        paymentRecord.setCarType(parkingRecord.getCarType());
        paymentRecord.setEntryTime(parkingRecord.getEntryTime());
        paymentRecord.setExitTime(parkingRecord.getExitTime());
        
        // 计算停车时长（分钟）
        if (parkingRecord.getEntryTime() != null && parkingRecord.getExitTime() != null) {
            long minutes = java.time.Duration.between(
                parkingRecord.getEntryTime(), 
                parkingRecord.getExitTime()
            ).toMinutes();
            paymentRecord.setParkingMinutes((int) minutes);
        }
        
        paymentRecord.setTotalFee(totalFee);
        paymentRecord.setActualFee(totalFee); // 初始实收金额等于应收金额
        paymentRecord.setPaymentStatus(PaymentRecord.STATUS_UNPAID);
        paymentRecord.setPaymentMethod(PaymentRecord.METHOD_CASH);
        
        // 5. 保存到数据库
        paymentRecordMapper.insert(paymentRecord);
        
        return paymentRecord;
    }
    
    /**
     * 执行收费结算
     */
    @Transactional
    public PaymentRecord settleFee(Long paymentRecordId, String paymentMethod, String remark) {
        // 1. 获取收费记录
        PaymentRecord paymentRecord = paymentRecordMapper.selectById(paymentRecordId);
        if (paymentRecord == null) {
            throw new RuntimeException("收费记录不存在");
        }
        
        if (PaymentRecord.STATUS_PAID.equals(paymentRecord.getPaymentStatus())) {
            throw new RuntimeException("该记录已支付，无需重复结算");
        }
        
        // 2. 获取当前登录用户
        User currentUser = SessionUtil.getUser();
        
        // 3. 更新支付信息
        paymentRecord.setPaymentStatus(PaymentRecord.STATUS_PAID);
        paymentRecord.setPaymentMethod(paymentMethod);
        paymentRecord.setPaymentTime(LocalDateTime.now());
        paymentRecord.setActualFee(paymentRecord.getTotalFee()); // 实收金额等于应收金额
        paymentRecord.setRemark(remark);
        
        if (currentUser != null) {
            paymentRecord.setOperatorId(currentUser.getId());
            paymentRecord.setOperatorName(currentUser.getRealName() != null ? 
                    currentUser.getRealName() : currentUser.getUsername());
        }
        
        // 4. 更新数据库
        paymentRecordMapper.updatePaymentStatus(paymentRecord);
        
        return paymentRecord;
    }
    
    /**
     * 获取收费统计信息
     */
    public Map<String, Object> getFeeStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // 今日收入
        BigDecimal todayIncome = paymentRecordMapper.sumTodayIncome();
        stats.put("todayIncome", todayIncome != null ? todayIncome : BigDecimal.ZERO);
        
        // 本月收入
        BigDecimal monthIncome = paymentRecordMapper.sumMonthIncome();
        stats.put("monthIncome", monthIncome != null ? monthIncome : BigDecimal.ZERO);
        
        // 未支付金额
        BigDecimal unpaidAmount = paymentRecordMapper.sumUnpaidAmount();
        stats.put("unpaidAmount", unpaidAmount != null ? unpaidAmount : BigDecimal.ZERO);
        
        // 已支付金额
        BigDecimal paidAmount = paymentRecordMapper.sumPaidAmount();
        stats.put("paidAmount", paidAmount != null ? paidAmount : BigDecimal.ZERO);
        
        // 支付方式统计
        List<PaymentRecordMapper.PaymentStats> methodStats = paymentRecordMapper.sumByPaymentMethod();
        Map<String, Object> methodStatsMap = new HashMap<>();
        if (methodStats != null) {
            for (PaymentRecordMapper.PaymentStats stat : methodStats) {
                Map<String, Object> methodInfo = new HashMap<>();
                methodInfo.put("amount", stat.getAmount());
                methodInfo.put("count", stat.getCount());
                methodStatsMap.put(stat.getPaymentMethod(), methodInfo);
            }
        }
        stats.put("methodStats", methodStatsMap);
        
        return stats;
    }
    
    /**
     * 获取未支付记录
     */
    public List<PaymentRecord> getUnpaidRecords() {
        return paymentRecordMapper.selectByCondition(null, PaymentRecord.STATUS_UNPAID, null, null);
    }
    
    /**
     * 搜索收费记录
     */
    public List<PaymentRecord> searchRecords(String carNumber, String paymentStatus, 
                                           LocalDateTime startTime, LocalDateTime endTime) {
        return paymentRecordMapper.selectByCondition(carNumber, paymentStatus, startTime, endTime);
    }
    
    /**
     * 获取所有收费记录
     */
    public List<PaymentRecord> getAllRecords() {
        return paymentRecordMapper.selectAll();
    }
    
    /**
     * 根据车牌号查询记录
     */
    public List<PaymentRecord> getRecordsByCarNumber(String carNumber) {
        return paymentRecordMapper.selectByCarNumber(carNumber);
    }
}