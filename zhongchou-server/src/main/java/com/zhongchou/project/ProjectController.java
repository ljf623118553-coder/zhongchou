package com.zhongchou.project;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhongchou.common.ApiResponse;
import com.zhongchou.entity.CrowdfundingProject;
import com.zhongchou.project.dto.CreateProjectRequest;
import com.zhongchou.project.dto.ProjectDetailResponse;
import com.zhongchou.project.dto.UpdateProjectRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @GetMapping
    public ApiResponse<Page<CrowdfundingProject>> listProjects(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.success(projectService.pageProjects(pageNum, pageSize, categoryId, keyword));
    }

    @GetMapping("/{id}")
    public ApiResponse<ProjectDetailResponse> getProject(@PathVariable Long id) {
        return ApiResponse.success(projectService.getProjectDetail(id));
    }

    @GetMapping("/{id}/detail")
    public ApiResponse<ProjectDetailResponse> getMyProjectDetail(@PathVariable Long id) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        return ApiResponse.success(projectService.getProjectDetailForOwner(id, userId));
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> updateProject(@PathVariable Long id, @RequestBody UpdateProjectRequest request) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        projectService.updateMyProject(id, userId, request);
        return ApiResponse.success();
    }

    @PostMapping
    public ApiResponse<Long> createProject(@Valid @RequestBody CreateProjectRequest request) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        return ApiResponse.success(projectService.createProject(userId, request));
    }

    @GetMapping("/mine")
    public ApiResponse<Page<CrowdfundingProject>> myProjects(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        return ApiResponse.success(projectService.pageMyProjects(userId, pageNum, pageSize));
    }

    @PostMapping("/{id}/copy")
    public ApiResponse<Long> copyProject(@PathVariable Long id) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        return ApiResponse.success(projectService.copyProject(userId, id));
    }

    @PostMapping("/{id}/submit")
    public ApiResponse<Void> submitProject(@PathVariable Long id) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        projectService.submitForAudit(id, userId);
        return ApiResponse.success();
    }

    @PostMapping("/{id}/withdraw")
    public ApiResponse<Void> withdrawProject(@PathVariable Long id) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        projectService.withdrawProject(id, userId);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteProject(@PathVariable Long id) {
        long userId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        projectService.deleteProject(id, userId);
        return ApiResponse.success();
    }
}
