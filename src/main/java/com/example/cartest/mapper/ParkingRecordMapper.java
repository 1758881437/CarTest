package com.example.cartest.mapper;

// 修复：从entity包导入ParkingRecord实体类
import com.example.cartest.entity.ParkingRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

/**
 * 停车记录Mapper接口（合并后完整版本）
 */
@Mapper // 优先用MyBatis的@Mapper注解，避免和Spring注解冲突
public interface ParkingRecordMapper {

    // ===================== 基础功能（原有） =====================
    /**
     * 新增停车记录（简化版：仅车牌号）
     * @param carNumber 车牌号
     * @return 受影响行数
     */
    @Insert("INSERT INTO parking_record (car_number) VALUES (#{carNumber})")
    int addParkingRecordSimple(@Param("carNumber") String carNumber);

    /**
     * 根据车牌号查询单条停车记录
     * @param carNumber 车牌号
     * @return 停车记录（Optional包装）
     */
    @Select("SELECT id, car_number AS carNumber FROM parking_record WHERE car_number = #{carNumber} LIMIT 1")
    Optional<ParkingRecord> getParkingRecordByCarNumber(@Param("carNumber") String carNumber);

    // ===================== 费用计算相关功能（新增） =====================
    /**
     * 新增停车记录（入场登记：含车型、入场时间）
     * @param record 停车记录（含车牌号、车型、入场时间）
     * @return 受影响行数
     */
    @Insert("INSERT INTO parking_record (car_number, car_type, entry_time) " +
            "VALUES (#{carNumber}, #{carType}, #{entryTime})")
    int addParkingRecord(ParkingRecord record);

    /**
     * 出场结算（更新出场时间和费用）
     * @param record 停车记录（含车牌号、出场时间、停车费用）
     * @return 受影响行数
     */
    @Update("UPDATE parking_record " +
            "SET exit_time = #{exitTime}, parking_fee = #{parkingFee} " +
            "WHERE car_number = #{carNumber} AND exit_time IS NULL")
    int updateExitInfo(ParkingRecord record);

    /**
     * 查询所有停车记录（含费用相关字段）
     * @return 所有停车记录列表
     */
    @Select("SELECT id, car_number AS carNumber, car_type AS carType, " +
            "entry_time AS entryTime, exit_time AS exitTime, parking_fee AS parkingFee " +
            "FROM parking_record")
    List<ParkingRecord> listAllParkingRecords();

    /**
     * 根据车牌号查询未出场记录（用于费用结算）
     * @param carNumber 车牌号
     * @return 未出场的停车记录
     */
    @Select("SELECT id, car_number AS carNumber, car_type AS carType, " +
            "entry_time AS entryTime FROM parking_record " +
            "WHERE car_number = #{carNumber} AND exit_time IS NULL " +
            "ORDER BY entry_time DESC LIMIT 1") // 新增：按入场时间倒序，只取最新1条
    ParkingRecord getUnpaidRecord(@Param("carNumber") String carNumber);



    // 在现有 ParkingRecordMapper 中添加以下方法：

    /**
     * 根据车牌号查询在场记录（带车位信息）
     */
    @Select("SELECT pr.id, pr.car_number AS carNumber, pr.car_type AS carType, " +
            "pr.space_number AS spaceNumber, pr.entry_time AS entryTime, " +
            "pr.exit_time AS exitTime, pr.parking_fee AS parkingFee, " +
            "ps.zone AS zone " +
            "FROM parking_record pr " +
            "LEFT JOIN parking_space ps ON pr.space_number = ps.space_number " +
            "WHERE pr.car_number = #{carNumber} AND pr.status = 'IN' " +
            "ORDER BY pr.entry_time DESC LIMIT 1")
    ParkingRecord getActiveRecordWithSpace(@Param("carNumber") String carNumber);

    /**
     * 更新停车记录的车位信息
     */
    @Update("UPDATE parking_record " +
            "SET space_number = #{spaceNumber} " +
            "WHERE car_number = #{carNumber} AND exit_time IS NULL")
    int updateSpaceNumber(@Param("carNumber") String carNumber,
                          @Param("spaceNumber") String spaceNumber);

    /**
     * 查询今日入场车辆数
     */
    @Select("SELECT COUNT(*) FROM parking_record " +
            "WHERE DATE(entry_time) = CURDATE()")
    int countTodayEntries();

    /**
     * 查询今日出场车辆数
     */
    @Select("SELECT COUNT(*) FROM parking_record " +
            "WHERE DATE(exit_time) = CURDATE() AND exit_time IS NOT NULL")
    int countTodayExits();

    /**
     * 查询今日收入
     */
    @Select("SELECT COALESCE(SUM(parking_fee), 0) FROM parking_record " +
            "WHERE DATE(exit_time) = CURDATE() AND exit_time IS NOT NULL")
    Double sumTodayIncome();
}
