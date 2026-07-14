package com.oldfriends.Repository;

import com.oldfriends.Entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    Optional<Order> findByOrderNo(String orderNo);

    // 根据订单号和用户ID查询
    Optional<Order> findByOrderNoAndUserId(String orderNo, Long userId);

    // 根据用户ID查询所有订单，按创建时间倒序
    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    // 根据用户ID查询成功订单
    List<Order> findByUserIdAndStatusOrderByCreatedAtDesc(Long userId, Integer status);
}
