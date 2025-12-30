import java.time.LocalDate;

public class EmployeePayrollMain {

    public static void main(String[] args) {

        EmployeePayrollService service = new EmployeePayrollService();

        service.readEmployeePayrollData()
                .forEach(e -> System.out.println(e.name + " " + e.salary));

        service.updateEmployeeSalary("Terissa", 3000000.00);

        service.getEmployeeByName("Terissa")
                .forEach(e -> System.out.println("Updated: " + e.salary));

        service.getEmployeesByDateRange(
                LocalDate.of(2018, 1, 1),
                LocalDate.now()
        ).forEach(e -> System.out.println(e.name));

        service.getSalaryStatsByGender();
    }
}
