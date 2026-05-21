package migration;

import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DbMigration {
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static final String SQL_FILE_PATH = "db/db_setup.sql";

    public static void main(String[] args) {
        System.out.println("====================================================");
        System.out.println("STARTING E-COMMERCE CATALOG DATABASE MIGRATION");
        System.out.println("====================================================");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
                 Statement stmt = conn.createStatement()) {

                StringBuilder sqlContent = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new FileReader(SQL_FILE_PATH))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        int commentIdx = line.indexOf("--");
                        if (commentIdx != -1) line = line.substring(0, commentIdx);
                        if (!line.trim().isEmpty()) sqlContent.append(line.trim()).append(" ");
                    }
                }

                for (String query : sqlContent.toString().split(";")) {
                    if (!query.trim().isEmpty()) {
                        System.out.println("[EXECUTING] " + query.trim());
                        stmt.execute(query.trim());
                    }
                }
                System.out.println("[DONE] Catalog database, tables, and seed products are ready.");
            }
        } catch (Exception e) {
            System.err.println("[FAILED] Database migration failed.");
            e.printStackTrace();
        }
    }
}
