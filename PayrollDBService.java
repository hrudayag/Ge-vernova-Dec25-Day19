import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PayrollDBService {

    private static PayrollDBService payrollDBService;
    private PreparedStatement payrollByNameStmt;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/payroll_service";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    private PayrollDBService() {}

    public static PayrollDBService getInstance() {
        if (payrollDBService == null)
            payrollDBService = new PayrollDBService();
        return payrollDBService;
    }

    private Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(DB_URL, USER, PASSWORD);
        } catch (Exception e) {
            throw new EmployeePayrollException(
                    EmployeePayrollException.ExceptionType.CONNECTION_ERROR,
                    e.getMessage());
        }
    }

    /* UC2 + UC4 */
    public List<EmployeePayrollData> readData() {
        String sql = "SELECT id,name,gender,basic_pay,start FROM employee_payroll";
        List<EmployeePayrollData> list = new ArrayList<>();
        try (Connection con = getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new EmployeePayrollData(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("gender"),
                        rs.getDouble("basic_pay"),
                        rs.getDate("start").toLocalDate()
                ));
            }
        } catch (SQLException e) {
            throw new EmployeePayrollException(
                    EmployeePayrollException.ExceptionType.SQL_ERROR,
                    e.getMessage());
        }
        return list;
    }

    /* Refactored UC4 */
    public List<EmployeePayrollData> getEmployeeByName(String name) {
        List<EmployeePayrollData> list = new ArrayList<>();
        try (Connection con = getConnection()) {

            if (payrollByNameStmt == null) {
                payrollByNameStmt =
                        con.prepareStatement("SELECT * FROM employee_payroll WHERE name = ?");
            }
            payrollByNameStmt.setString(1, name);
            ResultSet rs = payrollByNameStmt.executeQuery();

            while (rs.next()) {
                list.add(new EmployeePayrollData(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("gender"),
                        rs.getDouble("basic_pay"),
                        rs.getDate("start").toLocalDate()
                ));
            }
        } catch (SQLException e) {
            throw new EmployeePayrollException(
                    EmployeePayrollException.ExceptionType.SQL_ERROR,
                    e.getMessage());
        }
        return list;
    }

    /* UC3 + UC4 */
    public int updateSalary(String name, double salary) {
        String sql = "UPDATE employee_payroll SET basic_pay = ? WHERE name = ?";
        try (Connection con = getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setDouble(1, salary);
            stmt.setString(2, name);
            return stmt.executeUpdate();

        } catch (SQLException e) {
            throw new EmployeePayrollException(
                    EmployeePayrollException.ExceptionType.SQL_ERROR,
                    e.getMessage());
        }
    }

    /* UC5 */
    public List<EmployeePayrollData> getEmployeesByDateRange(LocalDate start, LocalDate end) {
        String sql = "SELECT * FROM employee_payroll WHERE start BETWEEN ? AND ?";
        List<EmployeePayrollData> list = new ArrayList<>();
        try (Connection con = getConnection();
             PreparedStatement stmt = con.prepareStatement(sql)) {

            stmt.setDate(1, Date.valueOf(start));
            stmt.setDate(2, Date.valueOf(end));

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new EmployeePayrollData(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("gender"),
                        rs.getDouble("basic_pay"),
                        rs.getDate("start").toLocalDate()
                ));
            }
        } catch (SQLException e) {
            throw new EmployeePayrollException(
                    EmployeePayrollException.ExceptionType.SQL_ERROR,
                    e.getMessage());
        }
        return list;
    }

    /* UC6 */
    public void getSalaryStatsByGender() {
        String sql = """
            SELECT gender,
                   SUM(basic_pay),
                   AVG(basic_pay),
                   MIN(basic_pay),
                   MAX(basic_pay),
                   COUNT(*)
            FROM employee_payroll
            GROUP BY gender
        """;
        try (Connection con = getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                System.out.println(
                        rs.getString(1) + " -> SUM:" + rs.getDouble(2)
                                + " AVG:" + rs.getDouble(3)
                                + " MIN:" + rs.getDouble(4)
                                + " MAX:" + rs.getDouble(5)
                                + " COUNT:" + rs.getInt(6)
                );
            }
        } catch (SQLException e) {
            throw new EmployeePayrollException(
                    EmployeePayrollException.ExceptionType.SQL_ERROR,
                    e.getMessage());
        }
    }
}
