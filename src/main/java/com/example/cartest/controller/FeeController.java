package com.example.cartest.controller;

import com.example.cartest.entity.PaymentRecord;
import com.example.cartest.service.FeeService;
import com.example.cartest.vo.ResultVO;
import jakarta.annotation.Resource;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fee")
@CrossOrigin
public class FeeController {
    
    @Resource
    private FeeService feeService;
    
    // ===================== 收费记录查询 =====================
    
    /**
     * 获取所有收费记录
     */
    @GetMapping("/records")
    public ResultVO<List<PaymentRecord>> getAllRecords() {
        try {
            List<PaymentRecord> records = feeService.getAllRecords();
            return ResultVO.success("获取成功", records);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.fail("获取失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取未支付记录
     */
    @GetMapping("/unpaid")
    public ResultVO<List<PaymentRecord>> getUnpaidRecords() {
        try {
            List<PaymentRecord> records = feeService.getUnpaidRecords();
            return ResultVO.success("获取成功", records);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.fail("获取失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据车牌号查询记录
     */
    @GetMapping("/search")
    public ResultVO<List<PaymentRecord>> searchByCarNumber(@RequestParam String carNumber) {
        try {
            List<PaymentRecord> records = feeService.getRecordsByCarNumber(carNumber);
            return ResultVO.success("获取成功", records);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.fail("查询失败: " + e.getMessage());
        }
    }
    
    /**
     * 条件查询收费记录
     */
    @GetMapping("/search/condition")
    public ResultVO<List<PaymentRecord>> searchByCondition(
            @RequestParam(required = false) String carNumber,
            @RequestParam(required = false) String paymentStatus,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) 
                LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) 
                LocalDateTime endTime) {
        try {
            List<PaymentRecord> records = feeService.searchRecords(
                    carNumber, paymentStatus, startTime, endTime);
            return ResultVO.success("查询成功", records);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.fail("查询失败: " + e.getMessage());
        }
    }
    
    // ===================== 收费结算 =====================
    
    /**
     * 手动创建收费记录（用于测试或手动补录）
     */
    @PostMapping("/create")
    public ResultVO<PaymentRecord> createPaymentRecord(@RequestParam Long parkingRecordId) {
        try {
            PaymentRecord record = feeService.createPaymentRecord(parkingRecordId);
            return ResultVO.success("创建成功", record);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.fail("创建失败: " + e.getMessage());
        }
    }
    
    /**
     * 执行收费结算
     */
    @PostMapping("/settle")
    public ResultVO<PaymentRecord> settleFee(
            @RequestParam Long paymentRecordId,
            @RequestParam(defaultValue = "CASH") String paymentMethod,
            @RequestParam(required = false) String remark) {
        try {
            PaymentRecord record = feeService.settleFee(paymentRecordId, paymentMethod, remark);
            return ResultVO.success("结算成功", record);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.fail("结算失败: " + e.getMessage());
        }
    }
    
    /**
     * 快速结算（通过车牌号）
     */
    @PostMapping("/settle/quick")
    public ResultVO<PaymentRecord> quickSettle(
            @RequestParam String carNumber,
            @RequestParam(defaultValue = "CASH") String paymentMethod) {
        try {
            // 1. 查找该车牌号的未支付停车记录
            List<PaymentRecord> unpaidRecords = feeService.getUnpaidRecords();
            PaymentRecord unpaidRecord = unpaidRecords.stream()
                    .filter(record -> carNumber.equalsIgnoreCase(record.getCarNumber().replace(" ", "")))
                    .findFirst()
                    .orElse(null);
            
            if (unpaidRecord == null) {
                return ResultVO.fail("未找到该车牌号的未支付记录");
            }
            
            // 2. 执行结算
            PaymentRecord record = feeService.settleFee(unpaidRecord.getId(), paymentMethod, "快速结算");
            return ResultVO.success("结算成功", record);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.fail("结算失败: " + e.getMessage());
        }
    }
    
    // ===================== 统计信息 =====================
    
    /**
     * 获取收费统计信息
     */
    @GetMapping("/stats")
    public ResultVO<Map<String, Object>> getStatistics() {
        try {
            Map<String, Object> stats = feeService.getFeeStatistics();
            return ResultVO.success("获取成功", stats);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.fail("获取统计失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取今日收入
     */
    @GetMapping("/stats/today")
    public ResultVO<Map<String, Object>> getTodayStats() {
        try {
            Map<String, Object> stats = feeService.getFeeStatistics();
            Map<String, Object> todayStats = new HashMap<>();
            todayStats.put("todayIncome", stats.get("todayIncome"));
            todayStats.put("todayCount", feeService.searchRecords(null, "PAID", 
                    LocalDateTime.now().withHour(0).withMinute(0).withSecond(0), 
                    LocalDateTime.now()).size());
            return ResultVO.success("获取成功", todayStats);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.fail("获取失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取收费记录详情
     */
    @GetMapping("/record/{id}")
    public ResultVO<PaymentRecord> getRecordDetail(@PathVariable Long id) {
        try {
            // 这里需要添加Mapper方法，暂时使用查询所有然后筛选
            List<PaymentRecord> allRecords = feeService.getAllRecords();
            PaymentRecord record = allRecords.stream()
                    .filter(r -> r.getId().equals(id))
                    .findFirst()
                    .orElse(null);
            
            if (record == null) {
                return ResultVO.fail("记录不存在");
            }
            
            return ResultVO.success("获取成功", record);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.fail("获取失败: " + e.getMessage());
        }
    }
    
    /**
     * 测试接口
     */
    @GetMapping("/test")
    public ResultVO<String> test() {
        return ResultVO.success("收费模块运行正常", null);
    }
}