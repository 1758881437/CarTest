package com.example.cartest.mapper;

import com.example.cartest.entity.PaymentRecord;
import org.apache.ibatis.annotations.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface PaymentRecordMapper {
    
    // ===================== 基础CRUD操作 =====================
    
    /**
     * 插入收费记录
     */
    @Insert("INSERT INTO payment_record (" +
            "parking_record_id, car_number, car_type, entry_time, exit_time, " +
            "parking_minutes, total_fee, actual_fee, payment_method, payment_status, " +
            "payment_time, operator_id, operator_name, remark" +
            ") VALUES (" +
            "#{parkingRecordId}, #{carNumber}, #{carType}, #{entryTime}, #{exitTime}, " +
            "#{parkingMinutes}, #{totalFee}, #{actualFee}, #{paymentMethod}, #{paymentStatus}, " +
            "#{paymentTime}, #{operatorId}, #{operatorName}, #{remark}" +
            ")")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(PaymentRecord record);
    
    /**
     * 根据ID查询收费记录
     */
    @Select("SELECT id, parking_record_id AS parkingRecordId, car_number AS carNumber, " +
            "car_type AS carType, entry_time AS entryTime, exit_time AS exitTime, " +
            "parking_minutes AS parkingMinutes, total_fee AS totalFee, " +
            "actual_fee AS actualFee, payment_method AS paymentMethod, " +
            "payment_status AS paymentStatus, payment_time AS paymentTime, " +
            "operator_id AS operatorId, operator_name AS operatorName, remark, " +
            "created_time AS createdTime, updated_time AS updatedTime " +
            "FROM payment_record WHERE id = #{id}")
    PaymentRecord selectById(@Param("id") Long id);
    
    /**
     * 根据停车记录ID查询收费记录
     */
    @Select("SELECT id, parking_record_id AS parkingRecordId, car_number AS carNumber, " +
            "car_type AS carType, entry_time AS entryTime, exit_time AS exitTime, " +
            "parking_minutes AS parkingMinutes, total_fee AS totalFee, " +
            "actual_fee AS actualFee, payment_method AS paymentMethod, " +
            "payment_status AS paymentStatus, payment_time AS paymentTime, " +
            "operator_id AS operatorId, operator_name AS operatorName, remark " +
            "FROM payment_record WHERE parking_record_id = #{parkingRecordId}")
    PaymentRecord selectByParkingRecordId(@Param("parkingRecordId") Long parkingRecordId);
    
    /**
     * 查询所有收费记录
     */
    @Select("SELECT id, parking_record_id AS parkingRecordId, car_number AS carNumber, " +
            "car_type AS carType, entry_time AS entryTime, exit_time AS exitTime, " +
            "parking_minutes AS parkingMinutes, total_fee AS totalFee, " +
            "actual_fee AS actualFee, payment_method AS paymentMethod, " +
            "payment_status AS paymentStatus, payment_time AS paymentTime, " +
            "operator_id AS operatorId, operator_name AS operatorName, remark, " +
            "created_time AS createdTime " +
            "FROM payment_record ORDER BY created_time DESC")
    List<PaymentRecord> selectAll();
    
    /**
     * 根据车牌号查询收费记录
     */
    @Select("SELECT id, parking_record_id AS parkingRecordId, car_number AS carNumber, " +
            "car_type AS carType, entry_time AS entryTime, exit_time AS exitTime, " +
            "parking_minutes AS parkingMinutes, total_fee AS totalFee, " +
            "actual_fee AS actualFee, payment_method AS paymentMethod, " +
            "payment_status AS paymentStatus, payment_time AS paymentTime, " +
            "operator_id AS operatorId, operator_name AS operatorName, remark, " +
            "created_time AS createdTime " +
            "FROM payment_record WHERE car_number = #{carNumber} " +
            "ORDER BY created_time DESC")
    List<PaymentRecord> selectByCarNumber(@Param("carNumber") String carNumber);
    
    // ===================== 条件查询 =====================
    
    /**
     * 条件查询收费记录
     */
    @Select("<script>" +
            "SELECT id, parking_record_id AS parkingRecordId, car_number AS carNumber, " +
            "car_type AS carType, entry_time AS entryTime, exit_time AS exitTime, " +
            "parking_minutes AS parkingMinutes, total_fee AS totalFee, " +
            "actual_fee AS actualFee, payment_method AS paymentMethod, " +
            "payment_status AS paymentStatus, payment_time AS paymentTime, " +
            "operator_id AS operatorId, operator_name AS operatorName, remark, " +
            "created_time AS createdTime " +
            "FROM payment_record WHERE 1=1 " +
            "<if test='carNumber != null and carNumber != \"\"'> " +
            "   AND car_number LIKE CONCAT('%', #{carNumber}, '%') " +
            "</if>" +
            "<if test='paymentStatus != null and paymentStatus != \"\"'> " +
            "   AND payment_status = #{paymentStatus} " +
            "</if>" +
            "<if test='startTime != null'> " +
            "   AND created_time &gt;= #{startTime} " +
            "</if>" +
            "<if test='endTime != null'> " +
            "   AND created_time &lt;= #{endTime} " +
            "</if>" +
            "ORDER BY created_time DESC " +
            "</script>")
    List<PaymentRecord> selectByCondition(
            @Param("carNumber") String carNumber,
            @Param("paymentStatus") String paymentStatus,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);
    
    // ===================== 统计查询 =====================
    
    /**
     * 统计今日收入
     */
    @Select("SELECT COALESCE(SUM(actual_fee), 0) FROM payment_record " +
            "WHERE DATE(payment_time) = CURDATE() AND payment_status = 'PAID'")
    BigDecimal sumTodayIncome();
    
    /**
     * 统计本月收入
     */
    @Select("SELECT COALESCE(SUM(actual_fee), 0) FROM payment_record " +
            "WHERE YEAR(payment_time) = YEAR(CURDATE()) " +
            "AND MONTH(payment_time) = MONTH(CURDATE()) " +
            "AND payment_status = 'PAID'")
    BigDecimal sumMonthIncome();
    
    /**
     * 统计未支付金额
     */
    @Select("SELECT COALESCE(SUM(total_fee), 0) FROM payment_record " +
            "WHERE payment_status = 'UNPAID'")
    BigDecimal sumUnpaidAmount();
    
    /**
     * 统计已支付金额
     */
    @Select("SELECT COALESCE(SUM(actual_fee), 0) FROM payment_record " +
            "WHERE payment_status = 'PAID'")
    BigDecimal sumPaidAmount();
    
    /**
     * 统计各支付方式收入
     */
    @Select("SELECT payment_method AS paymentMethod, " +
            "COALESCE(SUM(actual_fee), 0) AS amount, COUNT(*) AS count " +
            "FROM payment_record " +
            "WHERE payment_status = 'PAID' " +
            "GROUP BY payment_method")
    List<PaymentStats> sumByPaymentMethod();
    
    // ===================== 更新操作 =====================
    
    /**
     * 更新支付状态
     */
    @Update("UPDATE payment_record SET " +
            "payment_status = #{paymentStatus}, " +
            "payment_time = #{paymentTime}, " +
            "payment_method = #{paymentMethod}, " +
            "operator_id = #{operatorId}, " +
            "operator_name = #{operatorName}, " +
            "remark = #{remark}, " +
            "actual_fee = #{actualFee} " +
            "WHERE id = #{id}")
    int updatePaymentStatus(PaymentRecord record);
    
    /**
     * 根据停车记录ID更新支付状态
     */
    @Update("UPDATE payment_record SET " +
            "payment_status = #{paymentStatus}, " +
            "payment_time = #{paymentTime}, " +
            "payment_method = #{paymentMethod} " +
            "WHERE parking_record_id = #{parkingRecordId}")
    int updateStatusByParkingRecordId(@Param("parkingRecordId") Long parkingRecordId,
                                      @Param("paymentStatus") String paymentStatus,
                                      @Param("paymentTime") LocalDateTime paymentTime,
                                      @Param("paymentMethod") String paymentMethod);
    
    // ===================== 统计结果类 =====================
    
    class PaymentStats {
        private String paymentMethod;
        private BigDecimal amount;
        private Integer count;
        
        // getter/setter...
        public String getPaymentMethod() { return paymentMethod; }
        public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
        public BigDecimal getAmount() { return amount; }
        public void setAmount(BigDecimal amount) { this.amount = amount; }
        public Integer getCount() { return count; }
        public void setCount(Integer count) { this.count = count; }
    }
}