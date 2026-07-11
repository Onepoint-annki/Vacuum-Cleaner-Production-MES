package com.shiyou.mes.mapper;

import com.shiyou.mes.entity.Process;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ProcessMapper {
    @Select("""
            SELECT id, process_code, process_name, workstation, sort_no, standard_seconds, status, create_time, update_time
            FROM mes_process
            WHERE (#{keyword} IS NULL OR #{keyword} = '' OR process_code LIKE CONCAT('%', #{keyword}, '%') OR process_name LIKE CONCAT('%', #{keyword}, '%'))
            ORDER BY sort_no ASC, id ASC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<Process> list(@Param("keyword") String keyword, @Param("offset") int offset, @Param("limit") int limit);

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

    @Delete("DELETE FROM mes_process WHERE id = #{id}")
    int delete(@Param("id") Long id);
}