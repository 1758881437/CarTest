package com.example.cartest.mapper;

import com.example.cartest.entity.ParkingSpace;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ParkingSpaceMapper {

    // ===================== 基本CRUD操作 =====================

    /**
     * 新增车位
     * @param parkingSpace 车位信息
     * @return 受影响行数
     */
    @Insert("INSERT INTO parking_space (space_number, zone, status) VALUES (#{spaceNumber}, #{zone}, 'FREE')")
    int insert(ParkingSpace parkingSpace);

    /**
     * 查询所有车位
     * @return 车位列表
     */
    @Select("SELECT id, space_number AS spaceNumber, zone, status, " +
            "car_number AS carNumber, car_type AS carType, entry_time AS entryTime, " +
            "create_time AS createTime FROM parking_space ORDER BY zone, space_number")
    List<ParkingSpace> selectAll();

    /**
     * 根据ID查询车位
     * @param id 车位ID
     * @return 车位信息
     */
    @Select("SELECT id, space_number AS spaceNumber, zone, status, " +
            "car_number AS carNumber, car_type AS carType, entry_time AS entryTime " +
            "FROM parking_space WHERE id = #{id}")
    ParkingSpace selectById(@Param("id") Integer id);

    /**
     * 根据车位编号查询车位
     * @param spaceNumber 车位编号
     * @return 车位信息
     */
    @Select("SELECT id, space_number AS spaceNumber, zone, status, " +
            "car_number AS carNumber, car_type AS carType, entry_time AS entryTime " +
            "FROM parking_space WHERE space_number = #{spaceNumber}")
    ParkingSpace selectByNumber(@Param("spaceNumber") String spaceNumber);

    /**
     * 根据条件筛选车位
     * @param zone 区域
     * @param status 状态
     * @return 符合条件的车位列表
     */
    @Select("<script>" +
            "SELECT id, space_number AS spaceNumber, zone, status, " +
            "car_number AS carNumber, car_type AS carType, entry_time AS entryTime " +
            "FROM parking_space WHERE 1=1 " +
            "<if test='zone != null'> AND zone = #{zone} </if>" +
            "<if test='status != null'> AND status = #{status} </if>" +
            "ORDER BY zone, space_number" +
            "</script>")
    List<ParkingSpace> selectByCondition(@Param("zone") String zone,
                                         @Param("status") String status);

    // ===================== 统计查询 =====================

    /**
     * 查询空闲车位数量
     * @return 空闲车位数量
     */
    @Select("SELECT COUNT(*) FROM parking_space WHERE status = 'FREE'")
    int countFreeSpaces();

    /**
     * 查询占用车位数量
     * @return 占用车位数量
     */
    @Select("SELECT COUNT(*) FROM parking_space WHERE status = 'OCCUPIED'")
    int countOccupiedSpaces();

    /**
     * 查找一个空闲车位
     * @return 空闲车位信息
     */
    @Select("SELECT id, space_number AS spaceNumber, zone, status " +
            "FROM parking_space WHERE status = 'FREE' LIMIT 1")
    ParkingSpace findFreeSpace();

    // ===================== 更新操作 =====================

    /**
     * 更新车位状态
     * @param parkingSpace 车位信息
     * @return 受影响行数
     */
    @Update("UPDATE parking_space SET status = #{status}, " +
            "car_number = #{carNumber}, car_type = #{carType}, " +
            "entry_time = #{entryTime} WHERE id = #{id}")
    int updateStatus(ParkingSpace parkingSpace);

    /**
     * 释放车位（将状态设为FREE，清空车辆信息）
     * @param spaceNumber 车位编号
     * @return 受影响行数
     */
    @Update("UPDATE parking_space SET status = 'FREE', " +
            "car_number = NULL, car_type = NULL, entry_time = NULL " +
            "WHERE space_number = #{spaceNumber}")
    int freeSpace(@Param("spaceNumber") String spaceNumber);

    /**
     * 删除车位
     * @param id 车位ID
     * @return 受影响行数
     */
    @Delete("DELETE FROM parking_space WHERE id = #{id}")
    int deleteById(@Param("id") Integer id);
}