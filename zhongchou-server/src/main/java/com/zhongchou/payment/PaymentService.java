package com.zhongchou.payment;

import com.zhongchou.payment.dto.PaymentRecordResponse;

public interface PaymentService {

    PaymentRecordResponse createPayment(Long orderId);

    PaymentRecordResponse confirmPayment(Long orderId);
}
