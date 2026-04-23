package com.ss14_bai03;

import com.ss14_bai03.entity.Product;
import com.ss14_bai03.repository.OrderRepository;
import com.ss14_bai03.repository.ProductRepository;
import com.ss14_bai03.service.FlashSaleService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
@SpringBootApplication
public class Ss14Bai03Application {

    public static void main(String[] args) {
        SpringApplication.run(Ss14Bai03Application.class, args);
    }
    @Bean
    public CommandLineRunner runFlashSaleTest(ProductRepository productRepo, OrderRepository orderRepo, FlashSaleService flashSaleService) {
        return args -> {
            orderRepo.deleteAll();
            productRepo.deleteAll();
            Product iphone15 = new Product(null, "iPhone 15 Pro Max", 5, 0L);
            productRepo.save(iphone15);
            Long productId = iphone15.getId();

            System.out.println("\n===== BẮT ĐẦU FLASH SALE =====");
            System.out.println("Tồn kho hiện tại: 5 chiếc iPhone 15\n");

            int numberOfBuyers = 10;
            ExecutorService executor = Executors.newFixedThreadPool(numberOfBuyers);

            for (int i = 1; i <= numberOfBuyers; i++) {
                final int buyerId = i;
                executor.execute(() -> {
                    try {
                        String result = flashSaleService.buyProduct(productId, 1);
                        System.out.println("Người mua " + buyerId + " -> " + result);
                    } catch (ObjectOptimisticLockingFailureException e) {
                        System.out.println("Người mua " + buyerId + " -> THẤT BẠI: Hệ thống đang bận, vui lòng thử lại sau!");
                    } catch (Exception e) {
                        System.out.println("Người mua " + buyerId + " -> LỖI: " + e.getMessage());
                    }
                });
            }

            executor.shutdown();
            executor.awaitTermination(5, TimeUnit.SECONDS);

            System.out.println("\n===== KẾT THÚC FLASH SALE =====");
            Product finalProduct = productRepo.findById(productId).get();
            long totalOrders = orderRepo.count();

            System.out.println("Tồn kho còn lại: " + finalProduct.getStock() + " chiếc.");
            System.out.println("Tổng số đơn hàng đã tạo: " + totalOrders + " đơn.");
            System.out.println((totalOrders <= 5) ? "AN TOÀN: Không xảy ra bán lố!" : "LỖI NGHIÊM TRỌNG: Bị bán lố!");
        };
    }
}
