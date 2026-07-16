package com.shiyou.mes.mapper;

import com.shiyou.mes.entity.InventoryMovement;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

@Mapper
public interface InventoryMovementMapper {
    @Select("""
            SELECT im.id, im.product_sn, im.work_order_id, wo.order_no, wo.product_model, im.location_code, im.movement_type,
                   im.qty, im.biz_no, im.operator_id, emp.emp_name AS operator_name, im.movement_time, im.remark, im.create_time
            FROM mes_inventory_movement im
            LEFT JOIN mes_work_order wo ON im.work_order_id = wo.id
            LEFT JOIN mes_employee emp ON im.operator_id = emp.id
            WHERE (#{keyword} IS NULL OR #{keyword} = '' OR im.product_sn LIKE CONCAT('%',#{keyword},'%') OR IFNULL(wo.order_no,'') LIKE CONCAT('%',#{keyword},'%') OR IFNULL(im.location_code,'') LIKE CONCAT('%',#{keyword},'%') OR IFNULL(im.biz_no,'') LIKE CONCAT('%',#{keyword},'%'))
              AND (#{movementType} IS NULL OR im.movement_type = #{movementType})
            ORDER BY im.id DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<InventoryMovement> list(@Param("keyword") String keyword, @Param("movementType") Integer movementType,
                                 @Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM mes_inventory_movement WHERE biz_no = #{bizNo}")
    int countByBizNo(@Param("bizNo") String bizNo);

    @Insert("""
            INSERT INTO mes_inventory_movement(product_sn, work_order_id, location_code, movement_type, qty, biz_no, operator_id, movement_time, remark, create_time)
            VALUES(#{productSn}, #{workOrderId}, #{locationCode}, #{movementType}, #{qty}, #{bizNo}, #{operatorId}, NOW(), #{remark}, NOW())
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(InventoryMovement item);

    @Select("""
            SELECT im.product_sn AS productSn, im.work_order_id AS workOrderId, wo.order_no AS orderNo, wo.product_model AS productModel,
                   im.location_code AS locationCode, SUM(im.qty) AS stockQty
            FROM mes_inventory_movement im
            LEFT JOIN mes_work_order wo ON im.work_order_id = wo.id
            WHERE (#{keyword} IS NULL OR #{keyword} = '' OR im.product_sn LIKE CONCAT('%',#{keyword},'%') OR IFNULL(wo.order_no,'') LIKE CONCAT('%',#{keyword},'%') OR IFNULL(im.location_code,'') LIKE CONCAT('%',#{keyword},'%'))
            GROUP BY im.product_sn, im.work_order_id, wo.order_no, wo.product_model, im.location_code
            HAVING SUM(im.qty) <> 0
            ORDER BY im.product_sn DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<Map<String, Object>> balance(@Param("keyword") String keyword, @Param("offset") int offset, @Param("limit") int limit);
}
