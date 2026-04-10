package com.tenco.view;

import com.tenco.dto.Product;
import com.tenco.service.StoreService;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class StoreView {
    private final StoreService storeService = new StoreService();
    Scanner scanner = new Scanner(System.in);
//    다음 순서로 동작을 확인하세요:
    public void start() {
        while (true) {
            displayMenu();
            System.out.print("메뉴 선택: ");
            String choice = scanner.nextLine();

            try {
                switch (choice) {
                    case "1" :
                        getProductList();
                        break;
                    case "2" :
                        System.out.print("바코드를 입력 하세요 : ");
                        scanner.nextLine();
                        break;
                    case "3" :
                        break;
                    case "4" :
                        break;
                    case "5" :
                        break;
                    case "6" :
                        break;
                    case "7" :
                        break;
                    case "8" :
                        break;
                    case "9" :
                        break;
                    case "10" :
                        break;
                }
            } catch (SQLException e) {
                System.err.println("오류 발생: " + e.getMessage());
            }
        }
    }

//   1. 상품 목록 조회 (1번)
//   → 샘플 5개 모두 출력
//   → 허니버터칩 [재고부족], 삼각김밥/바나나맛우유 [유통기한임박] 표시
    private void getProductList() throws SQLException {
        List<Product> productList= storeService.getProductList();
        for (Product p : productList) {
            System.out.printf("상품번호 : %s | 바코드 : %s | 상품명 : %-7s | 카테고리 : %s | 가격 : %2f | 할인가 : %2f | 재고 : %d | 재고 부족 기준 : %d | 유통기한 : %s | 판매여부 : %b %n"
                              , p.getId(), p.getBarcode(), p.getName(), p.getCategory(),p.getPrice(), p.getCost(), p.getStock(), p.getMinStock(), p.getExpireDate(), p.isActive());
        }
    }
//   2. 바코드로 상품 검색 (2번)
//   → 8801234560001 입력 → 삼각김밥 정보 출력
//   → 없는 바코드 입력 → 상품 못 찾음 메시지
    private void findByBarcode(String targetName) throws SQLException {
        storeService.findByBarcode(targetName);

    }

//   3. 판매 처리 (3번)
//   → 8801234560001, 수량 2 → 판매 성공
//   → 재고 초과하는 수량 입력 → 재고부족 오류
//
//   4. 오늘 매출 조회 (4번)
//   → 방금 판매한 삼각김밥 출력 확인

//   5. 관리자 로그인 (5번)
//   → admin / admin123 → 성공
//   → 7~11번 메뉴 활성화 확인

//   6. 상품 등록 (7번)
//   → 신규 상품 등록 후 목록에서 확인

//   7. 상품 수정 (8번)
//   → 바코드로 상품 찾기 → 가격/재고 변경 확인
//   → Enter만 입력 시 기존 값 유지 확인

//   8. 상품 소프트 삭제 (9번)
//   → 삭제 후 목록에서 사라졌는지 확인
//   → DB에서 is_active = FALSE 여부 직접 확인

//   9. 재고 부족 알림 (10번)

//   → 재고 부족 상품 목록 + 발주 제안 수량 확인
//   10. 종료 (6번)

//   → 콘솔에 \"시스템을 종료합니다.\" 출력








    private void displayMenu() {
        System.out.println("\n==============================================================================================================");
        System.out.println("   편의점 관리 시스템 (현재: " + (storeService.loggedIn() ? storeService.getCurrentAdminName() + "님" : "로그아웃 상태") + ")");
        System.out.println("==============================================================================================================");
        System.out.print("[1] 상품 목록 조회 | [2] 상품 검색 | [3] 판매 처리 | [4] 오늘 매출 | ");
        System.out.println("[5] " + (storeService.loggedIn() ? "로그아웃" : "관리자 로그인")
                + " | [6] 상품 등록 | [7] 상품 수정 | [8] 상품 삭제 | [9] 재고 부족 알림 | [10] 종료");

    }

    public static void main(String[] args) {
        new StoreView().start();
    }





}
