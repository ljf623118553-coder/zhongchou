package com.zhongchou.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("project_audit_record")
public class ProjectAuditRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long projectId;

    private Long adminId;

    private String result;

    private String reason;

    private LocalDateTime createdAt;
}
