package com.shiyou.mes.mapper;

import com.shiyou.mes.entity.QualityCheck;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface QualityCheckMapper {
    @Select("""
            SELECT qc.id, qc.product_sn, qc.work_order_id, wo.order_no, qc.inspector_id, emp.emp_name AS inspector_name,
                   qc.result, qc.defect_desc, qc.check_time, qc.create_time, qc.update_time
            FROM mes_quality_check qc
            LEFT JOIN mes_work_order wo ON qc.work_order_id = wo.id
            LEFT JOIN mes_employee emp ON qc.inspector_id = emp.id
            WHERE (#{keyword} IS NULL OR #{keyword} = ''
                OR (#{queryField} = 'all' AND (qc.product_sn LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(wo.order_no,'') LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(emp.emp_name,'') LIKE CONCAT('%', #{keyword}, '%') OR CAST(qc.result AS CHAR) = #{keyword}))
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
            SELECT qc.id, qc.product_sn, qc.work_order_id, wo.order_no, qc.inspector_id, emp.emp_name AS inspector_name,
                   qc.result, qc.defect_desc, qc.check_time, qc.create_time, qc.update_time
            FROM mes_quality_check qc
            LEFT JOIN mes_work_order wo ON qc.work_order_id = wo.id
            LEFT JOIN mes_employee emp ON qc.inspector_id = emp.id
            WHERE qc.id = #{id}
            """)
    QualityCheck getById(@Param("id") Long id);

    @Select("SELECT id, product_sn, work_order_id, inspector_id, result, defect_desc, check_time, create_time, update_time FROM mes_quality_check WHERE product_sn = #{productSn} LIMIT 1")
    QualityCheck getByProductSn(@Param("productSn") String productSn);

    @Select("SELECT COUNT(*) FROM mes_quality_check WHERE result = 1")
    long countPass();

    @Select("SELECT COUNT(*) FROM mes_quality_check")
    long countAll();

    @Select("""
            SELECT defect_desc AS defectDesc, COUNT(*) AS total
            FROM mes_quality_check
            WHERE result = 0 AND defect_desc IS NOT NULL AND defect_desc <> ''
            GROUP BY defect_desc
            ORDER BY total DESC
            LIMIT 10
            """)
    List<Map<String, Object>> defectTop();

    @Insert("""
            INSERT INTO mes_quality_check(product_sn, work_order_id, inspector_id, result, defect_desc, check_time, create_time, update_time)
            VALUES(#{productSn}, #{workOrderId}, #{inspectorId}, #{result}, #{defectDesc}, NOW(), NOW(), NOW())
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(QualityCheck qualityCheck);

    @Update("""
            UPDATE mes_quality_check
            SET product_sn = #{productSn}, work_order_id = #{workOrderId}, inspector_id = #{inspectorId},
                result = #{result}, defect_desc = #{defectDesc}, update_time = NOW()
            WHERE id = #{id}
            """)
    int update(QualityCheck qualityCheck);

    @Delete("DELETE FROM mes_quality_check WHERE id = #{id}")
    int delete(@Param("id") Long id);
}
