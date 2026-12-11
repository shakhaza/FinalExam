package kz.iitu.finalexam.repository.json;

import com.google.gson.JsonObject;
import kz.iitu.finalexam.model.user.CustomerProfile;
import kz.iitu.finalexam.model.user.EmployeeProfile;
import kz.iitu.finalexam.model.user.HashedPassword;
import kz.iitu.finalexam.model.user.Position;
import kz.iitu.finalexam.model.user.Role;
import kz.iitu.finalexam.model.user.User;

import java.math.BigDecimal;

/**
 * Перевод пользователя в JSON-объект и обратно. Поля перечислены явно — так видно, что лежит в файле,
 * и не нужна рефлексия. Поля «чужого» профиля просто не записываются.
 */
class UserJson {

    static JsonObject toJson(User user) {
        JsonObject json = new JsonObject();
        json.addProperty("id", user.getId().toString());
        json.addProperty("fullName", user.getFullName());
        json.addProperty("login", user.getLogin());
        json.addProperty("passwordHash", user.getPassword().getHash());
        json.addProperty("passwordSalt", user.getPassword().getSalt());
        json.addProperty("role", user.getRole().name());
        json.addProperty("active", user.isActive());
        json.addProperty("createdAt", user.getCreatedAt().toString());

        CustomerProfile customer = user.getCustomerProfile();
        if (customer != null) {
            json.addProperty("balance", customer.getBalance().toPlainString());
            json.addProperty("bonusPoints", customer.getBonusPoints());
            json.addProperty("drinksPurchased", customer.getDrinksPurchased());
            json.addProperty("vip", customer.isVip());
        }
        EmployeeProfile employee = user.getEmployeeProfile();
        if (employee != null) {
            json.addProperty("position", employee.getPosition().name());
            json.addProperty("completedOrders", employee.getCompletedOrders());
        }
        return json;
    }

    static User fromJson(JsonObject json) {
        Role role = Role.valueOf(json.get("role").getAsString());
        CustomerProfile customer = null;
        EmployeeProfile employee = null;
        if (role.isCustomer()) {
            customer = new CustomerProfile(new BigDecimal(json.get("balance").getAsString()),
                    json.get("bonusPoints").getAsInt(), json.get("drinksPurchased").getAsInt(),
                    json.get("vip").getAsBoolean());
        } else {
            employee = new EmployeeProfile(Position.valueOf(json.get("position").getAsString()),
                    json.get("completedOrders").getAsInt());
        }
        HashedPassword password = new HashedPassword(json.get("passwordHash").getAsString(),
                json.get("passwordSalt").getAsString());
        return new User(JsonFile.getUuid(json, "id"), json.get("fullName").getAsString(),
                json.get("login").getAsString(), password, role, json.get("active").getAsBoolean(),
                JsonFile.getInstant(json, "createdAt"), customer, employee);
    }
}
