package com.session14_bai04.service;

import com.session14_bai04.model.Order;
import com.session14_bai04.model.Product;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CheckoutService {

    @Autowired
    private SessionFactory sessionFactory;

    @Transactional
    public String checkout(Long productId, int quantity) {

        Session session = sessionFactory.getCurrentSession();

        Product product = session.find(Product.class, productId);

        if (product == null) {
            throw new RuntimeException("Sản phẩm không tồn tại");
        }

        if (product.getStock() < quantity) {
            return "Không đủ hàng";
        }

        product.setStock(product.getStock() - quantity);

        Order order = new Order();
        order.setProductId(productId);
        order.setQuantity(quantity);
        order.setStatus("PENDING");
        order.setExpireTime(System.currentTimeMillis() + 15 * 60 * 1000);

        session.persist(order);

        return "Đặt hàng thành công";
    }
}
