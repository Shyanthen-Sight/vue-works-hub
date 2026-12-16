package com.tieedenn.backend.controller;

import com.tieedenn.backend.common.Result;
import com.tieedenn.backend.dto.TagDTO;
import com.tieedenn.backend.security.RequireRole;
import com.tieedenn.backend.service.TagService;
import com.tieedenn.backend.vo.TagVO;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RequestMapping("/api/tags")
@RestController
public class TagController {
    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public Result<List<TagVO>> list() {
        return Result.success(tagService.list());
    }

    @PostMapping
    @RequireRole("admin")
    public Result<Integer> create(@RequestBody TagDTO dto) {
        return Result.success(tagService.create(dto));
    }

    @PutMapping("/{id}")
    @RequireRole("admin")
    public Result<Void> update(@PathVariable Integer id, @RequestBody TagDTO dto) {
        tagService.rename(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @RequireRole("admin")
    public Result<Void> delete(@PathVariable Integer id) {
        tagService.delete(id);
        return Result.success();
    }
}
