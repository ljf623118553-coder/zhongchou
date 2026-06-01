package com.zhongchou.project;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhongchou.entity.CrowdfundingProject;
import com.zhongchou.entity.ProjectAuditRecord;
import com.zhongchou.entity.ProjectCategory;
import com.zhongchou.entity.ProjectReward;
import com.zhongchou.entity.SysUser;
import com.zhongchou.mapper.CrowdfundingProjectMapper;
import com.zhongchou.mapper.ProjectAuditRecordMapper;
import com.zhongchou.mapper.ProjectCategoryMapper;
import com.zhongchou.mapper.ProjectRewardMapper;
import com.zhongchou.mapper.SysUserMapper;
import com.zhongchou.project.dto.AuditRequest;
import com.zhongchou.project.dto.CreateProjectRequest;
import com.zhongchou.project.dto.ProjectCardResponse;
import com.zhongchou.project.dto.ProjectDetailResponse;
import com.zhongchou.project.dto.UpdateProjectRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProjectService {

    private final CrowdfundingProjectMapper projectMapper;
    private final ProjectRewardMapper rewardMapper;
    private final ProjectCategoryMapper categoryMapper;
    private final ProjectAuditRecordMapper auditRecordMapper;
    private final SysUserMapper userMapper;

    public Page<CrowdfundingProject> pageProjects(int pageNum, int pageSize, Long categoryId, String keyword) {
        LambdaQueryWrapper<CrowdfundingProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CrowdfundingProject::getStatus, ProjectStatus.FUNDING.name());
        if (categoryId != null) {
            wrapper.eq(CrowdfundingProject::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(CrowdfundingProject::getTitle, keyword);
        }
        wrapper.orderByDesc(CrowdfundingProject::getCreatedAt);
        return projectMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    public ProjectDetailResponse getProjectDetail(Long projectId) {
        CrowdfundingProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new IllegalArgumentException("项目不存在");
        }

        SysUser creator = userMapper.selectById(project.getCreatorId());
        ProjectCategory category = project.getCategoryId() != null
                ? categoryMapper.selectById(project.getCategoryId()) : null;

        List<ProjectReward> rewards = rewardMapper.selectList(
                new LambdaQueryWrapper<ProjectReward>().eq(ProjectReward::getProjectId, projectId)
        );

        List<ProjectDetailResponse.RewardInfo> rewardInfos = rewards.stream()
                .map(r -> new ProjectDetailResponse.RewardInfo(
                        r.getId(), r.getTitle(), r.getDescription(),
                        r.getAmount(), r.getTotalQuantity(), r.getRemainingQuantity(),
                        r.getDeliveryTime()
                ))
                .toList();

        return new ProjectDetailResponse(
                project.getId(), project.getCreatorId(),
                creator != null ? creator.getNickname() : null,
                project.getTitle(), project.getSummary(), project.getCoverUrl(),
                project.getDetail(), project.getCategoryId(),
                category != null ? category.getName() : null,
                project.getTargetAmount(), project.getCurrentAmount(),
                project.getSupporterCount(), project.getStartTime(), project.getEndTime(),
                project.getStatus(), rewardInfos
        );
    }

    public ProjectDetailResponse getProjectDetailForOwner(Long projectId, Long userId) {
        CrowdfundingProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new IllegalArgumentException("项目不存在");
        }
        if (!project.getCreatorId().equals(userId)) {
            throw new IllegalArgumentException("无权查看此项目");
        }
        return getProjectDetail(projectId);
    }

    public void updateMyProject(Long projectId, Long userId, UpdateProjectRequest request) {
        CrowdfundingProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new IllegalArgumentException("项目不存在");
        }
        if (!project.getCreatorId().equals(userId)) {
            throw new IllegalArgumentException("无权编辑此项目");
        }
        if (!ProjectStatus.DRAFT.name().equals(project.getStatus())) {
            throw new IllegalArgumentException("只有草稿状态的项目才能编辑");
        }
        updateProject(projectId, request);
    }

    @Transactional
    public Long createProject(Long creatorId, CreateProjectRequest request) {
        CrowdfundingProject project = new CrowdfundingProject();
        project.setCreatorId(creatorId);
        project.setTitle(request.title());
        project.setSummary(request.summary());
        project.setCoverUrl(request.coverUrl());
        project.setDetail(request.detail());
        project.setCategoryId(request.categoryId());
        project.setTargetAmount(request.targetAmount());
        project.setEndTime(request.endTime());
        project.setCurrentAmount(java.math.BigDecimal.ZERO);
        project.setSupporterCount(0);
        project.setStatus(ProjectStatus.PENDING_AUDIT.name());
        projectMapper.insert(project);

        if (request.rewards() != null) {
            for (CreateProjectRequest.RewardItem item : request.rewards()) {
                ProjectReward reward = new ProjectReward();
                reward.setProjectId(project.getId());
                reward.setTitle(item.title());
                reward.setDescription(item.description());
                reward.setAmount(item.amount());
                reward.setTotalQuantity(item.totalQuantity());
                reward.setRemainingQuantity(item.totalQuantity());
                reward.setDeliveryTime(item.deliveryTime());
                rewardMapper.insert(reward);
            }
        }

        return project.getId();
    }

    @Transactional
    public Long copyProject(Long userId, Long sourceProjectId) {
        CrowdfundingProject source = projectMapper.selectById(sourceProjectId);
        if (source == null) {
            throw new IllegalArgumentException("项目不存在");
        }
        if (!source.getCreatorId().equals(userId)) {
            throw new IllegalArgumentException("只能复制自己的项目");
        }

        CrowdfundingProject newProject = new CrowdfundingProject();
        newProject.setCreatorId(userId);
        newProject.setTitle(source.getTitle() + "（副本）");
        newProject.setSummary(source.getSummary());
        newProject.setCoverUrl(source.getCoverUrl());
        newProject.setDetail(source.getDetail());
        newProject.setCategoryId(source.getCategoryId());
        newProject.setTargetAmount(source.getTargetAmount());
        newProject.setEndTime(source.getEndTime());
        newProject.setCurrentAmount(java.math.BigDecimal.ZERO);
        newProject.setSupporterCount(0);
        newProject.setStatus(ProjectStatus.DRAFT.name());
        projectMapper.insert(newProject);

        List<ProjectReward> sourceRewards = rewardMapper.selectList(
                new LambdaQueryWrapper<ProjectReward>().eq(ProjectReward::getProjectId, sourceProjectId)
        );
        for (ProjectReward sr : sourceRewards) {
            ProjectReward reward = new ProjectReward();
            reward.setProjectId(newProject.getId());
            reward.setTitle(sr.getTitle());
            reward.setDescription(sr.getDescription());
            reward.setAmount(sr.getAmount());
            reward.setTotalQuantity(sr.getTotalQuantity());
            reward.setRemainingQuantity(sr.getTotalQuantity());
            reward.setDeliveryTime(sr.getDeliveryTime());
            rewardMapper.insert(reward);
        }

        return newProject.getId();
    }

    public void submitForAudit(Long projectId, Long userId) {
        CrowdfundingProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new IllegalArgumentException("项目不存在");
        }
        if (!project.getCreatorId().equals(userId)) {
            throw new IllegalArgumentException("只能操作自己的项目");
        }
        if (!ProjectStatus.DRAFT.name().equals(project.getStatus())) {
            throw new IllegalArgumentException("只有草稿状态的项目才能提交审核");
        }
        project.setStatus(ProjectStatus.PENDING_AUDIT.name());
        projectMapper.updateById(project);
    }

    public void withdrawProject(Long projectId, Long userId) {
        CrowdfundingProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new IllegalArgumentException("项目不存在");
        }
        if (!project.getCreatorId().equals(userId)) {
            throw new IllegalArgumentException("只能操作自己的项目");
        }
        if (!ProjectStatus.PENDING_AUDIT.name().equals(project.getStatus())) {
            throw new IllegalArgumentException("只有待审核状态的项目才能撤回");
        }
        project.setStatus(ProjectStatus.DRAFT.name());
        projectMapper.updateById(project);
    }

    public Page<CrowdfundingProject> pageMyProjects(Long userId, int pageNum, int pageSize) {
        LambdaQueryWrapper<CrowdfundingProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CrowdfundingProject::getCreatorId, userId)
                .orderByDesc(CrowdfundingProject::getCreatedAt);
        return projectMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    public Page<CrowdfundingProject> pagePendingAudit(int pageNum, int pageSize) {
        LambdaQueryWrapper<CrowdfundingProject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CrowdfundingProject::getStatus, ProjectStatus.PENDING_AUDIT.name())
                .orderByDesc(CrowdfundingProject::getCreatedAt);
        return projectMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    @Transactional
    public void auditProject(Long projectId, Long adminId, AuditRequest request) {
        CrowdfundingProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new IllegalArgumentException("项目不存在");
        }
        if (!ProjectStatus.PENDING_AUDIT.name().equals(project.getStatus())) {
            throw new IllegalArgumentException("项目状态不允许审核");
        }

        if ("APPROVED".equals(request.result())) {
            project.setStatus(ProjectStatus.FUNDING.name());
            project.setStartTime(LocalDateTime.now());
        } else if ("REJECTED".equals(request.result())) {
            project.setStatus(ProjectStatus.REJECTED.name());
            project.setRejectReason(request.reason());
        } else {
            throw new IllegalArgumentException("审核结果不正确");
        }
        projectMapper.updateById(project);

        ProjectAuditRecord record = new ProjectAuditRecord();
        record.setProjectId(projectId);
        record.setAdminId(adminId);
        record.setResult(request.result());
        record.setReason(request.reason());
        auditRecordMapper.insert(record);
    }

    public Page<CrowdfundingProject> pageAllProjects(int pageNum, int pageSize, String status, String keyword) {
        LambdaQueryWrapper<CrowdfundingProject> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isBlank()) {
            wrapper.eq(CrowdfundingProject::getStatus, status);
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(CrowdfundingProject::getTitle, keyword);
        }
        wrapper.orderByDesc(CrowdfundingProject::getCreatedAt);
        return projectMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    @Transactional
    public void updateProject(Long projectId, UpdateProjectRequest request) {
        CrowdfundingProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new IllegalArgumentException("项目不存在");
        }

        if (request.title() != null) project.setTitle(request.title());
        if (request.summary() != null) project.setSummary(request.summary());
        if (request.coverUrl() != null) project.setCoverUrl(request.coverUrl());
        if (request.detail() != null) project.setDetail(request.detail());
        if (request.categoryId() != null) project.setCategoryId(request.categoryId());
        if (request.targetAmount() != null) project.setTargetAmount(request.targetAmount());
        if (request.endTime() != null) project.setEndTime(request.endTime());
        if (request.status() != null) project.setStatus(request.status());
        projectMapper.updateById(project);

        // 更新回报档位：先删后插
        if (request.rewards() != null) {
            rewardMapper.delete(
                    new LambdaQueryWrapper<ProjectReward>().eq(ProjectReward::getProjectId, projectId)
            );
            for (UpdateProjectRequest.RewardItem item : request.rewards()) {
                ProjectReward reward = new ProjectReward();
                reward.setProjectId(projectId);
                reward.setTitle(item.title());
                reward.setDescription(item.description());
                reward.setAmount(item.amount());
                reward.setTotalQuantity(item.totalQuantity());
                reward.setRemainingQuantity(item.totalQuantity());
                reward.setDeliveryTime(item.deliveryTime());
                rewardMapper.insert(reward);
            }
        }
    }

    @Transactional
    public void deleteProject(Long projectId, Long userId) {
        CrowdfundingProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new IllegalArgumentException("项目不存在");
        }
        if (!project.getCreatorId().equals(userId)) {
            throw new IllegalArgumentException("只能删除自己的项目");
        }
        if (!ProjectStatus.DRAFT.name().equals(project.getStatus())) {
            throw new IllegalArgumentException("只有草稿状态的项目才能删除");
        }
        // 删除关联的回报档位
        rewardMapper.delete(
                new LambdaQueryWrapper<ProjectReward>().eq(ProjectReward::getProjectId, projectId)
        );
        // 删除关联的审核记录
        auditRecordMapper.delete(
                new LambdaQueryWrapper<ProjectAuditRecord>().eq(ProjectAuditRecord::getProjectId, projectId)
        );
        projectMapper.deleteById(projectId);
    }

    @Transactional
    public void adminDeleteProject(Long projectId) {
        CrowdfundingProject project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new IllegalArgumentException("项目不存在");
        }
        // 删除关联的回报档位
        rewardMapper.delete(
                new LambdaQueryWrapper<ProjectReward>().eq(ProjectReward::getProjectId, projectId)
        );
        // 删除关联的审核记录
        auditRecordMapper.delete(
                new LambdaQueryWrapper<ProjectAuditRecord>().eq(ProjectAuditRecord::getProjectId, projectId)
        );
        projectMapper.deleteById(projectId);
    }

    public List<ProjectCategory> listCategories() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<ProjectCategory>()
                        .eq(ProjectCategory::getStatus, "ACTIVE")
                        .orderByAsc(ProjectCategory::getSortOrder)
        );
    }
}
