package com.oldfriends.Service;

import com.oldfriends.Entity.Order;
import com.oldfriends.Entity.User;
import com.oldfriends.Repository.OrderRepository;
import com.oldfriends.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CharmService charmService;

    // 商品配置
    public Integer getCharmAmount(Integer productId) {
        switch (productId) {
            case 1: return 100;
            case 2: return 500;
            case 3: return 1000;
            case 4: return 3000;
            default: return null;
        }
    }

    public BigDecimal getPrice(Integer productId) {
        switch (productId) {
            case 1: return BigDecimal.valueOf(6.0);
            case 2: return BigDecimal.valueOf(28.0);
            case 3: return BigDecimal.valueOf(50.0);
            case 4: return BigDecimal.valueOf(128.0);
            default: return null;
        }
    }

    // 创建订单
    @Transactional
    public Order createOrder(Long userId, Integer productId) {
        Integer charmAmount = getCharmAmount(productId);
        BigDecimal price = getPrice(productId);

        if (charmAmount == null || price == null) {
            throw new RuntimeException("商品不存在");
        }

        Order order = new Order();
        order.setUserId(userId);
        order.setOrderNo(UUID.randomUUID().toString().replace("-", "").substring(0, 32));
        order.setCharmAmount(charmAmount);
        order.setPayAmount(price);
        order.setStatus(0);

        return orderRepository.save(order);
    }

    // 获取用户充值记录
    public List<Order> getOrdersByUserId(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    // 根据订单号查询
    public Order getOrderByNo(String orderNo) {
        return orderRepository.findByOrderNo(orderNo).orElse(null);
    }

    // 支付成功回调
    @Transactional
    public void paySuccess(String orderNo, String paymentId) {
        Order order = orderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new RuntimeException("订单不存在"));

        // 防止重复处理
        if (order.getStatus() == 1) {
            return;
        }

        order.setStatus(1);
        order.setPayTime(LocalDateTime.now());
        orderRepository.save(order);

        // 增加魅力值
        charmService.addCharmValue(
                order.getUserId(),
                order.getCharmAmount(),
                "recharge",
                "充值订单: " + orderNo
        );
    }
}
