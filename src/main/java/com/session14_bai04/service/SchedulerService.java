package com.session14_bai04.service;

import com.session14_bai04.model.Order;
import com.session14_bai04.model.Product;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SchedulerService {

    @Autowired
    private SessionFactory sessionFactory;

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void releaseExpiredOrders() {

        Session session = sessionFactory.getCurrentSession();

        List<Order> orders = session.createQuery(
                "FROM Order WHERE status = 'PENDING' AND expireTime < :now",
                Order.class
        ).setParameter("now", System.currentTimeMillis()).list();

        for (Order order : orders) {

            Product product = session.find(Product.class, order.getProductId());

            if (product != null) {
                product.setStock(product.getStock() + order.getQuantity());
            }

            order.setStatus("CANCELLED");
        }
    }
}
