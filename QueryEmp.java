import java.sql.*;
public class QueryEmp {
  public static void main(String[] args) throws Exception {
    String url="jdbc:mysql://localhost:3306/vacuum_mes?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai";
    try (Connection c=DriverManager.getConnection(url,"root","");
         Statement s=c.createStatement();
         ResultSet r=s.executeQuery("SELECT id, emp_name, emp_no, username, password, role, status FROM mes_employee ORDER BY id")) {
      while(r.next()) {
        System.out.printf("%s\t%s\t%s\t%s\t%s\t%s\t%s%n", r.getLong(1), r.getString(2), r.getString(3), r.getString(4), r.getString(5), r.getInt(6), r.getInt(7));
      }
    }
  }
}
