package com.shiyou.mes.mapper;

import com.shiyou.mes.entity.Process;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProcessMapper {
    @Select("""
            SELECT id, process_code, process_name, workstation, sort_no, standard_seconds, status, create_time, update_time
            FROM mes_process
            WHERE (#{keyword} IS NULL OR #{keyword} = ''
                OR (#{queryField} = 'all' AND (process_code LIKE CONCAT('%', #{keyword}, '%') OR process_name LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(workstation,'') LIKE CONCAT('%', #{keyword}, '%') OR CAST(status AS CHAR) = #{keyword}))
                OR (#{queryField} = 'processCode' AND process_code LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'processName' AND process_name LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'workstation' AND IFNULL(workstation,'') LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'status' AND CAST(status AS CHAR) = #{keyword})
            )
            ORDER BY sort_no ASC, id ASC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<Process> list(@Param("keyword") String keyword, @Param("queryField") String queryField, @Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT id, process_code, process_name, workstation, sort_no, standard_seconds, status, create_time, update_time FROM mes_process WHERE id = #{id}")
    Process getById(@Param("id") Long id);

    @Insert("""
            INSERT INTO mes_process(process_code, process_name, workstation, sort_no, standard_seconds, status, create_time, update_time)
            VALUES(#{processCode}, #{processName}, #{workstation}, #{sortNo}, #{standardSeconds}, #{status}, NOW(), NOW())
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Process process);

    @Update("""
            UPDATE mes_process
            SET process_code = #{processCode}, process_name = #{processName}, workstation = #{workstation}, sort_no = #{sortNo},
                standard_seconds = #{standardSeconds}, status = #{status}, update_time = NOW()
            WHERE id = #{id}
            """)
    int update(Process process);

    @Update("UPDATE mes_process SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Delete("DELETE FROM mes_process WHERE id = #{id}")
    int delete(@Param("id") Long id);
}
