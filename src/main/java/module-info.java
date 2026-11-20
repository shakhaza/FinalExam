module kz.iitu.finalexam {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;
    requires jdk.jdi;
    requires java.sql;


    opens kz.iitu.finalexam to javafx.fxml;
    exports kz.iitu.finalexam;
}