package com.shiyou.mes.mapper;

import com.shiyou.mes.entity.StorageOut;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface StorageOutMapper {
    @Select("""
            SELECT so.id, ps.id AS storage_id, so.product_sn, so.work_order_id, wo.order_no, wo.product_model,
                   ps.location_code, so.operator_id, emp.emp_name AS operator_name, so.out_type, so.receiver,
                   so.out_time, so.remark, so.create_time, so.update_time
            FROM mes_storage_out so
            LEFT JOIN mes_product_storage ps ON so.product_sn = ps.product_sn
            LEFT JOIN mes_work_order wo ON so.work_order_id = wo.id
            LEFT JOIN mes_employee emp ON so.operator_id = emp.id
            WHERE (#{keyword} IS NULL OR #{keyword} = '' OR so.product_sn LIKE CONCAT('%',#{keyword},'%') OR IFNULL(wo.order_no,'') LIKE CONCAT('%',#{keyword},'%') OR IFNULL(ps.location_code,'') LIKE CONCAT('%',#{keyword},'%') OR IFNULL(so.receiver,'') LIKE CONCAT('%',#{keyword},'%'))
            ORDER BY so.id DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<StorageOut> list(@Param("keyword") String keyword, @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            SELECT so.id, ps.id AS storage_id, so.product_sn, so.work_order_id, ps.location_code, so.operator_id, so.out_type, so.receiver, so.out_time, so.remark, so.create_time, so.update_time
            FROM mes_storage_out so LEFT JOIN mes_product_storage ps ON so.product_sn = ps.product_sn
            WHERE ps.id = #{storageId} LIMIT 1
            """)
    StorageOut getByStorageId(@Param("storageId") Long storageId);

    @Select("""
            SELECT so.id, ps.id AS storage_id, so.product_sn, so.work_order_id, ps.location_code, so.operator_id, so.out_type, so.receiver, so.out_time, so.remark, so.create_time, so.update_time
            FROM mes_storage_out so LEFT JOIN mes_product_storage ps ON so.product_sn = ps.product_sn
            WHERE so.product_sn = #{productSn} LIMIT 1
            """)
    StorageOut getByProductSn(@Param("productSn") String productSn);

    @Insert("""
            INSERT INTO mes_storage_out(product_sn, work_order_id, operator_id, out_type, receiver, remark, out_time, create_time, update_time)
            VALUES(#{productSn}, #{workOrderId}, #{operatorId}, #{outType}, #{receiver}, #{remark}, NOW(), NOW(), NOW())
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(StorageOut item);
}
