package com.shiyou.mes.mapper;

import com.shiyou.mes.entity.Employee;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface EmployeeMapper {
    @Select("""
            SELECT id, emp_name, emp_no, username, dept, role, phone, status, create_time, update_time
            FROM mes_employee
            ORDER BY id DESC
            """)
    List<Employee> getAllEmployees();

    @Select("""
            SELECT id, emp_name, emp_no, username, password, dept, role, phone, status, create_time, update_time
            FROM mes_employee
            WHERE username = #{username}
            """)
    Employee getByUsername(@Param("username") String username);

    @Select("""
            SELECT id, emp_name, emp_no, username, password, dept, role, phone, status, create_time, update_time
            FROM mes_employee
            WHERE id = #{id}
            """)
    Employee getById(@Param("id") Long id);

    @Insert("""
            INSERT INTO mes_employee(emp_name, emp_no, username, password, dept, role, phone, status, create_time, update_time)
            VALUES(#{empName}, #{empNo}, #{username}, #{password}, #{dept}, #{role}, #{phone}, #{status}, NOW(), NOW())
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Employee employee);

    @Update("""
            UPDATE mes_employee
            SET emp_name = #{empName}, emp_no = #{empNo}, username = #{username}, password = #{password},
                dept = #{dept}, role = #{role}, phone = #{phone}, status = #{status}, update_time = NOW()
            WHERE id = #{id}
            """)
    int update(Employee employee);

    @Update("UPDATE mes_employee SET status = #{status}, update_time = NOW() WHERE id = #{id}")
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    @Delete("DELETE FROM mes_employee WHERE id = #{id}")
    int delete(@Param("id") Long id);
}