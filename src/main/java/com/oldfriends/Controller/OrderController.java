package com.oldfriends.Controller;

import com.oldfriends.Dto.Result;
import com.oldfriends.Entity.Order;
import com.oldfriends.Service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/order")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // 创建充值订单
    @PostMapping("/create")
    public Result<Order> createOrder(@RequestParam Long userId, @RequestParam Integer productId) {
        try {
            Order order = orderService.createOrder(userId, productId);
            return Result.success(order);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 获取用户充值记录
    @GetMapping("/my-orders")
    public Result<List<Order>> getMyOrders(@RequestParam Long userId) {
        try {
            List<Order> orders = orderService.getOrdersByUserId(userId);
            return Result.success(orders);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    // 模拟支付（测试用）
    @PostMapping("/mock-pay")
    public Result<String> mockPay(@RequestParam String orderNo) {
        try {
            orderService.paySuccess(orderNo, "mock_" + System.currentTimeMillis());
            return Result.success("支付成功");
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
