package com.shiyou.mes.mapper;

import com.shiyou.mes.entity.QualityCheck;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface QualityCheckMapper {
    @Select("""
            SELECT qc.id, qc.product_sn, qc.work_order_id, wo.order_no, wo.product_model, qc.inspector_id, emp.emp_name AS inspector_name,
                   qc.result, qc.check_qty, qc.pass_qty, qc.fail_qty, qc.defect_desc, qc.check_type, qc.original_check_id, qc.rework_task_id,
                   CASE WHEN qc.rework_task_id IS NULL THEN NULL ELSE CONCAT('RW', LPAD(qc.rework_task_id, 6, '0')) END AS rework_no,
                   CASE WHEN gen_rt.id IS NULL THEN NULL ELSE CONCAT('RW', LPAD(gen_rt.id, 6, '0')) END AS generated_rework_no,
                   orig.result AS original_result,
                   qc.check_time, qc.create_time, qc.update_time
            FROM mes_quality_check qc
            LEFT JOIN mes_work_order wo ON qc.work_order_id = wo.id
            LEFT JOIN mes_employee emp ON qc.inspector_id = emp.id
            LEFT JOIN mes_quality_check orig ON qc.original_check_id = orig.id
            LEFT JOIN mes_rework_task gen_rt ON gen_rt.quality_check_id = qc.id
            WHERE (#{keyword} IS NULL OR #{keyword} = ''
                OR (#{queryField} = 'all' AND (qc.product_sn LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(wo.order_no,'') LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(emp.emp_name,'') LIKE CONCAT('%', #{keyword}, '%') OR CAST(qc.result AS CHAR) = #{keyword} OR IFNULL(CONCAT('RW', LPAD(qc.rework_task_id, 6, '0')),'') LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(CONCAT('RW', LPAD(gen_rt.id, 6, '0')),'') LIKE CONCAT('%', #{keyword}, '%')))
                OR (#{queryField} = 'productSn' AND qc.product_sn LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'orderNo' AND IFNULL(wo.order_no,'') LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'inspectorName' AND IFNULL(emp.emp_name,'') LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'result' AND CAST(qc.result AS CHAR) = #{keyword})
            )
              AND (#{workOrderId} IS NULL OR qc.work_order_id = #{workOrderId})
              AND (#{result} IS NULL OR qc.result = #{result})
            ORDER BY qc.id DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<QualityCheck> list(@Param("keyword") String keyword, @Param("queryField") String queryField, @Param("workOrderId") Long workOrderId,
                            @Param("result") Integer result, @Param("offset") int offset, @Param("limit") int limit);


    @Select("""
            SELECT qc.id, qc.product_sn, qc.work_order_id, wo.order_no, wo.product_model, qc.inspector_id, emp.emp_name AS inspector_name,
                   qc.result, qc.check_qty, qc.pass_qty, qc.fail_qty, qc.defect_desc, qc.check_type, qc.original_check_id, qc.rework_task_id,
                   CASE WHEN qc.rework_task_id IS NULL THEN NULL ELSE CONCAT('RW', LPAD(qc.rework_task_id, 6, '0')) END AS rework_no,
                   qc.check_time, qc.create_time, qc.update_time
            FROM mes_quality_check qc
            INNER JOIN (
                SELECT product_sn, MAX(id) AS latest_id
                FROM mes_quality_check
                GROUP BY product_sn
            ) latest ON latest.latest_id = qc.id
            LEFT JOIN mes_work_order wo ON qc.work_order_id = wo.id
            LEFT JOIN mes_employee emp ON qc.inspector_id = emp.id
            LEFT JOIN mes_product_storage ps ON ps.product_sn = qc.product_sn
            WHERE qc.result = 1
              AND ps.id IS NULL
              AND (#{keyword} IS NULL OR #{keyword} = ''
                OR (#{queryField} = 'all' AND (qc.product_sn LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(wo.order_no,'') LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(emp.emp_name,'') LIKE CONCAT('%', #{keyword}, '%')))
                OR (#{queryField} = 'productSn' AND qc.product_sn LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'orderNo' AND IFNULL(wo.order_no,'') LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'inspectorName' AND IFNULL(emp.emp_name,'') LIKE CONCAT('%', #{keyword}, '%'))
              )
            ORDER BY qc.id DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<QualityCheck> listQualifiedNotStored(@Param("keyword") String keyword, @Param("queryField") String queryField,
                                              @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            SELECT qc.id, qc.product_sn, qc.work_order_id, wo.order_no, wo.product_model, qc.inspector_id, emp.emp_name AS inspector_name,
                   qc.result, qc.check_qty, qc.pass_qty, qc.fail_qty, qc.defect_desc, qc.check_type, qc.original_check_id, qc.rework_task_id,
                   CASE WHEN qc.rework_task_id IS NULL THEN NULL ELSE CONCAT('RW', LPAD(qc.rework_task_id, 6, '0')) END AS rework_no,
                   CASE WHEN gen_rt.id IS NULL THEN NULL ELSE CONCAT('RW', LPAD(gen_rt.id, 6, '0')) END AS generated_rework_no,
                   orig.result AS original_result,
                   qc.check_time, qc.create_time, qc.update_time
            FROM mes_quality_check qc
            LEFT JOIN mes_work_order wo ON qc.work_order_id = wo.id
            LEFT JOIN mes_employee emp ON qc.inspector_id = emp.id
            LEFT JOIN mes_quality_check orig ON qc.original_check_id = orig.id
            LEFT JOIN mes_rework_task gen_rt ON gen_rt.quality_check_id = qc.id
            WHERE qc.id = #{id}
            """)
    QualityCheck getById(@Param("id") Long id);

    @Select("""
            SELECT id, product_sn, work_order_id, inspector_id, result, check_qty, pass_qty, fail_qty, defect_desc,
                   check_type, original_check_id, rework_task_id, check_time, create_time, update_time
            FROM mes_quality_check
            WHERE product_sn = #{productSn} AND (check_type IS NULL OR check_type = 0)
            ORDER BY id DESC
            LIMIT 1
            """)
    QualityCheck getInitialByProductSn(@Param("productSn") String productSn);

    @Select("SELECT id, product_sn, work_order_id, inspector_id, result, check_qty, pass_qty, fail_qty, defect_desc, check_type, original_check_id, rework_task_id, check_time, create_time, update_time FROM mes_quality_check WHERE product_sn = #{productSn} ORDER BY id DESC LIMIT 1")
    QualityCheck getByProductSn(@Param("productSn") String productSn);

    @Select("SELECT id, product_sn, work_order_id, inspector_id, result, check_qty, pass_qty, fail_qty, defect_desc, check_type, original_check_id, rework_task_id, check_time, create_time, update_time FROM mes_quality_check WHERE rework_task_id = #{reworkTaskId} AND check_type = 1 LIMIT 1")
    QualityCheck getRecheckByReworkTaskId(@Param("reworkTaskId") Long reworkTaskId);

    @Select("""
            SELECT COALESCE(SUM(
                CASE
                    WHEN pass_qty IS NOT NULL THEN pass_qty
                    WHEN result = 1 THEN COALESCE(NULLIF(check_qty, 0), 1)
                    ELSE 0
                END
            ), 0)
            FROM mes_quality_check
            """)
    long countPass();

    @Select("""
            SELECT COALESCE(SUM(
                CASE
                    WHEN fail_qty IS NOT NULL THEN fail_qty
                    WHEN result = 0 THEN COALESCE(NULLIF(check_qty, 0), 1)
                    ELSE 0
                END
            ), 0)
            FROM mes_quality_check
            """)
    long countFail();

    @Select("""
            SELECT COALESCE(SUM(
                CASE
                    WHEN check_qty IS NOT NULL AND check_qty > 0 THEN check_qty
                    WHEN pass_qty IS NOT NULL OR fail_qty IS NOT NULL THEN COALESCE(pass_qty, 0) + COALESCE(fail_qty, 0)
                    ELSE 1
                END
            ), 0)
            FROM mes_quality_check
            """)
    long countAll();

    @Select("""
            SELECT defect_desc AS defectDesc,
                   COALESCE(SUM(
                       CASE
                           WHEN fail_qty IS NOT NULL AND fail_qty > 0 THEN fail_qty
                           WHEN check_qty IS NOT NULL AND check_qty > 0 THEN check_qty
                           ELSE 1
                       END
                   ), 0) AS total
            FROM mes_quality_check
            WHERE result = 0 AND defect_desc IS NOT NULL AND defect_desc <> ''
            GROUP BY defect_desc
            ORDER BY total DESC
            LIMIT 10
            """)
    List<Map<String, Object>> defectTop();

    @Insert("""
            INSERT INTO mes_quality_check(product_sn, work_order_id, inspector_id, result, check_qty, pass_qty, fail_qty, defect_desc,
                                          check_type, original_check_id, rework_task_id, check_time, create_time, update_time)
            VALUES(#{productSn}, #{workOrderId}, #{inspectorId}, #{result}, #{checkQty}, #{passQty}, #{failQty}, #{defectDesc},
                   #{checkType}, #{originalCheckId}, #{reworkTaskId}, NOW(), NOW(), NOW())
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(QualityCheck qualityCheck);

    @Update("""
            UPDATE mes_quality_check
            SET product_sn = #{productSn}, work_order_id = #{workOrderId}, inspector_id = #{inspectorId},
                result = #{result}, check_qty = #{checkQty}, pass_qty = #{passQty}, fail_qty = #{failQty}, defect_desc = #{defectDesc},
                check_type = #{checkType}, original_check_id = #{originalCheckId}, rework_task_id = #{reworkTaskId}, update_time = NOW()
            WHERE id = #{id}
            """)
    int update(QualityCheck qualityCheck);

    @Delete("DELETE FROM mes_quality_check WHERE id = #{id}")
    int delete(@Param("id") Long id);
}
