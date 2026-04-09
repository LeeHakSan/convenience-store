package com.tenco.dao;

import com.tenco.dto.Product;
import com.tenco.dto.TodaySales;
import com.tenco.util.DBConnectionManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SalesDAO {

    // 판매 처리
    public boolean processSale(Product product, int quantity) throws SQLException {

        Connection conn = null;

        try {
            conn = DBConnectionManager.getConnection();
            conn.setAutoCommit(false); // 트랜잭션 시작

            // sales 테이블 판매기록 추가
            String insertSql = """
                    INSERT INTO sales (product_id, quantity, unit_price, sold_at) VALUES
                    (?, ?, ?, ?);
                    """;
            try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                pstmt.setInt(1, product.getId());
                pstmt.setInt(2, quantity);
                pstmt.setBigDecimal(3, product.getPrice());
                pstmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
                pstmt.executeUpdate();
            }

            String updateSql = """
                    UPDATE product SET stock = stock - ? WHERE barcode = ?
                    """;
            if (product.getStock() < quantity) {
                throw new SQLException("재고가 부족합니다.");
            } else {
                try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                    pstmt.setInt(1, quantity);
                    pstmt.setString(2, product.getBarcode());
                    pstmt.executeUpdate();
                }
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
        return false;
    }

    // 오늘 매출 집계
    public List<TodaySales> findTodaySales() throws SQLException {
        List<TodaySales> todaySalesList = new ArrayList<>();
        String sql = """
                SELECT
                	p.name AS product_name,
                    SUM(quantity) AS total_quantity,
                    SUM(quantity * unit_price) AS total_price
                FROM sales s
                JOIN product p ON s.product_id = p.id
                WHERE DATE(s.sold_at) = CURDATE()
                GROUP BY product_id;
                """;

        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                todaySalesList.add(TodaySales.builder()
                        .name(rs.getString("product_name"))
                        .totalQuantity(rs.getInt("total_quantity"))
                        .totalPrice(rs.getBigDecimal("total_price"))
                        .build());
            }
            return todaySalesList;
        }
    }

    public static void main(String[] args) {
        SalesDAO salesDAO = new SalesDAO();
        try {
            System.out.println(salesDAO.findTodaySales());
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}
