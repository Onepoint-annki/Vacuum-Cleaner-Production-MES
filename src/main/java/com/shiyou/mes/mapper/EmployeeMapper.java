package com.shiyou.mes.mapper;

import com.shiyou.mes.entity.Employee;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface EmployeeMapper {
    @Select("""
            SELECT id, emp_name, emp_no, dept, role, phone, status, create_time, update_time
            FROM mes_employee
            WHERE (#{keyword} IS NULL OR #{keyword} = ''
                OR (#{queryField} = 'all' AND (emp_no LIKE CONCAT('%', #{keyword}, '%') OR emp_name LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(dept,'') LIKE CONCAT('%', #{keyword}, '%') OR IFNULL(phone,'') LIKE CONCAT('%', #{keyword}, '%')))
                OR (#{queryField} = 'empNo' AND emp_no LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'empName' AND emp_name LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'dept' AND IFNULL(dept,'') LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'phone' AND IFNULL(phone,'') LIKE CONCAT('%', #{keyword}, '%'))
                OR (#{queryField} = 'status' AND CAST(status AS CHAR) = #{keyword})
                OR (#{queryField} = 'role' AND CAST(role AS CHAR) = #{keyword})
            )
            ORDER BY id DESC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<Employee> list(@Param("keyword") String keyword, @Param("queryField") String queryField,
                        @Param("offset") int offset, @Param("limit") int limit);

    @Select("""
            SELECT id, emp_name, emp_no, dept, role, phone, status, create_time, update_time
            FROM mes_employee
            ORDER BY id DESC
            """)
    List<Employee> getAllEmployees();

    @Select("""
            SELECT id, emp_name, emp_no, password, dept, role, phone, status, create_time, update_time
            FROM mes_employee
            WHERE emp_no = #{empNo}
            """)
    Employee getByEmpNo(@Param("empNo") String empNo);

    @Select("""
            SELECT id, emp_name, emp_no, password, dept, role, phone, status, create_time, update_time
            FROM mes_employee
            WHERE id = #{id}
            """)
    Employee getById(@Param("id") Long id);

    @Insert("""
            INSERT INTO mes_employee(emp_name, emp_no, password, dept, role, phone, status, create_time, update_time)
            VALUES(#{empName}, #{empNo}, #{password}, #{dept}, #{role}, #{phone}, #{status}, NOW(), NOW())
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Employee employee);

    @Update("""
            UPDATE mes_employee
            SET emp_name = #{empName}, emp_no = #{empNo}, password = #{password},
                dept = #{dept}, role = #{role}, phone = #{phone}, status = #{status}, update_time = NOW()
            WHERE id = #{id}
            """)
    int update(Employee employee);

    @Update("UPDATE mes_employee SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Delete("DELETE FROM mes_employee WHERE id = #{id}")
    int delete(@Param("id") Long id);
}
