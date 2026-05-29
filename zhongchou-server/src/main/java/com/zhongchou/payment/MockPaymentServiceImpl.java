package com.zhongchou.payment;

import com.zhongchou.entity.PaymentRecord;
import com.zhongchou.entity.SupportOrder;
import com.zhongchou.mapper.PaymentRecordMapper;
import com.zhongchou.mapper.SupportOrderMapper;
import com.zhongchou.order.OrderService;
import com.zhongchou.payment.dto.PaymentRecordResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@Primary
@RequiredArgsConstructor
public class MockPaymentServiceImpl implements PaymentService {

    private final PaymentRecordMapper paymentRecordMapper;
    private final SupportOrderMapper orderMapper;
    private final OrderService orderService;

    @Override
    public PaymentRecordResponse createPayment(Long orderId) {
        SupportOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }

        String paymentNo = "PAY" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", (int) (Math.random() * 10000));

        PaymentRecord record = new PaymentRecord();
        record.setPaymentNo(paymentNo);
        record.setOrderId(orderId);
        record.setChannel("MOCK");
        record.setAmount(order.getAmount());
        record.setStatus(PaymentStatus.WAITING.name());
        paymentRecordMapper.insert(record);

        return toResponse(record);
    }

    @Override
    @Transactional
    public PaymentRecordResponse confirmPayment(Long orderId) {
        SupportOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }

        PaymentRecord record = paymentRecordMapper.selectOne(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<PaymentRecord>()
                        .eq(PaymentRecord::getOrderId, orderId)
                        .eq(PaymentRecord::getStatus, PaymentStatus.WAITING.name())
        );
        if (record == null) {
            throw new IllegalArgumentException("支付记录不存在");
        }

        record.setStatus(PaymentStatus.SUCCESS.name());
        record.setPaidAt(LocalDateTime.now());
        paymentRecordMapper.updateById(record);

        orderService.paySuccess(orderId);

        return toResponse(record);
    }

    private PaymentRecordResponse toResponse(PaymentRecord record) {
        return new PaymentRecordResponse(
                record.getId(), record.getPaymentNo(), record.getOrderId(),
                record.getChannel(), record.getAmount(), record.getStatus(),
                record.getPaidAt(), record.getCreatedAt()
        );
    }
}
