module kz.iitu.finalexam {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;

    requires org.controlsfx.controls;
    requires org.kordamp.bootstrapfx.core;

    requires java.sql;
    requires bcrypt;
    requires java.net.http;
    requires com.google.gson;
    requires java.desktop;

    opens kz.iitu.finalexam to javafx.fxml;
    exports kz.iitu.finalexam;
    exports kz.iitu.finalexam.controller;
    opens kz.iitu.finalexam.controller to javafx.fxml;
}