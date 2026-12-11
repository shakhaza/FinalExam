package kz.iitu.finalexam.model.user;

/**
 * Профиль сотрудника или администратора: должность и число выполненных заказов.
 */
public class EmployeeProfile {

    private final Position position;
    private int completedOrders;

    public EmployeeProfile(Position position, int completedOrders) {
        if (position == null) {
            throw new IllegalArgumentException("У сотрудника должна быть должность");
        }
        if (completedOrders < 0) {
            throw new IllegalArgumentException("Число выполненных заказов не может быть отрицательным");
        }
        this.position = position;
        this.completedOrders = completedOrders;
    }

    public static EmployeeProfile newEmployee(Position position) {
        return new EmployeeProfile(position, 0);
    }

    public Position getPosition() {
        return position;
    }

    public int getCompletedOrders() {
        return completedOrders;
    }
}
