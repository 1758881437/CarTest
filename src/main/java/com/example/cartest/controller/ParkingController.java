package com.example.cartest.controller;

import com.example.cartest.entity.ParkingRecord;
import com.example.cartest.entity.ParkingSpace;
import com.example.cartest.mapper.ParkingRecordMapper;
import com.example.cartest.mapper.ParkingSpaceMapper;
import com.example.cartest.util.ParkingFeeCalculator;
import com.example.cartest.vo.ResultVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 停车记录控制器（提供入场/出场/查询接口）
 * 扩展：增加车位管理、车辆进出完整功能
 */
@CrossOrigin
@RestController
@RequestMapping("/api/parking")
public class ParkingController {

    @Resource
    private ParkingRecordMapper parkingRecordMapper;

    @Resource
    private ParkingSpaceMapper parkingSpaceMapper;

    @Resource
    private ParkingFeeCalculator parkingFeeCalculator;

    // ===================== 原有停车记录功能 =====================

    /**
     * 车辆入场接口
     */
    @GetMapping("/entry")
    public String carEntry(
            @RequestParam String carNumber,
            @RequestParam String carType) {
        try {
            String cleanCarNumber = carNumber.trim().toUpperCase().replace(" ", "");
            System.out.println("【入场】原始车牌号：" + carNumber + " → 处理后：" + cleanCarNumber);

            ParkingRecord activeRecord = parkingRecordMapper.getUnpaidRecord(cleanCarNumber);
            if (activeRecord != null) {
                return "车辆" + cleanCarNumber + "已在场内！";
            }

            ParkingSpace freeSpace = parkingSpaceMapper.findFreeSpace();
            if (freeSpace == null) {
                return "抱歉，车位已满！";
            }

            freeSpace.setStatus("OCCUPIED");
            freeSpace.setCarNumber(cleanCarNumber);
            freeSpace.setCarType(carType);
            freeSpace.setEntryTime(LocalDateTime.now());
            parkingSpaceMapper.updateStatus(freeSpace);

            ParkingRecord record = new ParkingRecord();
            record.setCarNumber(cleanCarNumber);
            record.setCarType(carType);
            record.setEntryTime(LocalDateTime.now());
            record.setSpaceNumber(freeSpace.getSpaceNumber());

            int result = parkingRecordMapper.addParkingRecord(record);

            return result > 0 ?
                    "车辆" + cleanCarNumber + "入场成功！车位：" + freeSpace.getSpaceNumber() +
                            "（" + freeSpace.getZone() + "）" :
                    "车辆" + cleanCarNumber + "入场失败！";
        } catch (Exception e) {
            e.printStackTrace();
            return "入场异常：" + e.getMessage();
        }
    }

    /**
     * 车辆出场接口
     */
    @GetMapping("/exit")
    public String carExit(@RequestParam String carNumber) {
        try {
            String cleanCarNumber = carNumber.trim().toUpperCase().replace(" ", "");
            System.out.println("【出场】原始车牌号：" + carNumber + " → 处理后：" + cleanCarNumber);

            ParkingRecord unpaidRecord = parkingRecordMapper.getUnpaidRecord(cleanCarNumber);
            if (unpaidRecord == null) {
                return "未找到车牌号【" + carNumber + "】的未出场记录！（处理后：" + cleanCarNumber + "）";
            }

            LocalDateTime exitTime = LocalDateTime.now();
            BigDecimal parkingFee = parkingFeeCalculator.calculateFee(
                    cleanCarNumber,
                    unpaidRecord.getCarType(),
                    unpaidRecord.getEntryTime(),
                    exitTime
            );

            unpaidRecord.setExitTime(exitTime);
            unpaidRecord.setParkingFee(parkingFee);
            int updateResult = parkingRecordMapper.updateExitInfo(unpaidRecord);

            if (updateResult == 0) {
                return "车辆【" + cleanCarNumber + "】已出场，无需重复结算！";
            }

            if (unpaidRecord.getSpaceNumber() != null && !unpaidRecord.getSpaceNumber().isEmpty()) {
                parkingSpaceMapper.freeSpace(unpaidRecord.getSpaceNumber());
            }

            return String.format("车辆%s出场成功！停车时长：%s，停车费用：%.2f元",
                    cleanCarNumber,
                    formatDuration(unpaidRecord.getEntryTime(), exitTime),
                    parkingFee);
        } catch (Exception e) {
            e.printStackTrace();
            return "出场异常：" + e.getMessage();
        }
    }

    /**
     * 格式化停车时长
     */
    private String formatDuration(LocalDateTime start, LocalDateTime end) {
        Duration duration = Duration.between(start, end);
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();

        if (hours > 0) {
            return String.format("%d小时%d分钟", hours, minutes);
        } else {
            return String.format("%d分钟", minutes);
        }
    }

    /**
     * 查询所有停车记录
     */
    @GetMapping("/list")
    public List<ParkingRecord> listAllRecords() {
        try {
            System.out.println("【查询】获取所有停车记录");
            return parkingRecordMapper.listAllParkingRecords();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    // ===================== 车位管理功能 =====================

    /**
     * 获取所有车位信息
     */
    @GetMapping("/spaces")
    public List<ParkingSpace> getAllSpaces() {
        try {
            System.out.println("【查询】获取所有车位信息");
            return parkingSpaceMapper.selectAll();
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * 条件查询车位
     */
    @GetMapping("/spaces/search")
    public List<ParkingSpace> searchSpaces(
            @RequestParam(required = false) String zone,
            @RequestParam(required = false) String status) {
        try {
            System.out.println("【查询】条件查询车位，区域：" + zone + "，状态：" + status);
            return parkingSpaceMapper.selectByCondition(zone, status);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * 新增车位 - POST方式（使用ResultVO统一返回格式）
     */
    @PostMapping("/spaces")
    public ResultVO<String> addSpace(@RequestBody ParkingSpace parkingSpace) {
        try {
            String cleanSpaceNumber = parkingSpace.getSpaceNumber().trim().toUpperCase();
            System.out.println("【添加】新增车位：" + cleanSpaceNumber + "，区域：" + parkingSpace.getZone());

            ParkingSpace existing = parkingSpaceMapper.selectByNumber(cleanSpaceNumber);
            if (existing != null) {
                return ResultVO.fail("车位编号 " + cleanSpaceNumber + " 已存在！");
            }

            parkingSpace.setSpaceNumber(cleanSpaceNumber);
            if (parkingSpace.getStatus() == null) {
                parkingSpace.setStatus("FREE");
            }

            int result = parkingSpaceMapper.insert(parkingSpace);
            return result > 0 ?
                    ResultVO.success("车位 " + cleanSpaceNumber + " 添加成功！", null) :
                    ResultVO.fail("车位添加失败！");
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.fail("添加车位异常：" + e.getMessage());
        }
    }

    /**
     * 删除车位
     */
    @DeleteMapping("/spaces/{id}")
    public ResultVO<String> deleteSpace(@PathVariable Integer id) {
        try {
            System.out.println("【删除】删除车位，ID：" + id);

            ParkingSpace space = parkingSpaceMapper.selectById(id);
            if (space == null) {
                return ResultVO.fail("车位不存在！");
            }

            if ("OCCUPIED".equals(space.getStatus())) {
                return ResultVO.fail("车位 " + space.getSpaceNumber() + " 被占用，无法删除！");
            }

            int result = parkingSpaceMapper.deleteById(id);
            return result > 0 ?
                    ResultVO.success("车位 " + space.getSpaceNumber() + " 删除成功！", null) :
                    ResultVO.fail("删除失败！");
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.fail("删除车位异常：" + e.getMessage());
        }
    }

    /**
     * 更新车位信息
     */
    @PutMapping("/spaces")
    public ResultVO<String> updateSpace(@RequestBody ParkingSpace parkingSpace) {
        try {
            System.out.println("【更新】修改车位信息，ID：" + parkingSpace.getId());

            ParkingSpace existing = parkingSpaceMapper.selectById(parkingSpace.getId());
            if (existing == null) {
                return ResultVO.fail("车位不存在！");
            }

            if ("FREE".equals(parkingSpace.getStatus()) && "OCCUPIED".equals(existing.getStatus())) {
                parkingSpace.setCarNumber(null);
                parkingSpace.setCarType(null);
                parkingSpace.setEntryTime(null);
            } else if ("OCCUPIED".equals(parkingSpace.getStatus()) && "FREE".equals(existing.getStatus())) {
                if (parkingSpace.getCarNumber() == null || parkingSpace.getCarNumber().trim().isEmpty()) {
                    return ResultVO.fail("占用状态需要填写车牌号");
                }
                if (parkingSpace.getEntryTime() == null) {
                    parkingSpace.setEntryTime(LocalDateTime.now());
                }
            }

            int result = parkingSpaceMapper.updateStatus(parkingSpace);
            return result > 0 ? ResultVO.success("车位信息更新成功！", null) : ResultVO.fail("更新失败！");
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.fail("更新异常：" + e.getMessage());
        }
    }

    /**
     * 获取车位详情
     */
    @GetMapping("/spaces/{id}")
    public ResultVO<ParkingSpace> getSpaceDetail(@PathVariable Integer id) {
        try {
            ParkingSpace space = parkingSpaceMapper.selectById(id);
            if (space == null) {
                return ResultVO.fail("车位不存在");
            }
            return ResultVO.success("获取成功", space);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.fail("获取失败：" + e.getMessage());
        }
    }

    /**
     * 批量添加车位
     */
    @PostMapping("/spaces/batch-add")
    public ResultVO<String> batchAddSpaces(@RequestBody Map<String, Object> params) {
        try {
            String prefix = (String) params.get("prefix");
            int start = (int) params.get("start");
            int end = (int) params.get("end");
            String zone = (String) params.get("zone");

            System.out.println("【批量添加】前缀：" + prefix + "，起始：" + start + "，结束：" + end + "，区域：" + zone);

            int added = 0;
            for (int i = start; i <= end; i++) {
                String spaceNumber = prefix + String.format("%02d", i);

                ParkingSpace existing = parkingSpaceMapper.selectByNumber(spaceNumber);
                if (existing == null) {
                    ParkingSpace space = new ParkingSpace();
                    space.setSpaceNumber(spaceNumber);
                    space.setZone(zone);
                    space.setStatus("FREE");
                    parkingSpaceMapper.insert(space);
                    added++;
                }
            }
            return ResultVO.success("成功添加 " + added + " 个车位！", null);
        } catch (Exception e) {
            e.printStackTrace();
            return ResultVO.fail("批量添加失败：" + e.getMessage());
        }
    }

    /**
     * 修改车位状态（快速修改）
     */
    @PutMapping("/spaces/{id}/status")
    public String updateSpaceStatus(
            @PathVariable Integer id,
            @RequestParam String status) {
        try {
            System.out.println("【更新】修改车位状态，ID：" + id + "，新状态：" + status);

            if (!"FREE".equals(status) && !"OCCUPIED".equals(status)) {
                return "状态参数错误！只能为 FREE 或 OCCUPIED";
            }

            ParkingSpace space = parkingSpaceMapper.selectById(id);
            if (space == null) {
                return "车位不存在！";
            }

            space.setStatus(status);
            if ("FREE".equals(status)) {
                space.setCarNumber(null);
                space.setCarType(null);
                space.setEntryTime(null);
            }

            int result = parkingSpaceMapper.updateStatus(space);
            return result > 0 ? "车位状态更新成功！" : "状态更新失败！";
        } catch (Exception e) {
            e.printStackTrace();
            return "更新状态异常：" + e.getMessage();
        }
    }

    /**
     * 获取车位统计信息
     */
    @GetMapping("/spaces/stats")
    public Map<String, Object> getSpaceStats() {
        try {
            System.out.println("【统计】获取车位统计信息");

            int total = parkingSpaceMapper.selectAll().size();
            int free = parkingSpaceMapper.countFreeSpaces();
            int occupied = parkingSpaceMapper.countOccupiedSpaces();

            Map<String, Object> stats = new HashMap<>();
            stats.put("total", total);
            stats.put("free", free);
            stats.put("occupied", occupied);
            stats.put("occupancyRate", total > 0 ? (occupied * 100.0) / total : 0);

            return stats;
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", "获取统计失败: " + e.getMessage());
            return error;
        }
    }

    // ===================== 车辆进出扩展功能 =====================

    /**
     * 快速入场（带区域选择）
     */
    @GetMapping("/quick-entry")
    public String quickEntry(
            @RequestParam String carNumber,
            @RequestParam String carType,
            @RequestParam(required = false, defaultValue = "A区") String zone) {
        try {
            String cleanCarNumber = carNumber.trim().toUpperCase().replace(" ", "");
            System.out.println("【快速入场】车牌：" + cleanCarNumber + "，车型：" + carType + "，区域：" + zone);

            ParkingRecord activeRecord = parkingRecordMapper.getUnpaidRecord(cleanCarNumber);
            if (activeRecord != null) {
                String spaceNum = activeRecord.getSpaceNumber();
                return "车辆已在场内，车位：" + (spaceNum != null ? spaceNum : "未知");
            }

            List<ParkingSpace> allSpaces = parkingSpaceMapper.selectAll();
            ParkingSpace freeSpace = null;
            for (ParkingSpace space : allSpaces) {
                if ("FREE".equals(space.getStatus()) && zone.equals(space.getZone())) {
                    freeSpace = space;
                    break;
                }
            }

            if (freeSpace == null) {
                return zone + " 暂无空闲车位，请选择其他区域";
            }

            freeSpace.setStatus("OCCUPIED");
            freeSpace.setCarNumber(cleanCarNumber);
            freeSpace.setCarType(carType);
            freeSpace.setEntryTime(LocalDateTime.now());
            parkingSpaceMapper.updateStatus(freeSpace);

            ParkingRecord record = new ParkingRecord();
            record.setCarNumber(cleanCarNumber);
            record.setCarType(carType);
            record.setEntryTime(LocalDateTime.now());
            record.setSpaceNumber(freeSpace.getSpaceNumber());

            int result = parkingRecordMapper.addParkingRecord(record);
            return result > 0 ?
                    "车辆 " + cleanCarNumber + " 入场成功！车位：" + freeSpace.getSpaceNumber() + "（" + zone + "）" :
                    "入场失败！";
        } catch (Exception e) {
            e.printStackTrace();
            return "快速入场异常：" + e.getMessage();
        }
    }

    /**
     * 查看在场车辆
     */
    @GetMapping("/active-vehicles")
    public List<ParkingRecord> getActiveVehicles() {
        try {
            System.out.println("【查询】查看在场车辆");

            List<ParkingRecord> allRecords = parkingRecordMapper.listAllParkingRecords();
            List<ParkingRecord> activeRecords = new ArrayList<>();
            for (ParkingRecord record : allRecords) {
                if (record.getExitTime() == null) {
                    activeRecords.add(record);
                }
            }
            return activeRecords;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * 查看今日记录
     */
    @GetMapping("/today-records")
    public List<ParkingRecord> getTodayRecords() {
        try {
            System.out.println("【查询】查看今日记录");

            List<ParkingRecord> allRecords = parkingRecordMapper.listAllParkingRecords();
            LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);

            List<ParkingRecord> todayRecords = new ArrayList<>();
            for (ParkingRecord record : allRecords) {
                if (record.getEntryTime() != null && record.getEntryTime().isAfter(todayStart)) {
                    todayRecords.add(record);
                }
            }
            return todayRecords;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * 获取今日统计
     */
    @GetMapping("/today-stats")
    public Map<String, Object> getTodayStats() {
        try {
            System.out.println("【统计】获取今日统计");

            List<ParkingRecord> allRecords = parkingRecordMapper.listAllParkingRecords();
            LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);

            long todayEntries = 0;
            long todayExits = 0;
            BigDecimal todayIncome = BigDecimal.ZERO;

            for (ParkingRecord record : allRecords) {
                if (record.getEntryTime() != null && record.getEntryTime().isAfter(todayStart)) {
                    todayEntries++;
                }
                if (record.getExitTime() != null && record.getExitTime().isAfter(todayStart)) {
                    todayExits++;
                    if (record.getParkingFee() != null) {
                        todayIncome = todayIncome.add(record.getParkingFee());
                    }
                }
            }

            Map<String, Object> stats = new HashMap<>();
            stats.put("todayEntries", todayEntries);
            stats.put("todayExits", todayExits);
            stats.put("todayIncome", todayIncome);
            stats.put("activeVehicles", todayEntries - todayExits);

            return stats;
        } catch (Exception e) {
            e.printStackTrace();
            Map<String, Object> error = new HashMap<>();
            error.put("error", "获取今日统计失败: " + e.getMessage());
            return error;
        }
    }

    /**
     * 手动分配车位（管理员用）
     */
    @PostMapping("/assign-space")
    public String assignSpace(
            @RequestParam String carNumber,
            @RequestParam String spaceNumber) {
        try {
            String cleanCarNumber = carNumber.trim().toUpperCase().replace(" ", "");
            String cleanSpaceNumber = spaceNumber.trim().toUpperCase();

            System.out.println("【分配】手动分配车位，车牌：" + cleanCarNumber + "，车位：" + cleanSpaceNumber);

            ParkingSpace space = parkingSpaceMapper.selectByNumber(cleanSpaceNumber);
            if (space == null) {
                return "车位 " + cleanSpaceNumber + " 不存在！";
            }

            if ("OCCUPIED".equals(space.getStatus())) {
                return "车位 " + cleanSpaceNumber + " 已被占用！";
            }

            ParkingRecord activeRecord = parkingRecordMapper.getUnpaidRecord(cleanCarNumber);
            if (activeRecord != null) {
                return "车辆 " + cleanCarNumber + " 已在场内！";
            }

            space.setStatus("OCCUPIED");
            space.setCarNumber(cleanCarNumber);
            space.setEntryTime(LocalDateTime.now());
            parkingSpaceMapper.updateStatus(space);

            return "已为车辆 " + cleanCarNumber + " 分配车位：" + cleanSpaceNumber;
        } catch (Exception e) {
            e.printStackTrace();
            return "分配车位异常：" + e.getMessage();
        }
    }

    /**
     * 测试接口 - 检查服务是否正常
     */
    @GetMapping("/test")
    public Map<String, Object> test() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("message", "ParkingController is working");
        result.put("timestamp", LocalDateTime.now());
        return result;
    }

    /**
     * 获取收费规则说明
     */
    @GetMapping("/fee-rule")
    public Map<String, String> getFeeRule() {
        Map<String, String> rule = new HashMap<>();
        rule.put("freeMinutes", "30分钟内免费");
        rule.put("newEnergyCarDiscount", "新能源汽车首2小时免费");
        rule.put("dayTimeRule", "日间(7:00-22:00)：首小时5元，之后每15分钟1.5元");
        rule.put("nightTimeRule", "夜间(22:00-7:00)：按次收费10元");
        rule.put("dailyCap", "24小时封顶36元");
        rule.put("note", "跨时段分段累加计费");
        return rule;
    }
}