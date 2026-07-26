package com.music.platform.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.music.platform.common.exception.BusinessException;
import com.music.platform.common.result.PageResult;
import com.music.platform.common.result.R;
import com.music.platform.common.utils.UserContext;
import com.music.platform.entity.*;
import com.music.platform.mapper.*;
import com.music.platform.service.AdminService;
import com.music.platform.service.MusicService;
import com.music.platform.service.ReportService;
import com.music.platform.service.UserService;
import com.music.platform.vo.MusicVO;
import com.music.platform.vo.StatsVO;
import com.music.platform.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final UserService userService;
    private final MusicService musicService;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final ReportMapper reportMapper;
    private final ReportService reportService;

    private void checkAdmin() {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "鏃犵鐞嗗憳鏉冮檺");
        }
    }

    @GetMapping("/stats")
    public R<StatsVO> getStats() {
        checkAdmin();
        return R.ok(adminService.getStats());
    }

    @GetMapping("/users")
    public R<PageResult<UserVO>> getUsers(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String keyword) {
        checkAdmin();
        return R.ok(userService.getUserList(pageNum, pageSize, keyword));
    }

    @PutMapping("/users/{id}/status")
    public R<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        checkAdmin();
        userService.updateUserStatus(id, status);
        return R.ok();
    }

    @GetMapping("/music/pending")
    public R<PageResult<MusicVO>> getPendingMusic(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        checkAdmin();
        return R.ok(musicService.getPendingMusic(pageNum, pageSize));
    }

    @PutMapping("/music/{id}/audit")
    public R<Void> auditMusic(@PathVariable Long id, @RequestParam Integer status) {
        checkAdmin();
        musicService.auditMusic(id, status);
        return R.ok();
    }

    @GetMapping("/reports")
    public R<PageResult<Report>> getReports(
            @RequestParam(required = false) Integer status,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        checkAdmin();
        return R.ok(reportService.getReports(status, pageNum, pageSize));
    }

    @PutMapping("/reports/{id}")
    public R<Void> handleReport(@PathVariable Long id, @RequestParam Integer status, @RequestParam(required = false) String remark) {
        checkAdmin();
        reportService.handleReport(id, UserContext.getCurrentUserId(), status, remark);
        return R.ok();
    }

    @GetMapping("/categories")
    public R<PageResult<Category>> getCategories(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "50") int pageSize) {
        checkAdmin();
        Page<Category> page = categoryMapper.selectPage(new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder));
        return R.ok(new PageResult<>(page.getTotal(), pageNum, pageSize, page.getRecords()));
    }

    @PostMapping("/categories")
    public R<Void> createCategory(@RequestBody Category category) {
        checkAdmin();
        categoryMapper.insert(category);
        return R.ok();
    }

    @PutMapping("/categories/{id}")
    public R<Void> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        checkAdmin();
        category.setId(id);
        categoryMapper.updateById(category);
        return R.ok();
    }

    @DeleteMapping("/categories/{id}")
    public R<Void> deleteCategory(@PathVariable Long id) {
        checkAdmin();
        categoryMapper.deleteById(id);
        return R.ok();
    }

    @GetMapping("/tags")
    public R<PageResult<Tag>> getTags(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "50") int pageSize) {
        checkAdmin();
        Page<Tag> page = tagMapper.selectPage(new Page<>(pageNum, pageSize), null);
        return R.ok(new PageResult<>(page.getTotal(), pageNum, pageSize, page.getRecords()));
    }

    @PostMapping("/tags")
    public R<Void> createTag(@RequestBody Tag tag) {
        checkAdmin();
        tagMapper.insert(tag);
        return R.ok();
    }

    @DeleteMapping("/tags/{id}")
    public R<Void> deleteTag(@PathVariable Long id) {
        checkAdmin();
        tagMapper.deleteById(id);
        return R.ok();
    }
}
