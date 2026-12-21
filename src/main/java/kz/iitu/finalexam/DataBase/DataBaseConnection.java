package kz.iitu.finalexam.DataBase;

import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DataBaseConnection {

    public static Connection getConnection() throws IOException, SQLException {

        Properties props = new Properties();

        try (FileReader reader = new FileReader("database.properties", StandardCharsets.UTF_8)) {
            props.load(reader);
        }

        long start = System.currentTimeMillis();

        Connection connection = DriverManager.getConnection(
                props.getProperty("database.url"),
                props.getProperty("database.user"),
                props.getProperty("database.password")
        );

        System.out.println("Connection: " + (System.currentTimeMillis() - start) + " ms");

        return connection;
    }
}
