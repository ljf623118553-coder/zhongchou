package com.zhongchou.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("project_reward")
public class ProjectReward {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long projectId;

    private String title;

    private String description;

    private BigDecimal amount;

    private Integer totalQuantity;

    private Integer remainingQuantity;

    private String deliveryTime;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
