package com.shiyou.mes.mapper;

import com.shiyou.mes.entity.ProductionException;
import com.shiyou.mes.entity.WorkOrder;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface ProductionExceptionMapper {
    @Select("""
            SELECT id, order_no, product_model, plan_num, finish_num, status, remark, start_time, finish_time, create_time, update_time
            FROM mes_work_order
            WHERE status <> 3
            ORDER BY CASE WHEN status = 1 THEN 0 WHEN status = 0 THEN 1 ELSE 2 END, id DESC
            """)
    List<WorkOrder> listReportableWorkOrders();

    @Select("""
            SELECT DISTINCT product_sn
            FROM (
                SELECT pr.product_sn
                FROM mes_produce_record pr
                WHERE pr.work_order_id = #{workOrderId}
                  AND pr.product_sn IS NOT NULL
                  AND pr.product_sn <> ''
                UNION
                SELECT ps.product_sn
                FROM mes_product_storage ps
                WHERE ps.work_order_id = #{workOrderId}
                  AND ps.product_sn IS NOT NULL
                  AND ps.product_sn <> ''
                UNION
                SELECT so.product_sn
                FROM mes_storage_out so
                WHERE so.work_order_id = #{workOrderId}
                  AND so.product_sn IS NOT NULL
                  AND so.product_sn <> ''
            ) t
            ORDER BY product_sn DESC
            """)
    List<String> listProductSnOptions(@Param("workOrderId") Long workOrderId);
    @Select("""
            SELECT pe.id, pe.product_sn, pe.work_order_id, wo.order_no,
                   pe.reporter_id AS report_user_id, pe.reporter_id, ru.emp_name AS report_user_name, ru.emp_name AS reporter_name,
                   pe.exception_type, pe.severity, pe.description AS exception_desc, pe.description,
                   pe.status, pe.handle_result, pe.handler_id, hu.emp_name AS handler_name,
                   pe.report_time, pe.handle_time, pe.create_time, pe.update_time
            FROM mes_production_exception pe
            LEFT JOIN mes_work_order wo ON pe.work_order_id = wo.id
            LEFT JOIN mes_employee ru ON pe.reporter_id = ru.id
            LEFT JOIN mes_employee hu ON pe.handler_id = hu.id
            WHERE (#{reportUserId} IS NULL OR pe.reporter_id = #{reportUserId})
              AND (#{status} IS NULL OR pe.status = #{status})
              AND (#{keyword} IS NULL OR #{keyword} = '' OR pe.product_sn LIKE CONCAT('%',#{keyword},'%') OR IFNULL(wo.order_no,'') LIKE CONCAT('%',#{keyword},'%') OR IFNULL(pe.exception_type,'') LIKE CONCAT('%',#{keyword},'%') OR IFNULL(pe.description,'') LIKE CONCAT('%',#{keyword},'%'))
            ORDER BY pe.id DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<ProductionException> list(@Param("keyword") String keyword, @Param("reportUserId") Long reportUserId,
                                   @Param("status") Integer status, @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            SELECT pe.id, pe.product_sn, pe.work_order_id, wo.order_no,
                   pe.reporter_id AS report_user_id, pe.reporter_id, ru.emp_name AS report_user_name, ru.emp_name AS reporter_name,
                   pe.exception_type, pe.severity, pe.description AS exception_desc, pe.description,
                   pe.status, pe.handle_result, pe.handler_id, hu.emp_name AS handler_name,
                   pe.report_time, pe.handle_time, pe.create_time, pe.update_time
            FROM mes_production_exception pe
            LEFT JOIN mes_work_order wo ON pe.work_order_id = wo.id
            LEFT JOIN mes_employee ru ON pe.reporter_id = ru.id
            LEFT JOIN mes_employee hu ON pe.handler_id = hu.id
            WHERE pe.id = #{id}
            """)
    ProductionException getById(@Param("id") Long id);

    @Insert("""
            INSERT INTO mes_production_exception(product_sn, work_order_id, reporter_id, exception_type, severity, description, status, report_time, create_time, update_time)
            VALUES(#{productSn}, #{workOrderId}, #{reportUserId}, #{exceptionType}, #{severity}, #{exceptionDesc}, 0, NOW(), NOW(), NOW())
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ProductionException item);

    @Update("""
            UPDATE mes_production_exception
            SET status = #{status}, handle_result = #{handleResult}, handler_id = #{handlerId}, handle_time = NOW(), update_time = NOW()
            WHERE id = #{id}
            """)
    int handle(ProductionException item);


    @Update("""
            UPDATE mes_production_exception
            SET product_sn = #{productSn}, work_order_id = #{workOrderId}, exception_type = #{exceptionType},
                description = #{exceptionDesc}, update_time = NOW()
            WHERE id = #{id}
            """)
    int updateInfo(ProductionException item);

    @Delete("DELETE FROM mes_production_exception WHERE id = #{id}")
    int delete(@Param("id") Long id);

}
