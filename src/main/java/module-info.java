module kz.iitu.finalexam {
    requires javafx.controls;
    requires javafx.fxml;

    requires java.sql;          // JDBC
    requires org.postgresql.jdbc; // драйвер PostgreSQL (автоматический модуль)
    requires com.google.gson;   // экспорт отчётов в JSON

    opens kz.iitu.finalexam to javafx.fxml;
    exports kz.iitu.finalexam;
}
