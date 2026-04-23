package com.ss14_bai03.service;

import com.ss14_bai03.entity.Order;
import com.ss14_bai03.entity.Product;
import com.ss14_bai03.repository.OrderRepository;
import com.ss14_bai03.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FlashSaleService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Transactional
    public String buyProduct(Long productId, int quantity) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        if (product.getStock() < quantity) {
            return "THẤT BẠI: Sản phẩm đã hết hàng!";
        }

        product.setStock(product.getStock() - quantity);
        productRepository.save(product);

        Order order = new Order();
        order.setProductId(productId);
        order.setStatus("PAID");
        orderRepository.save(order);

        return "THÀNH CÔNG: Chốt đơn 1 chiếc iPhone 15!";
    }
}
