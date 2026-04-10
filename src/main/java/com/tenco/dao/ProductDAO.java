package com.tenco.dao;


import com.tenco.dto.Product;
import com.tenco.util.DBConnectionManager;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

//
//## 4단계 - 상품 수정 (update)
//
//## 5단계 - 소프트 삭제 (delete)
//
//## 6단계 - 재고 부족 상품 조회 (findLowStock)
public class ProductDAO {

    //### 1단계 - 상품 전체 목록 조회 (findAll)
    public List<Product> findAll() throws SQLException {
        List<Product> productList = new ArrayList<>();
        String sql = """
                 SELECT * FROM product
                """;
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                productList.add(mapToProduct(rs));
            }
        }
        return productList;
    } // end of findAll()

    //### 2단계 - 바코드로 상품 조회 (findByBarcode)
    public Product findByBarcode(String barcode) throws SQLException {
        String sql = """
                        SELECT * FROM product where barcode = ?
                """;
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, barcode);
            ResultSet rs = pstmt.executeQuery();
            if (!rs.next()) {
                throw new SQLException("바코드를 정확히 입력해주세요!");
            }
            if (barcode.trim().isEmpty()) {
                throw new SQLException("바코드는 공백일 수 없습니다!");
            }
            return mapToProduct(rs);
        }
    } // end of findByBarcode()

    //### 3단계 - 상품 등록 (insert)
    public Boolean insert(Product product) throws SQLException {
        String sql = """
                INSERT INTO product (barcode, name, category, price, cost, stock, min_stock, expire_date) VALUES
                (?, ?, ?, ?, ?, ?, ?, ?);
                """;
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, product.getBarcode());
            pstmt.setString(2, product.getName());
            pstmt.setString(3, product.getCategory());
            pstmt.setBigDecimal(4, product.getPrice());
            pstmt.setBigDecimal(5, product.getCost());
            pstmt.setInt(6, product.getStock());
            pstmt.setInt(7, product.getMinStock());
            pstmt.setDate(8, Date.valueOf(product.getExpireDate()));
            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                return true;
            } else {
                return false;
            }
        }
    }

    // 상품 수정
    public Boolean update(Product product) throws SQLException {
        String sql = """
                UPDATE product
                SET barcode = ?, name = ?, category = ?, price = ?, cost = ? , stock = ?, min_stock = ?, expire_date = ?
                WHERE id = ?
                """;
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, product.getBarcode());
            pstmt.setString(2, product.getName());
            pstmt.setString(3, product.getCategory());
            pstmt.setBigDecimal(4, product.getPrice());
            pstmt.setBigDecimal(5, product.getCost());
            pstmt.setInt(6, product.getStock());
            pstmt.setInt(7, product.getMinStock());
            pstmt.setDate(8, Date.valueOf(product.getExpireDate()));
            pstmt.setInt(9, product.getId());
            int rows = pstmt.executeUpdate();

            if (rows > 0) {
                return true;
            } else {
                return false;
            }
        }
    }

    public Boolean softDelete(int id) throws SQLException {
        String sql = """
                UPDATE product SET is_active = 0 WHERE id = ?
                """;
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                return true;
            } else {
                return false;
            }
        }
    }

    public List<Product> findLowStock() throws SQLException {
        List<Product> productList = new ArrayList<>();
        String sql = """
                SELECT * FROM product WHERE stock <= min_stock AND is_active = TRUE;
                """;
        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                productList.add(mapToProduct(rs));
            }
        }
        return productList;
    }


    // 상품 조회 함수
    private Product mapToProduct(ResultSet rs) throws SQLException {
        return Product.builder()
                .id(rs.getInt("id"))
                .barcode(rs.getString("barcode"))
                .name(rs.getString("name"))
                .category(rs.getString("category"))
                .price(rs.getBigDecimal("price"))
                .cost(rs.getBigDecimal("cost"))
                .stock(rs.getInt("stock"))
                .minStock(rs.getInt("min_stock"))
                .expireDate(rs.getDate("expire_date").toLocalDate())
                .isActive(rs.getBoolean("is_active"))
                .build();
    }
}
