package windowww;

import java.sql.Connection;

public class DB {

    private static final String URL =
            "jdbc:mysql://localhost:3306/pinayfoods";

    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() {

        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection con =
                    java.sql.DriverManager.getConnection(
                            URL,
                            USER,
                            PASSWORD
                    );

            System.out.println("CONNECTED SUCCESSFULLY!");

            return con;

        } catch (Exception e) {

            System.out.println("DATABASE ERROR:");
            e.printStackTrace();

            return null;
        }
    }

    public static void main(String[] args) {
        getConnection();
    }
}