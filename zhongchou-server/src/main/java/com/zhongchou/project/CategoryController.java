package com.zhongchou.project;

import com.zhongchou.common.ApiResponse;
import com.zhongchou.entity.ProjectCategory;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final ProjectService projectService;

    @GetMapping
    public ApiResponse<List<ProjectCategory>> listCategories() {
        return ApiResponse.success(projectService.listCategories());
    }
}
