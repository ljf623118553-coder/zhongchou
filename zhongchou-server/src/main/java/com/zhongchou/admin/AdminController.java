package com.zhongchou.admin;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zhongchou.common.ApiResponse;
import com.zhongchou.entity.CrowdfundingProject;
import com.zhongchou.entity.SupportOrder;
import com.zhongchou.entity.SysUser;
import com.zhongchou.order.OrderService;
import com.zhongchou.project.ProjectService;
import com.zhongchou.project.dto.AuditRequest;
import com.zhongchou.project.dto.ProjectDetailResponse;
import com.zhongchou.project.dto.UpdateProjectRequest;
import com.zhongchou.user.UserService;
import com.zhongchou.user.dto.UpdateUserRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;
    private final ProjectService projectService;
    private final OrderService orderService;

    @GetMapping("/dashboard/overview")
    public ApiResponse<Map<String, Object>> overview() {
        return ApiResponse.success(adminService.getOverview());
    }

    @GetMapping("/users")
    public ApiResponse<Page<SysUser>> listUsers(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.success(userService.pageUsers(pageNum, pageSize, keyword));
    }

    @PutMapping("/users/{id}/status")
    public ApiResponse<Void> updateUserStatus(@PathVariable Long id, @RequestParam String status) {
        userService.updateUserStatus(id, status);
        return ApiResponse.success();
    }

    @PutMapping("/users/{id}")
    public ApiResponse<Void> updateUserInfo(@PathVariable Long id, @RequestBody UpdateUserRequest request) {
        userService.updateUserInfo(id, request);
        return ApiResponse.success();
    }

    @PutMapping("/users/{id}/reset-password")
    public ApiResponse<Void> resetPassword(@PathVariable Long id) {
        userService.resetUserPassword(id);
        return ApiResponse.success();
    }

    @GetMapping("/projects/pending")
    public ApiResponse<Page<CrowdfundingProject>> pendingProjects(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return ApiResponse.success(projectService.pagePendingAudit(pageNum, pageSize));
    }

    @GetMapping("/projects")
    public ApiResponse<Page<CrowdfundingProject>> allProjects(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        return ApiResponse.success(projectService.pageAllProjects(pageNum, pageSize, status, keyword));
    }

    @GetMapping("/projects/{id}")
    public ApiResponse<ProjectDetailResponse> getProjectDetail(@PathVariable Long id) {
        return ApiResponse.success(projectService.getProjectDetail(id));
    }

    @PutMapping("/projects/{id}")
    public ApiResponse<Void> updateProject(@PathVariable Long id, @RequestBody UpdateProjectRequest request) {
        projectService.updateProject(id, request);
        return ApiResponse.success();
    }

    @PostMapping("/projects/{id}/audit")
    public ApiResponse<Void> auditProject(@PathVariable Long id, @Valid @RequestBody AuditRequest request) {
        long adminId = cn.dev33.satoken.stp.StpUtil.getLoginIdAsLong();
        projectService.auditProject(id, adminId, request);
        return ApiResponse.success();
    }

    @DeleteMapping("/projects/{id}")
    public ApiResponse<Void> deleteProject(@PathVariable Long id) {
        projectService.adminDeleteProject(id);
        return ApiResponse.success();
    }

    @GetMapping("/orders")
    public ApiResponse<Page<SupportOrder>> listOrders(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String status) {
        return ApiResponse.success(orderService.pageAllOrders(pageNum, pageSize, status));
    }
}
