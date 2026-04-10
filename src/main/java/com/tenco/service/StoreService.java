package com.tenco.service;

import com.tenco.dao.AdminDAO;
import com.tenco.dao.ProductDAO;
import com.tenco.dao.SalesDAO;
import com.tenco.dto.Admin;
import com.tenco.dto.Product;
import com.tenco.dto.TodaySales;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class StoreService {
    private final AdminDAO adminDAO = new AdminDAO();
    private final ProductDAO productDAO = new ProductDAO();
    private final SalesDAO salesDAO = new SalesDAO();
    private static Admin admin;
    private static boolean isLogin = false;

    //로그인 (인증 후 상태 저장)
    public boolean login(String adminId, String password) throws SQLException {
        if (adminId.trim().isEmpty()) {
            System.out.println("아이디를 제대로 입력하세요.");
            return false;
        } else if (password.trim().isEmpty()) {
            System.out.println("비밀번호를 제대로 입력하세요");
            return false;
        } else {
            admin = adminDAO.login(adminId, password);
            System.out.println(admin.getName() + " 관리자님 반갑습니다");
            isLogin = true;
            return true;
        }

    }

    //logout()	void	로그아웃
    public void logout() {
        if (!isLogin) {
            System.out.println("로그인을 먼저 해주세요!");
        } else {
            System.out.println(admin.getName() + " 관리자님이 로그아웃 하셨습니다.");
            admin = null;
            isLogin = false;
        }
    }

    //로그인 상태 확인
    public boolean loggedIn() {
        if (!isLogin) {
            return false;
        } else {
            System.out.println("===== " + admin.getName() + "님 =====");
        }
        return isLogin;
    }

    //상품 목록
    public List<Product> getProductList() throws SQLException {
        if (productDAO.findAll().isEmpty()) {
            throw new SQLException("등록된 상품이 없습니다.");
        } else {
            return productDAO.findAll();
        }
    }

    // 판매 처리 (결과 메시지 반환)
    public String processSale(String barcode, int quantity) throws SQLException {
        Product targetProduct = productDAO.findByBarcode(barcode);
        // 1. 바코드 검증
        if (targetProduct == null) {
            return "바코드를 다시 입력 해주세요!";
        }
        // 2. 재고 확인
        if (targetProduct.getStock() < quantity) {
            return targetProduct.getName() + "의 재고가 부족합니다. 현재 재고 : " + targetProduct.getStock();
        }
        // 3. 판매 처리, 결과 값 반환
        boolean isSale = salesDAO.processSale(targetProduct, quantity);
        if (isSale) {
            return targetProduct.getName() + "의 상품을 " + quantity + "개 판매 하였습니다.";
        } else {
            return "상품 판매 실패";
        }
    }

    // 재고 부족 판단
    public boolean isLowStock(Product product) throws SQLException {
        if (product == null) return false;
        return product.getStock() <= product.getMinStock();
    }

    // 유통기한 임박 판단
    public boolean isNearExpiry(Product product) {
        // 2026-04-13
        if (product == null) { return false; }
        return product.getExpireDate().isBefore(LocalDate.now().plusDays(3));
    }

//    public static void main(String[] args) {
//        StoreService storeService = new StoreService();
//        try {
//            System.out.println(storeService.isNearExpiry(storeService.findByBarcode("8801234560001")));
//        } catch (SQLException e) {
//            throw new RuntimeException(e);
//        }
//    }

    // 현재 관리자 이름 반환
    public String getCurrentAdminName() {
        if (!isLogin) {
            System.out.println("로그인 상태가 아닙니다.");
            return null;
        } else {
            return admin.getName();
        }
    }

    // 바코드로 상품 1건 조회
    public Product findByBarcode(String barcode) throws SQLException {
        if (barcode.trim().isEmpty()) {
            throw new SQLException("바코드를 제대로 입력하세요.");
        }
        return productDAO.findByBarcode(barcode);
    }

    // 상품 등록 (DAO 위임)
    public boolean addProduct(Product product) throws SQLException {
        if (product == null) {
            System.out.println("제품을 추가할 수 없습니다.");
            return false;
        }
        productDAO.insert(product);
        return true;
    }

    // 상품 수정 (DAO 위임)
    public boolean updateProduct(Product product) throws SQLException {
        if (product == null) {
            System.out.println("상품을 수정할 수 없습니다.");
            return false;
        }
        productDAO.update(product);
        return true;
    }

    // 상품 소프트 삭제 (DAO 위임)
    public boolean deleteProduct(Product product) throws SQLException {
        if (product == null) {
            return false;
        }
        return productDAO.update(product);
    }

    // 재고 부족 상품 목록
    public List<Product> getLowStockProducts() throws SQLException {
        return productDAO.findLowStock();
    }

    // 오늘 매출 조회 (DAO 위임)
    public List<TodaySales> getTodaySales() throws SQLException {
        return salesDAO.findTodaySales();
    }

}
