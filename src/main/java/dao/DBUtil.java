package dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;

import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class DBUtil {

    private static volatile EntityManagerFactory emf = null;

    /**
     * Lấy EntityManagerFactory cho persistence-unit "emailListPU".
     * Tự động override bằng DB_URL / DB_USER / DB_PASS (System property hoặc biến môi trường)
     * nếu có (vd: khi deploy trên Render hoặc cấu hình trong Tomcat catalina.properties).
     */
    public static EntityManagerFactory getEmFactory() {
        if (emf == null) {
            synchronized (DBUtil.class) {
                if (emf == null) {
                    Map<String, Object> props = new HashMap<>();
                    putIfPresent(props, "javax.persistence.jdbc.url", getConfig("DB_URL"));
                    putIfPresent(props, "javax.persistence.jdbc.user", getConfig("DB_USER"));
                    putIfPresent(props, "javax.persistence.jdbc.password", getConfig("DB_PASS"));
                    
                    System.out.println("=== CHECK DB CONFIG ===");
                    System.out.println("DB_URL  = " + getConfig("DB_URL"));
                    System.out.println("DB_USER = " + getConfig("DB_USER"));
                    System.out.println("DB_PASS = " + (getConfig("DB_PASS") != null ? "DA_CO" : "NULL"));
                    
                    emf = Persistence.createEntityManagerFactory("emailListPU", props);
                }
            }
        }
        return emf;
    }

    private static String getConfig(String key) {
        String value = System.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            value = System.getenv(key);
        }
        return (value != null && !value.trim().isEmpty()) ? value.trim() : null;
    }

    private static void putIfPresent(Map<String, Object> props, String propKey, String value) {
        if (value != null) {
            props.put(propKey, value);
        }
    }

    // Các hàm đóng tài nguyên JDBC giữ lại cho SQLGatewayDAO
    public static void closeStatement(Statement s) {
        try {
            if (s != null) {
                s.close();
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public static void closePreparedStatement(PreparedStatement ps) {
        try {
            if (ps != null) {
                ps.close();
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
    }

    public static void closeResultSet(ResultSet rs) {
        try {
            if (rs != null) {
                rs.close();
            }
        } catch (SQLException e) {
            System.out.println(e);
        }
    }
}
