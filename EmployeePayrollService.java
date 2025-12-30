import java.time.LocalDate;
import java.util.List;

public class EmployeePayrollService {

    private PayrollDBService dbService = PayrollDBService.getInstance();
    private List<EmployeePayrollData> employeePayrollList;

    public List<EmployeePayrollData> readEmployeePayrollData() {
        employeePayrollList = dbService.readData();
        return employeePayrollList;
    }

    public void updateEmployeeSalary(String name, double salary) {
        int result = dbService.updateSalary(name, salary);
        if (result == 0)
            throw new EmployeePayrollException(
                    EmployeePayrollException.ExceptionType.SQL_ERROR,
                    "No employee found");
        employeePayrollList.stream()
                .filter(emp -> emp.name.equals(name))
                .forEach(emp -> emp.salary = salary);
    }

    public List<EmployeePayrollData> getEmployeeByName(String name) {
        return dbService.getEmployeeByName(name);
    }

    public List<EmployeePayrollData> getEmployeesByDateRange(LocalDate start, LocalDate end) {
        return dbService.getEmployeesByDateRange(start, end);
    }

    public void getSalaryStatsByGender() {
        dbService.getSalaryStatsByGender();
    }
}
