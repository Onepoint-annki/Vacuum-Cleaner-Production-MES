package com.shiyou.mes.mapper;

import com.shiyou.mes.entity.Equipment;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface EquipmentMapper {
    @Select("""
            SELECT id, equipment_code, equipment_name, workstation, status, last_maintain_time, remark, create_time, update_time
            FROM mes_equipment
            WHERE (#{keyword} IS NULL OR #{keyword} = ''
                OR (#{queryField} = 'equipmentCode' AND equipment_code LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'equipmentName' AND equipment_name LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'workstation' AND workstation LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'remark' AND remark LIKE CONCAT('%', #{keyword}, '%'))
                OR ((#{queryField} IS NULL OR #{queryField} = '' OR #{queryField} = 'all') AND (equipment_code LIKE CONCAT('%', #{keyword}, '%') OR equipment_name LIKE CONCAT('%', #{keyword}, '%') OR workstation LIKE CONCAT('%', #{keyword}, '%') OR remark LIKE CONCAT('%', #{keyword}, '%'))))
            ORDER BY id DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<Equipment> list(@Param("keyword") String keyword, @Param("queryField") String queryField, @Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM mes_equipment WHERE status = 2") long countFault();
    @Select("SELECT id, equipment_code, equipment_name, workstation, status, last_maintain_time, remark, create_time, update_time FROM mes_equipment WHERE id = #{id}") Equipment getById(@Param("id") Long id);
    @Select("SELECT id, equipment_code, equipment_name, workstation, status, last_maintain_time, remark, create_time, update_time FROM mes_equipment WHERE equipment_code = #{code} LIMIT 1") Equipment getByCode(@Param("code") String code);

    @Insert("""
            INSERT INTO mes_equipment(equipment_code, equipment_name, workstation, status, last_maintain_time, remark, create_time, update_time)
            VALUES(#{equipmentCode}, #{equipmentName}, #{workstation}, #{status}, #{lastMaintainTime}, #{remark}, NOW(), NOW())
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id") int insert(Equipment equipment);

    @Update("""
            UPDATE mes_equipment
            SET equipment_code = #{equipmentCode}, equipment_name = #{equipmentName}, workstation = #{workstation}, status = #{status},
                last_maintain_time = #{lastMaintainTime}, remark = #{remark}, update_time = NOW()
            WHERE id = #{id}
            """)
    int update(Equipment equipment);
    @Update("UPDATE mes_equipment SET status = #{status}, update_time = NOW() WHERE id = #{id}") int updateStatus(@Param("id") Long id, @Param("status") Integer status);
    @Delete("DELETE FROM mes_equipment WHERE id = #{id}") int delete(@Param("id") Long id);
}
