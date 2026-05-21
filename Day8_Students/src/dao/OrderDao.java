package dao;

import config.DbConnection;
import models.Order;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class OrderDao {
    public boolean addOrder(Order order) throws SQLException {
        String sql = "INSERT INTO orders(total_amount, payment_method, payment_token, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DbConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, order.getTotalAmount());
            ps.setString(2, order.getPaymentMethod());
            ps.setString(3, order.getPaymentToken());
            ps.setString(4, order.getStatus());
            return ps.executeUpdate() > 0;
        }
    }
}
