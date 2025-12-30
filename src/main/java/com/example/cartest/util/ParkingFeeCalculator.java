package com.example.cartest.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Component
public class ParkingFeeCalculator {

    /**
     * 计算停车费用（商场停车场规则）
     * @param carNumber 车牌号
     * @param carType 车辆类型
     * @param entryTime 入场时间
     * @param exitTime 出场时间
     * @return 停车费用
     */
    public BigDecimal calculateFee(String carNumber, String carType,
                                   LocalDateTime entryTime, LocalDateTime exitTime) {

        // 1. 参数检查
        if (entryTime == null || exitTime == null || exitTime.isBefore(entryTime)) {
            return BigDecimal.ZERO;
        }

        // 2. 计算停车总分钟数
        long totalMinutes = Duration.between(entryTime, exitTime).toMinutes();

        // 3. 30分钟内免费
        if (totalMinutes <= 30) {
            return BigDecimal.ZERO;
        }

        // 4. 新能源汽车优惠（首2小时免费）
        long chargeableMinutes = totalMinutes - 30; // 减去30分钟免费
        if (isNewEnergyCar(carNumber)) {
            long newEnergyFreeMinutes = 2 * 60; // 2小时免费
            if (chargeableMinutes <= newEnergyFreeMinutes) {
                return BigDecimal.ZERO;
            }
            chargeableMinutes -= newEnergyFreeMinutes;
        }

        // 5. 计算费用
        BigDecimal totalFee = BigDecimal.ZERO;

        // 从免费时段后开始计算
        LocalDateTime chargeStartTime = entryTime.plusMinutes(30);
        if (isNewEnergyCar(carNumber)) {
            chargeStartTime = chargeStartTime.plusHours(2);
        }

        LocalDateTime current = chargeStartTime;

        while (current.isBefore(exitTime)) {
            LocalTime currentTime = current.toLocalTime();

            // 判断当前时段
            if (isDayTime(currentTime)) {
                // 日间时段计费
                totalFee = totalFee.add(calculateDayTimeFee(current, exitTime));
                // 跳到日间结束或出场时间
                current = getNextTimePoint(current, exitTime, true);
            } else {
                // 夜间按次收费
                totalFee = totalFee.add(new BigDecimal("10"));
                // 跳到第二天日间开始或出场时间
                current = getNextTimePoint(current, exitTime, false);
            }
        }

        // 6. 24小时封顶36元
        if (totalFee.compareTo(new BigDecimal("36")) > 0) {
            totalFee = new BigDecimal("36");
        }

        return totalFee.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 判断是否为新能源汽车
     */
    private boolean isNewEnergyCar(String carNumber) {
        if (carNumber == null || carNumber.isEmpty()) {
            return false;
        }
        String upperCarNumber = carNumber.toUpperCase();
        // 判断规则：车牌以D或F结尾（新能源车牌标识）
        return upperCarNumber.endsWith("D") ||
                upperCarNumber.endsWith("F") ||
                upperCarNumber.contains("新能源");
    }

    /**
     * 判断是否在日间时段（7:00-22:00）
     */
    private boolean isDayTime(LocalTime time) {
        LocalTime dayStart = LocalTime.of(7, 0);
        LocalTime dayEnd = LocalTime.of(22, 0);
        return !time.isBefore(dayStart) && time.isBefore(dayEnd);
    }

    /**
     * 获取下一个时间点
     * @param isDayTime true: 日间结束时间(22:00)，false: 第二天日间开始时间(7:00)
     */
    private LocalDateTime getNextTimePoint(LocalDateTime current,
                                           LocalDateTime exitTime,
                                           boolean isDayTime) {
        if (isDayTime) {
            // 日间结束时间：当天22:00
            LocalDateTime dayEnd = current.toLocalDate().atTime(22, 0);
            return dayEnd.isBefore(exitTime) ? dayEnd : exitTime;
        } else {
            // 第二天日间开始时间：第二天7:00
            LocalDateTime nextDayStart = current.toLocalDate()
                    .plusDays(1)
                    .atTime(7, 0);
            return nextDayStart.isBefore(exitTime) ? nextDayStart : exitTime;
        }
    }

    /**
     * 计算日间时段费用
     */
    private BigDecimal calculateDayTimeFee(LocalDateTime start, LocalDateTime end) {
        // 计算时间段内的分钟数
        long minutes = Duration.between(start, end).toMinutes();

        // 首小时费用：5元
        BigDecimal fee = new BigDecimal("5");

        if (minutes <= 60) {
            return fee; // 不超过1小时，只收首小时费用
        }

        // 超过1小时的部分
        long extraMinutes = minutes - 60;
        // 每15分钟1.5元，不足15分钟按15分钟计
        long quarterHours = (extraMinutes + 14) / 15; // 向上取整

        fee = fee.add(new BigDecimal("1.5").multiply(BigDecimal.valueOf(quarterHours)));

        return fee;
    }

    /**
     * 测试方法（可选）
     */
    public static void main(String[] args) {
        ParkingFeeCalculator calculator = new ParkingFeeCalculator();

        // 测试用例
        LocalDateTime entry = LocalDateTime.now();

        // 测试1：停车40分钟
        LocalDateTime exit1 = entry.plusMinutes(40);
        BigDecimal fee1 = calculator.calculateFee("京A12345", "小型车", entry, exit1);
        System.out.println("普通车停车40分钟：" + fee1 + "元"); // 5元

        // 测试2：新能源汽车停车3小时
        LocalDateTime exit2 = entry.plusHours(3);
        BigDecimal fee2 = calculator.calculateFee("京AD12345", "小型车", entry, exit2);
        System.out.println("新能源车停车3小时：" + fee2 + "元"); // 优惠2小时+30分钟免费，实际计费30分钟

        // 测试3：停车5小时（日间）
        LocalDateTime exit3 = entry.plusHours(5);
        BigDecimal fee3 = calculator.calculateFee("京A12345", "小型车", entry, exit3);
        System.out.println("普通车停车5小时：" + fee3 + "元"); // 5元 + (4小时*4*1.5=24元) = 29元
    }
}
