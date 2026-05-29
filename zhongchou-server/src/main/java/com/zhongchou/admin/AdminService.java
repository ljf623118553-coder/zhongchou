package com.zhongchou.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zhongchou.entity.CrowdfundingProject;
import com.zhongchou.entity.SupportOrder;
import com.zhongchou.entity.SysUser;
import com.zhongchou.mapper.CrowdfundingProjectMapper;
import com.zhongchou.mapper.SupportOrderMapper;
import com.zhongchou.mapper.SysUserMapper;
import com.zhongchou.project.ProjectStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final SysUserMapper userMapper;
    private final CrowdfundingProjectMapper projectMapper;
    private final SupportOrderMapper orderMapper;

    public Map<String, Object> getOverview() {
        long userCount = userMapper.selectCount(null);
        long projectCount = projectMapper.selectCount(null);
        long pendingAuditCount = projectMapper.selectCount(
                new LambdaQueryWrapper<CrowdfundingProject>()
                        .eq(CrowdfundingProject::getStatus, ProjectStatus.PENDING_AUDIT.name())
        );
        long orderCount = orderMapper.selectCount(null);

        Map<String, Object> result = new HashMap<>();
        result.put("userCount", userCount);
        result.put("projectCount", projectCount);
        result.put("pendingAuditCount", pendingAuditCount);
        result.put("orderCount", orderCount);
        return result;
    }
}
