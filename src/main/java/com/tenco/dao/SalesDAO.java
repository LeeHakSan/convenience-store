package com.tenco.dao;

import com.tenco.dto.Product;
import com.tenco.dto.TodaySales;
import com.tenco.util.DBConnectionManager;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SalesDAO {

    public boolean processSale(Product product, int quantity) throws SQLException {
        String insertSql = "INSERT INTO sales (product_id, quantity, unit_price, sold_at) VALUES (?, ?, ?, ?)";
        String updateSql = "UPDATE product SET stock = stock - ? WHERE barcode = ? AND stock >= ?";

        // Connection도 try-with-resources에 넣으면 마지막에 자동으로 닫힙니다.
        try (Connection conn = DBConnectionManager.getConnection()) {
            try {
                conn.setAutoCommit(false); // 트랜잭션 시작

                // 1. 재고 차감 (DB에서 직접 계산 및 검증)
                try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                    pstmt.setInt(1, quantity);
                    pstmt.setString(2, product.getBarcode());
                    pstmt.setInt(3, quantity);

                    int rows = pstmt.executeUpdate();
                    if (rows == 0) {
                        // 영향을 받은 행이 0개라면 재고가 부족하거나 바코드가 틀린 것임
                        throw new SQLException("재고가 부족하여 판매할 수 없습니다.");
                    }
                }

                // 2. 판매 기록 추가
                try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                    pstmt.setInt(1, product.getId());
                    pstmt.setInt(2, quantity);
                    pstmt.setBigDecimal(3, product.getPrice());
                    pstmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
                    pstmt.executeUpdate();
                }

                conn.commit(); // 모든 작업 성공 시 확정
                return true;

            } catch (SQLException e) {
                conn.rollback(); // 하나라도 실패 시 전체 취소
                System.err.println("판매 처리 중 오류 발생: " + e.getMessage());
                throw e; // 서비스 레이어에서 알 수 있게 예외를 다시 던짐
            }
        }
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
