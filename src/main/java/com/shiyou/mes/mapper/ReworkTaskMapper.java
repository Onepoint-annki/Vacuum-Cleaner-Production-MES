package com.shiyou.mes.mapper;

import com.shiyou.mes.entity.ReworkTask;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ReworkTaskMapper {
    @Select("""
            SELECT rt.id, CONCAT('RW', LPAD(rt.id, 6, '0')) AS rework_no, rt.quality_check_id, rt.product_sn, rt.work_order_id, wo.order_no,
                   rt.inspector_id, ins.emp_name AS inspector_name, rt.operator_id, op.emp_name AS operator_name,
                   rt.inspector_id AS assigner_id, ins.emp_name AS assigner_name,
                   qc.check_type AS quality_check_type, qc.check_time AS quality_check_time,
                   CASE WHEN qc.rework_task_id IS NULL THEN NULL ELSE CONCAT('RW', LPAD(qc.rework_task_id, 6, '0')) END AS related_rework_no,
                   rt.status, rt.defect_desc, rt.rework_requirement AS rework_desc, rt.rework_requirement,
                   rt.rework_result AS finish_result, rt.rework_result, rt.assign_time, rt.finish_time, rt.create_time, rt.update_time
            FROM mes_rework_task rt
            LEFT JOIN mes_work_order wo ON rt.work_order_id = wo.id
            LEFT JOIN mes_employee op ON rt.operator_id = op.id
            LEFT JOIN mes_employee ins ON rt.inspector_id = ins.id
            LEFT JOIN mes_quality_check qc ON rt.quality_check_id = qc.id
            WHERE (#{operatorId} IS NULL OR rt.operator_id = #{operatorId})
              AND (#{status} IS NULL OR rt.status = #{status})
              AND (#{keyword} IS NULL OR #{keyword} = '' OR CONCAT('RW', LPAD(rt.id, 6, '0')) LIKE CONCAT('%',#{keyword},'%') OR rt.product_sn LIKE CONCAT('%',#{keyword},'%') OR IFNULL(wo.order_no,'') LIKE CONCAT('%',#{keyword},'%'))
            ORDER BY rt.id DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<ReworkTask> list(@Param("keyword") String keyword, @Param("operatorId") Long operatorId,
                          @Param("status") Integer status, @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            SELECT rt.id, CONCAT('RW', LPAD(rt.id, 6, '0')) AS rework_no, rt.quality_check_id, rt.product_sn, rt.work_order_id, wo.order_no,
                   rt.inspector_id, ins.emp_name AS inspector_name, rt.inspector_id AS assigner_id, ins.emp_name AS assigner_name,
                   rt.operator_id, op.emp_name AS operator_name,
                   qc.check_type AS quality_check_type, qc.check_time AS quality_check_time,
                   CASE WHEN qc.rework_task_id IS NULL THEN NULL ELSE CONCAT('RW', LPAD(qc.rework_task_id, 6, '0')) END AS related_rework_no,
                   rt.status, rt.defect_desc, rt.rework_requirement AS rework_desc, rt.rework_requirement,
                   rt.rework_result AS finish_result, rt.rework_result, rt.assign_time, rt.finish_time, rt.create_time, rt.update_time
            FROM mes_rework_task rt
            LEFT JOIN mes_work_order wo ON rt.work_order_id = wo.id
            LEFT JOIN mes_employee op ON rt.operator_id = op.id
            LEFT JOIN mes_employee ins ON rt.inspector_id = ins.id
            LEFT JOIN mes_quality_check qc ON rt.quality_check_id = qc.id
            WHERE rt.id = #{id}
            """)
    ReworkTask getById(@Param("id") Long id);

    @Select("""
            SELECT rt.id, CONCAT('RW', LPAD(rt.id, 6, '0')) AS rework_no, rt.quality_check_id, rt.product_sn, rt.work_order_id, wo.order_no,
                   rt.inspector_id, ins.emp_name AS inspector_name, rt.inspector_id AS assigner_id, ins.emp_name AS assigner_name,
                   rt.operator_id, op.emp_name AS operator_name,
                   qc.check_type AS quality_check_type, qc.check_time AS quality_check_time,
                   CASE WHEN qc.rework_task_id IS NULL THEN NULL ELSE CONCAT('RW', LPAD(qc.rework_task_id, 6, '0')) END AS related_rework_no,
                   rt.status, rt.defect_desc, rt.rework_requirement AS rework_desc, rt.rework_requirement,
                   rt.rework_result AS finish_result, rt.rework_result, rt.assign_time, rt.finish_time, rt.create_time, rt.update_time
            FROM mes_rework_task rt
            LEFT JOIN mes_work_order wo ON rt.work_order_id = wo.id
            LEFT JOIN mes_employee op ON rt.operator_id = op.id
            LEFT JOIN mes_employee ins ON rt.inspector_id = ins.id
            LEFT JOIN mes_quality_check qc ON rt.quality_check_id = qc.id
            WHERE rt.quality_check_id = #{qualityCheckId}
            LIMIT 1
            """)
    ReworkTask getByQualityCheckId(@Param("qualityCheckId") Long qualityCheckId);

    @Insert("""
            INSERT INTO mes_rework_task(product_sn, work_order_id, quality_check_id, inspector_id, operator_id, status, defect_desc, rework_requirement, assign_time, create_time, update_time)
            VALUES(#{productSn}, #{workOrderId}, #{qualityCheckId}, #{assignerId}, #{operatorId}, #{status}, #{defectDesc}, #{reworkDesc}, NOW(), NOW(), NOW())
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ReworkTask task);

    @Update("UPDATE mes_rework_task SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Update("""
            UPDATE mes_rework_task
            SET status = 3, rework_result = #{finishResult}, finish_time = NOW(), update_time = NOW()
            WHERE id = #{id}
            """)
    int finish(@Param("id") Long id, @Param("finishResult") String finishResult);

    @Select("""
            SELECT rt.id, CONCAT('RW', LPAD(rt.id, 6, '0')) AS rework_no, rt.quality_check_id, rt.product_sn, rt.work_order_id, wo.order_no,
                   rt.inspector_id, ins.emp_name AS inspector_name, rt.operator_id, op.emp_name AS operator_name,
                   rt.inspector_id AS assigner_id, ins.emp_name AS assigner_name,
                   qc.check_type AS quality_check_type, qc.check_time AS quality_check_time,
                   CASE WHEN qc.rework_task_id IS NULL THEN NULL ELSE CONCAT('RW', LPAD(qc.rework_task_id, 6, '0')) END AS related_rework_no,
                   rt.status, rt.defect_desc, rt.rework_requirement AS rework_desc, rt.rework_requirement,
                   rt.rework_result AS finish_result, rt.rework_result, rt.assign_time, rt.finish_time, rt.create_time, rt.update_time
            FROM mes_rework_task rt
            LEFT JOIN mes_work_order wo ON rt.work_order_id = wo.id
            LEFT JOIN mes_employee op ON rt.operator_id = op.id
            LEFT JOIN mes_employee ins ON rt.inspector_id = ins.id
            LEFT JOIN mes_quality_check qc ON rt.quality_check_id = qc.id
            LEFT JOIN mes_quality_check rc ON rc.rework_task_id = rt.id AND rc.check_type = 1
            WHERE rt.status = 3 AND rc.id IS NULL
              AND (#{workOrderId} IS NULL OR rt.work_order_id = #{workOrderId})
              AND (#{keyword} IS NULL OR #{keyword} = '' OR CONCAT('RW', LPAD(rt.id, 6, '0')) LIKE CONCAT('%',#{keyword},'%') OR rt.product_sn LIKE CONCAT('%',#{keyword},'%') OR IFNULL(wo.order_no,'') LIKE CONCAT('%',#{keyword},'%') OR IFNULL(op.emp_name,'') LIKE CONCAT('%',#{keyword},'%'))
            ORDER BY rt.finish_time DESC, rt.id DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<ReworkTask> pendingRecheck(@Param("keyword") String keyword, @Param("workOrderId") Long workOrderId,
                                    @Param("offset") int offset, @Param("limit") int limit);

}

