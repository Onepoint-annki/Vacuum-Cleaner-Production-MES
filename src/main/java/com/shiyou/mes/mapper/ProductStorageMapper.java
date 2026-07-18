package com.shiyou.mes.mapper;

import com.shiyou.mes.entity.ProductStorage;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface ProductStorageMapper {
    @Select("""
            SELECT ps.id, ps.product_sn AS productSn, ps.work_order_id AS workOrderId, wo.order_no AS orderNo, wo.product_model AS productModel, ps.location_code AS locationCode,
                   ps.operator_id AS operatorId, emp.emp_name AS operatorName, ps.storage_time AS storageTime, ps.create_time AS createTime, ps.update_time AS updateTime
            FROM mes_product_storage ps
            LEFT JOIN mes_work_order wo ON ps.work_order_id = wo.id
            LEFT JOIN mes_employee emp ON ps.operator_id = emp.id
            WHERE (#{keyword} IS NULL OR #{keyword} = ''
                OR (#{queryField} = 'all' AND (ps.product_sn LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(wo.order_no,'') LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(wo.product_model,'') LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(ps.location_code,'') LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(emp.emp_name,'') LIKE CONCAT('%', #{keyword}, '%')))
                OR (#{queryField} = 'productSn' AND ps.product_sn LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'orderNo' AND IFNULL(wo.order_no,'') LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'productModel' AND IFNULL(wo.product_model,'') LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'locationCode' AND IFNULL(ps.location_code,'') LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'operatorName' AND IFNULL(emp.emp_name,'') LIKE CONCAT('%', #{keyword}, '%'))
            )
              AND (#{locationCode} IS NULL OR #{locationCode} = '' OR ps.location_code = #{locationCode})
            ORDER BY ps.id DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<ProductStorage> list(@Param("keyword") String keyword, @Param("queryField") String queryField, @Param("locationCode") String locationCode,
                              @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            SELECT ps.id, ps.product_sn AS productSn, ps.work_order_id AS workOrderId, wo.order_no AS orderNo, wo.product_model AS productModel, ps.location_code AS locationCode,
                   ps.operator_id AS operatorId, emp.emp_name AS operatorName, ps.storage_time AS storageTime, ps.create_time AS createTime, ps.update_time AS updateTime
            FROM mes_product_storage ps
            LEFT JOIN mes_work_order wo ON ps.work_order_id = wo.id
            LEFT JOIN mes_employee emp ON ps.operator_id = emp.id
            LEFT JOIN mes_storage_out so ON so.product_sn = ps.product_sn
            WHERE so.id IS NULL
              AND (#{keyword} IS NULL OR #{keyword} = ''
                OR ps.product_sn LIKE CONCAT('%', #{keyword}, '%')
                OR IFNULL(wo.order_no,'') LIKE CONCAT('%', #{keyword}, '%')
                OR IFNULL(wo.product_model,'') LIKE CONCAT('%', #{keyword}, '%')
                OR IFNULL(ps.location_code,'') LIKE CONCAT('%', #{keyword}, '%')
                OR CAST(ps.id AS CHAR) = #{keyword})
            ORDER BY ps.id DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<ProductStorage> availableForOut(@Param("keyword") String keyword, @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            SELECT ps.id, ps.product_sn AS productSn, ps.work_order_id AS workOrderId, wo.order_no AS orderNo, wo.product_model AS productModel, ps.location_code AS locationCode,
                   ps.operator_id AS operatorId, emp.emp_name AS operatorName, ps.storage_time AS storageTime, ps.create_time AS createTime, ps.update_time AS updateTime
            FROM mes_product_storage ps
            LEFT JOIN mes_work_order wo ON ps.work_order_id = wo.id
            LEFT JOIN mes_employee emp ON ps.operator_id = emp.id
            WHERE ps.id = #{id}
            """)
    ProductStorage getById(@Param("id") Long id);

    @Select("SELECT id, product_sn, work_order_id, location_code, operator_id, storage_time, create_time, update_time FROM mes_product_storage WHERE product_sn = #{productSn} LIMIT 1")
    ProductStorage getByProductSn(@Param("productSn") String productSn);

    @Select("""
            SELECT wo.product_model AS productModel, ps.location_code AS locationCode, COUNT(*) AS stockNum
            FROM mes_product_storage ps
            LEFT JOIN mes_work_order wo ON ps.work_order_id = wo.id
            GROUP BY wo.product_model, ps.location_code
            ORDER BY wo.product_model, ps.location_code
            """)
    List<Map<String, Object>> stockSummary();

    @Insert("""
            INSERT INTO mes_product_storage(product_sn, work_order_id, location_code, operator_id, storage_time, create_time, update_time)
            VALUES(#{productSn}, #{workOrderId}, #{locationCode}, #{operatorId}, NOW(), NOW(), NOW())
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ProductStorage storage);

    @Update("""
            UPDATE mes_product_storage
            SET product_sn = #{productSn}, work_order_id = #{workOrderId}, location_code = #{locationCode},
                operator_id = #{operatorId}, update_time = NOW()
            WHERE id = #{id}
            """)
    int update(ProductStorage storage);

    @Delete("DELETE FROM mes_product_storage WHERE id = #{id}")
    int delete(@Param("id") Long id);
}
