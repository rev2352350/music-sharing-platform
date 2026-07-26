package com.music.platform.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.music.platform.entity.Category;
import com.music.platform.entity.Tag;
import com.music.platform.mapper.CategoryMapper;
import com.music.platform.mapper.TagMapper;
import com.music.platform.common.result.R;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping
@RequiredArgsConstructor
public class CommonController {

    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;

    @GetMapping("/categories")
    public R<List<Category>> getCategories() {
        return R.ok(categoryMapper.selectList(new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder)));
    }

    @GetMapping("/tags")
    public R<List<Tag>> getTags() {
        return R.ok(tagMapper.selectList(null));
    }
}
