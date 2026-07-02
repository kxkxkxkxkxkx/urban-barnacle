package com.health.community.controller;

import com.health.common.dto.PageResult;
import com.health.common.dto.Result;
import com.health.common.entity.Community;
import com.health.common.entity.HealthArticle;
import com.health.community.service.CommunityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "社区管理", description = "社区信息/健康科普/公告接口")
@RestController
@RequestMapping("/community")
public class CommunityController {

    private final CommunityService communityService;

    public CommunityController(CommunityService communityService) {
        this.communityService = communityService;
    }

    // === 社区信息管理 ===
    @Operation(summary = "分页查询社区列表")
    @GetMapping
    public Result<PageResult<Community>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String name) {
        return Result.ok(communityService.page(current, size, name));
    }

    @Operation(summary = "根据ID查询社区")
    @GetMapping("/{id}")
    public Result<Community> detail(@PathVariable Long id) {
        return Result.ok(communityService.getById(id));
    }

    @Operation(summary = "新增社区")
    @PostMapping
    public Result<Community> add(@RequestBody Community community) {
        return Result.ok(communityService.add(community));
    }

    @Operation(summary = "更新社区信息")
    @PutMapping("/{id}")
    public Result<Community> update(@PathVariable Long id, @RequestBody Community community) {
        community.setId(id);
        return Result.ok(communityService.update(community));
    }

    @Operation(summary = "删除社区")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        communityService.delete(id);
        return Result.ok();
    }

    // === 健康科普文章 ===
    @Operation(summary = "分页查询健康文章")
    @GetMapping("/article")
    public Result<PageResult<HealthArticle>> articleList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String category) {
        return Result.ok(communityService.articlePage(current, size, category));
    }

    @Operation(summary = "根据ID查询文章")
    @GetMapping("/article/{id}")
    public Result<HealthArticle> articleDetail(@PathVariable Long id) {
        return Result.ok(communityService.articleGetById(id));
    }

    @Operation(summary = "发布健康文章")
    @PostMapping("/article")
    public Result<HealthArticle> articleAdd(@RequestBody HealthArticle article) {
        return Result.ok(communityService.articleAdd(article));
    }

    @Operation(summary = "更新文章")
    @PutMapping("/article/{id}")
    public Result<HealthArticle> articleUpdate(@PathVariable Long id, @RequestBody HealthArticle article) {
        article.setId(id);
        return Result.ok(communityService.articleUpdate(article));
    }

    @Operation(summary = "删除文章")
    @DeleteMapping("/article/{id}")
    public Result<Void> articleDelete(@PathVariable Long id) {
        communityService.articleDelete(id);
        return Result.ok();
    }

    // === 系统公告 ===
    @Operation(summary = "获取系统公告列表")
    @GetMapping("/notice")
    public Result<List<HealthArticle>> noticeList() {
        return Result.ok(communityService.noticeList());
    }
}
