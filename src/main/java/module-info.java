module kz.iitu.finalexam {
    requires javafx.controls;
    requires javafx.fxml;

    requires java.sql;            // JDBC
    requires org.postgresql.jdbc; // драйвер PostgreSQL (автоматический модуль)
    requires com.zaxxer.hikari;   // пул соединений
    requires com.google.gson;     // JSON-хранилище и экспорт отчётов

    opens kz.iitu.finalexam to javafx.fxml;
    exports kz.iitu.finalexam;
}
