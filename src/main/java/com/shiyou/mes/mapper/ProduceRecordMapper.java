package com.shiyou.mes.mapper;

import com.shiyou.mes.entity.ProduceRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProduceRecordMapper {
    @Select("""
            SELECT pr.id, pr.product_sn, pr.work_order_id, wo.order_no, pr.process_id, mp.process_name,
                   pr.employee_id, emp.emp_name AS employee_name, pr.equipment_id, eq.equipment_name,
                   pr.produce_qty, pr.status, pr.start_time, pr.end_time, pr.remark, pr.create_time, pr.update_time
            FROM mes_produce_record pr
            LEFT JOIN mes_work_order wo ON pr.work_order_id = wo.id
            LEFT JOIN mes_process mp ON pr.process_id = mp.id
            LEFT JOIN mes_employee emp ON pr.employee_id = emp.id
            LEFT JOIN mes_equipment eq ON pr.equipment_id = eq.id
            WHERE (#{keyword} IS NULL OR #{keyword} = ''
                OR (#{queryField} = 'all' AND (pr.product_sn LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(wo.order_no,'') LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(mp.process_name,'') LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(emp.emp_name,'') LIKE CONCAT('%', #{keyword}, '%')))
                OR (#{queryField} = 'productSn' AND pr.product_sn LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'orderNo' AND IFNULL(wo.order_no,'') LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'processName' AND IFNULL(mp.process_name,'') LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'employeeName' AND IFNULL(emp.emp_name,'') LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'status' AND CAST(pr.status AS CHAR) = #{keyword})
            )
              AND (#{workOrderId} IS NULL OR pr.work_order_id = #{workOrderId})
              AND (#{status} IS NULL OR pr.status = #{status})
            ORDER BY pr.id DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<ProduceRecord> list(@Param("keyword") String keyword, @Param("queryField") String queryField, @Param("workOrderId") Long workOrderId,
                             @Param("status") Integer status, @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            SELECT pr.id, pr.product_sn, pr.work_order_id, wo.order_no, pr.process_id, mp.process_name,
                   pr.employee_id, emp.emp_name AS employee_name, pr.equipment_id, eq.equipment_name,
                   pr.produce_qty, pr.status, pr.start_time, pr.end_time, pr.remark, pr.create_time, pr.update_time
            FROM mes_produce_record pr
            LEFT JOIN mes_work_order wo ON pr.work_order_id = wo.id
            LEFT JOIN mes_process mp ON pr.process_id = mp.id
            LEFT JOIN mes_employee emp ON pr.employee_id = emp.id
            LEFT JOIN mes_equipment eq ON pr.equipment_id = eq.id
            WHERE pr.id = #{id}
            """)
    ProduceRecord getById(@Param("id") Long id);

    @Select("""
            SELECT pr.id, pr.product_sn, pr.work_order_id, wo.order_no, pr.process_id, mp.process_name,
                   pr.employee_id, emp.emp_name AS employee_name, pr.equipment_id, eq.equipment_name,
                   pr.produce_qty, pr.status, pr.start_time, pr.end_time, pr.remark, pr.create_time, pr.update_time
            FROM mes_produce_record pr
            LEFT JOIN mes_work_order wo ON pr.work_order_id = wo.id
            LEFT JOIN mes_process mp ON pr.process_id = mp.id
            LEFT JOIN mes_employee emp ON pr.employee_id = emp.id
            LEFT JOIN mes_equipment eq ON pr.equipment_id = eq.id
            WHERE pr.product_sn = #{productSn} AND pr.status = 1
            ORDER BY pr.end_time DESC, pr.id DESC
            LIMIT 1
            """)
    ProduceRecord getFinishedByProductSn(@Param("productSn") String productSn);

    @Select("SELECT COUNT(*) FROM mes_produce_record WHERE DATE(end_time) = CURDATE() AND status = 1")
    long countTodayFinished();

    @Select("""
            SELECT COUNT(*)
            FROM mes_produce_record pr
            LEFT JOIN mes_quality_check qc ON pr.product_sn = qc.product_sn
            WHERE pr.status = 1 AND qc.id IS NULL
            """)
    long countPendingQuality();

    @Select("""
            SELECT pr.id, pr.product_sn, pr.work_order_id, wo.order_no, pr.process_id, mp.process_name,
                   pr.employee_id, emp.emp_name AS employee_name, pr.equipment_id, eq.equipment_name,
                   pr.produce_qty, pr.status, pr.start_time, pr.end_time, pr.remark, pr.create_time, pr.update_time
            FROM mes_produce_record pr
            LEFT JOIN mes_work_order wo ON pr.work_order_id = wo.id
            LEFT JOIN mes_process mp ON pr.process_id = mp.id
            LEFT JOIN mes_employee emp ON pr.employee_id = emp.id
            LEFT JOIN mes_equipment eq ON pr.equipment_id = eq.id
            LEFT JOIN mes_quality_check qc ON pr.product_sn = qc.product_sn
            WHERE pr.status = 1 AND qc.id IS NULL
              AND (#{workOrderId} IS NULL OR pr.work_order_id = #{workOrderId})
              AND (#{keyword} IS NULL OR #{keyword} = ''
                OR (#{queryField} = 'all' AND (pr.product_sn LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(wo.order_no,'') LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(mp.process_name,'') LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(emp.emp_name,'') LIKE CONCAT('%', #{keyword}, '%')))
                OR (#{queryField} = 'productSn' AND pr.product_sn LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'orderNo' AND IFNULL(wo.order_no,'') LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'processName' AND IFNULL(mp.process_name,'') LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'employeeName' AND IFNULL(emp.emp_name,'') LIKE CONCAT('%', #{keyword}, '%'))
              )
            ORDER BY pr.end_time DESC, pr.id DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<ProduceRecord> pendingQuality(@Param("keyword") String keyword, @Param("queryField") String queryField,
                                       @Param("workOrderId") Long workOrderId, @Param("offset") int offset, @Param("limit") int limit);

    @Insert("""
            INSERT INTO mes_produce_record(product_sn, work_order_id, process_id, employee_id, equipment_id, produce_qty, status, start_time, remark, create_time, update_time)
            VALUES(#{productSn}, #{workOrderId}, #{processId}, #{employeeId}, #{equipmentId}, #{produceQty}, 0, NOW(), #{remark}, NOW(), NOW())
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ProduceRecord record);

    @Update("UPDATE mes_produce_record SET status = 1, end_time = NOW(), remark = #{remark}, update_time = NOW() WHERE id = #{id} AND status = 0")
    int finish(@Param("id") Long id, @Param("remark") String remark);

    @Update("""
            UPDATE mes_produce_record
            SET product_sn = #{productSn}, work_order_id = #{workOrderId}, process_id = #{processId},
                employee_id = #{employeeId}, equipment_id = #{equipmentId}, produce_qty = #{produceQty}, status = #{status},
                start_time = #{startTime}, end_time = #{endTime}, remark = #{remark}, update_time = NOW()
            WHERE id = #{id}
            """)
    int update(ProduceRecord record);

    @Delete("DELETE FROM mes_produce_record WHERE id = #{id}")
    int delete(@Param("id") Long id);
    @Select("""
            SELECT pr.id, pr.product_sn, pr.work_order_id, wo.order_no, pr.process_id, mp.process_name,
                   pr.employee_id, emp.emp_name AS employee_name, pr.equipment_id, eq.equipment_name,
                   pr.produce_qty, pr.status, pr.start_time, pr.end_time, pr.remark, pr.create_time, pr.update_time
            FROM mes_produce_record pr
            LEFT JOIN mes_work_order wo ON pr.work_order_id = wo.id
            LEFT JOIN mes_process mp ON pr.process_id = mp.id
            LEFT JOIN mes_employee emp ON pr.employee_id = emp.id
            LEFT JOIN mes_equipment eq ON pr.equipment_id = eq.id
            WHERE pr.status = 1
              AND (#{startDate} IS NULL OR DATE(pr.end_time) >= #{startDate})
              AND (#{endDate} IS NULL OR DATE(pr.end_time) <= #{endDate})
            ORDER BY pr.end_time DESC, pr.id DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<ProduceRecord> listFinishedByDateRange(@Param("startDate") java.time.LocalDate startDate, @Param("endDate") java.time.LocalDate endDate,
                                                @Param("offset") int offset, @Param("limit") int limit);

}
