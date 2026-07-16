package com.shiyou.mes.mapper;

import com.shiyou.mes.entity.WorkOrder;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface WorkOrderMapper {
    @Select("""
            SELECT id, order_no, product_model, plan_num, finish_num, status, remark, start_time, finish_time, create_time, update_time
            FROM mes_work_order
            WHERE (#{keyword} IS NULL OR #{keyword} = ''
                OR (#{queryField} = 'all' AND (order_no LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(product_model,'') LIKE CONCAT('%', #{keyword}, '%')))
                OR (#{queryField} = 'orderNo' AND order_no LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'productModel' AND IFNULL(product_model,'') LIKE CONCAT('%', #{keyword}, '%'))
            )
              AND (#{status} IS NULL OR status = #{status})
            ORDER BY id DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<WorkOrder> list(@Param("keyword") String keyword, @Param("queryField") String queryField, @Param("status") Integer status, @Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT id, order_no, product_model, plan_num, finish_num, status, remark, start_time, finish_time, create_time, update_time FROM mes_work_order WHERE id = #{id}")
    WorkOrder getById(@Param("id") Long id);

    @Select("SELECT id, order_no, product_model, plan_num, finish_num, status, remark, start_time, finish_time, create_time, update_time FROM mes_work_order WHERE order_no = #{orderNo}")
    WorkOrder getByOrderNo(@Param("orderNo") String orderNo);

    @Select("SELECT COUNT(*) FROM mes_work_order")
    long countAll();

    @Select("SELECT COUNT(*) FROM mes_work_order WHERE status = 1")
    long countRunning();

    @Insert("""
            INSERT INTO mes_work_order(order_no, product_model, plan_num, finish_num, status, remark, create_time, update_time)
            VALUES(#{orderNo}, #{productModel}, #{planNum}, 0, 0, #{remark}, NOW(), NOW())
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(WorkOrder workOrder);

    @Update("""
            UPDATE mes_work_order
            SET order_no = #{orderNo}, product_model = #{productModel}, plan_num = #{planNum}, remark = #{remark}, update_time = NOW()
            WHERE id = #{id}
            """)
    int update(WorkOrder workOrder);

    @Update("""
            UPDATE mes_work_order
            SET status = #{status},
                start_time = CASE WHEN #{status} = 1 AND start_time IS NULL THEN NOW() ELSE start_time END,
                finish_time = CASE WHEN #{status} = 2 THEN NOW() ELSE finish_time END,
                update_time = NOW()
            WHERE id = #{id}
            """)
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Update("UPDATE mes_work_order SET finish_num = LEAST(plan_num, finish_num + #{qty}), update_time = NOW() WHERE id = #{id}")
    int increaseFinishNum(@Param("id") Long id, @Param("qty") Integer qty);

    @Delete("DELETE FROM mes_work_order WHERE id = #{id}")
    int delete(@Param("id") Long id);
}
