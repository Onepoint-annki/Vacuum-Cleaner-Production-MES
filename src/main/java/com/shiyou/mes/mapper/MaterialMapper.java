package com.shiyou.mes.mapper;

import com.shiyou.mes.entity.Material;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MaterialMapper {
    @Select("""
            SELECT id, material_code, material_name, unit, stock_num, safe_stock_num, status, create_time, update_time
            FROM mes_material
            WHERE (#{keyword} IS NULL OR #{keyword} = ''
                OR (#{queryField} = 'all' AND (material_code LIKE CONCAT('%', #{keyword}, '%') OR material_name LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(unit,'') LIKE CONCAT('%', #{keyword}, '%') OR CAST(status AS CHAR) = #{keyword}))
                OR (#{queryField} = 'materialCode' AND material_code LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'materialName' AND material_name LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'unit' AND IFNULL(unit,'') LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'status' AND CAST(status AS CHAR) = #{keyword})
            )
            ORDER BY id DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<Material> list(@Param("keyword") String keyword, @Param("queryField") String queryField, @Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT COUNT(*) FROM mes_material WHERE stock_num <= safe_stock_num")
    long countLowStock();

    @Select("SELECT id, material_code, material_name, unit, stock_num, safe_stock_num, status, create_time, update_time FROM mes_material WHERE id = #{id}")
    Material getById(@Param("id") Long id);

    @Insert("""
            INSERT INTO mes_material(material_code, material_name, unit, stock_num, safe_stock_num, status, create_time, update_time)
            VALUES(#{materialCode}, #{materialName}, #{unit}, #{stockNum}, #{safeStockNum}, #{status}, NOW(), NOW())
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Material material);

    @Update("""
            UPDATE mes_material
            SET material_code = #{materialCode}, material_name = #{materialName}, unit = #{unit}, stock_num = #{stockNum},
                safe_stock_num = #{safeStockNum}, status = #{status}, update_time = NOW()
            WHERE id = #{id}
            """)
    int update(Material material);

    @Delete("DELETE FROM mes_material WHERE id = #{id}")
    int delete(@Param("id") Long id);
    @Select("""
            SELECT id, material_code, material_name, unit, stock_num, safe_stock_num, status, create_time, update_time
            FROM mes_material
            WHERE stock_num <= safe_stock_num
            ORDER BY id DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<Material> listLowStock(@Param("offset") int offset, @Param("limit") int limit);

}
