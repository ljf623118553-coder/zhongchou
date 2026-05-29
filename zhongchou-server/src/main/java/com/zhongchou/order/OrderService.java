package com.zhongchou.order;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhongchou.entity.CrowdfundingProject;
import com.zhongchou.entity.ProjectReward;
import com.zhongchou.entity.SupportOrder;
import com.zhongchou.mapper.CrowdfundingProjectMapper;
import com.zhongchou.mapper.ProjectRewardMapper;
import com.zhongchou.mapper.SupportOrderMapper;
import com.zhongchou.order.dto.CreateOrderRequest;
import com.zhongchou.order.dto.OrderDetailResponse;
import com.zhongchou.order.dto.OrderResponse;
import com.zhongchou.project.ProjectStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final SupportOrderMapper orderMapper;
    private final CrowdfundingProjectMapper projectMapper;
    private final ProjectRewardMapper rewardMapper;

    @Transactional
    public OrderResponse createOrder(Long userId, CreateOrderRequest request) {
        CrowdfundingProject project = projectMapper.selectById(request.projectId());
        if (project == null) {
            throw new IllegalArgumentException("项目不存在");
        }
        if (!ProjectStatus.FUNDING.name().equals(project.getStatus())) {
            throw new IllegalArgumentException("项目不在众筹中");
        }
        if (project.getEndTime().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("众筹已结束");
        }

        ProjectReward reward = rewardMapper.selectById(request.rewardId());
        if (reward == null || !reward.getProjectId().equals(project.getId())) {
            throw new IllegalArgumentException("回报档位不存在");
        }
        if (reward.getRemainingQuantity() != null && reward.getRemainingQuantity() <= 0) {
            throw new IllegalArgumentException("该回报档位已售罄");
        }

        String orderNo = "ZC" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", (int) (Math.random() * 10000));

        SupportOrder order = new SupportOrder();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setProjectId(project.getId());
        order.setRewardId(reward.getId());
        order.setAddressId(request.addressId());
        order.setAmount(reward.getAmount());
        order.setStatus(OrderStatus.PENDING_PAYMENT.name());
        order.setRemark(request.remark());
        orderMapper.insert(order);

        return new OrderResponse(
                order.getId(), orderNo, project.getId(), reward.getId(),
                reward.getAmount(), OrderStatus.PENDING_PAYMENT.name()
        );
    }

    public Page<SupportOrder> pageMyOrders(Long userId, int pageNum, int pageSize, String status) {
        LambdaQueryWrapper<SupportOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupportOrder::getUserId, userId);
        if (status != null && !status.isBlank()) {
            wrapper.eq(SupportOrder::getStatus, status);
        }
        wrapper.orderByDesc(SupportOrder::getCreatedAt);
        return orderMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    public OrderDetailResponse getOrderDetail(Long orderId, Long userId) {
        SupportOrder order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("订单不存在");
        }
        CrowdfundingProject project = projectMapper.selectById(order.getProjectId());
        ProjectReward reward = rewardMapper.selectById(order.getRewardId());
        return new OrderDetailResponse(
                order.getId(), order.getOrderNo(), order.getUserId(),
                order.getProjectId(), project != null ? project.getTitle() : null,
                order.getRewardId(), reward != null ? reward.getTitle() : null,
                order.getAmount(), order.getStatus(), order.getRemark(),
                order.getPaidAt(), order.getCreatedAt()
        );
    }

    public Page<SupportOrder> pageAllOrders(int pageNum, int pageSize, String status) {
        LambdaQueryWrapper<SupportOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isBlank()) {
            wrapper.eq(SupportOrder::getStatus, status);
        }
        wrapper.orderByDesc(SupportOrder::getCreatedAt);
        return orderMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    @Transactional
    public void paySuccess(Long orderId) {
        SupportOrder order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!OrderStatus.PENDING_PAYMENT.name().equals(order.getStatus())) {
            throw new IllegalArgumentException("订单状态不允许支付");
        }

        order.setStatus(OrderStatus.PAID.name());
        order.setPaidAt(LocalDateTime.now());
        orderMapper.updateById(order);

        // 更新项目已筹金额和支持人数
        CrowdfundingProject project = projectMapper.selectById(order.getProjectId());
        if (project != null) {
            project.setCurrentAmount(project.getCurrentAmount().add(order.getAmount()));
            project.setSupporterCount(project.getSupporterCount() + 1);
            projectMapper.updateById(project);
        }

        // 更新回报档位剩余数量
        ProjectReward reward = rewardMapper.selectById(order.getRewardId());
        if (reward != null && reward.getRemainingQuantity() != null) {
            reward.setRemainingQuantity(reward.getRemainingQuantity() - 1);
            rewardMapper.updateById(reward);
        }
    }

    public void cancelOrder(Long orderId, Long userId) {
        SupportOrder order = orderMapper.selectById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!OrderStatus.PENDING_PAYMENT.name().equals(order.getStatus())) {
            throw new IllegalArgumentException("订单状态不允许取消");
        }
        order.setStatus(OrderStatus.CANCELLED.name());
        orderMapper.updateById(order);
    }
}
