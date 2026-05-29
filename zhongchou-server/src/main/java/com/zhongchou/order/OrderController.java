package com.zhongchou.order;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhongchou.common.ApiResponse;
import com.zhongchou.entity.SupportOrder;
import com.zhongchou.order.dto.CreateOrderRequest;
import com.zhongchou.order.dto.OrderDetailResponse;
import com.zhongchou.order.dto.OrderResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ApiResponse<OrderResponse> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        return ApiResponse.success(orderService.createOrder(userId, request));
    }

    @GetMapping("/mine")
    public ApiResponse<Page<SupportOrder>> myOrders(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        return ApiResponse.success(orderService.pageMyOrders(userId, pageNum, pageSize, status));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderDetailResponse> getOrderDetail(@PathVariable Long id) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        return ApiResponse.success(orderService.getOrderDetail(id, userId));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<Void> cancelOrder(@PathVariable Long id) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        orderService.cancelOrder(id, userId);
        return ApiResponse.success();
    }
}
