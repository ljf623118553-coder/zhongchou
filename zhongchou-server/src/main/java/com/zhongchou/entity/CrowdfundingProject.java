package com.zhongchou.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("crowdfunding_project")
public class CrowdfundingProject {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long creatorId;

    private Long categoryId;

    private String title;

    private String summary;

    private String coverUrl;

    private String detail;

    private BigDecimal targetAmount;

    private BigDecimal currentAmount;

    private Integer supporterCount;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private String status;

    private String rejectReason;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
