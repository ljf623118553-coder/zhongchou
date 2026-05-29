package com.zhongchou.payment;

import com.zhongchou.common.ApiResponse;
import com.zhongchou.payment.dto.PaymentRecordResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create/{orderId}")
    public ApiResponse<PaymentRecordResponse> createPayment(@PathVariable Long orderId) {
        return ApiResponse.success(paymentService.createPayment(orderId));
    }

    @PostMapping("/mock/{orderId}/confirm")
    public ApiResponse<PaymentRecordResponse> mockPayConfirm(@PathVariable Long orderId) {
        return ApiResponse.success(paymentService.confirmPayment(orderId));
    }
}
