public class EmployeePayrollException extends RuntimeException {

    public enum ExceptionType {
        CONNECTION_ERROR,
        SQL_ERROR
    }

    ExceptionType type;

    public EmployeePayrollException(ExceptionType type, String message) {
        super(message);
        this.type = type;
    }
}
