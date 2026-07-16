package com.shiyou.mes.dto;

import com.shiyou.mes.entity.Employee;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class EmployeeView {
    private Long id;
    private String empName;
    private String empNo;
    private String dept;
    private Integer role;
    private String phone;
    private Integer status;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    public static EmployeeView from(Employee employee) {
        if (employee == null) return null;
        EmployeeView view = new EmployeeView();
        view.setId(employee.getId());
        view.setEmpName(employee.getEmpName());
        view.setEmpNo(employee.getEmpNo());
        view.setDept(employee.getDept());
        view.setRole(employee.getRole());
        view.setPhone(employee.getPhone());
        view.setStatus(employee.getStatus());
        view.setCreateTime(employee.getCreateTime());
        view.setUpdateTime(employee.getUpdateTime());
        return view;
    }
}
