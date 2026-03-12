package org.example.batchjobs;


import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import org.example.batchjobs.Product;

@Repository
public class ProductRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProductRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int[] batchInsert(List<Product> products) {
        String sql = "INSERT INTO product (" +
                "product_id, name, cost, sell_price, category, in_stock, " +
                "created_at, updated_at, invoice_id, invoice_paid_date, ship_date, ship_mode" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        return jdbcTemplate.batchUpdate(sql, new BatchPreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps, int i) throws SQLException {
                Product p = products.get(i);
                ps.setLong(1, p.getProductId());
                ps.setString(2, p.getName());
                ps.setBigDecimal(3, p.getCost());
                ps.setBigDecimal(4, p.getSellPrice());
                ps.setString(5, p.getCategory());
                ps.setBoolean(6, p.isInStock());
                ps.setTimestamp(7, p.getCreatedAt() != null ? Timestamp.valueOf(p.getCreatedAt()) : null);
                ps.setTimestamp(8, p.getUpdatedAt() != null ? Timestamp.valueOf(p.getUpdatedAt()) : null);
                ps.setLong(9, p.getInvoiceId());
                ps.setTimestamp(10, p.getInvoicePaidDate() != null ? Timestamp.valueOf(p.getInvoicePaidDate()) : null);
                ps.setTimestamp(11, p.getShipDate() != null ? Timestamp.valueOf(p.getShipDate()) : null);
                ps.setString(12, p.getShipMode());
            }

            @Override
            public int getBatchSize() {
                return products.size();
            }
        });
    }
}

