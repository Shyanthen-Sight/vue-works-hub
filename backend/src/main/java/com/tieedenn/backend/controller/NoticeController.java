package com.tieedenn.backend.controller;

import com.tieedenn.backend.common.PageBean;
import com.tieedenn.backend.common.Result;
import com.tieedenn.backend.dto.NoticeDTO;
import com.tieedenn.backend.dto.NoticePinDTO;
import com.tieedenn.backend.dto.NoticeQueryDTO;
import com.tieedenn.backend.security.RequireRole;
import com.tieedenn.backend.service.NoticeService;
import com.tieedenn.backend.vo.NoticeAttachmentVO;
import com.tieedenn.backend.vo.NoticeReaderVO;
import com.tieedenn.backend.vo.NoticeVO;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/notices")
public class NoticeController {
    private final NoticeService noticeService;

    public NoticeController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @GetMapping
    public Result<PageBean<NoticeVO>> list(NoticeQueryDTO q){
        return Result.success(noticeService.page(q));
    }

    @GetMapping("/unread-count")
    public Result<Integer> unreadCount(){
        return Result.success(noticeService.unreadCount());
    }

    @GetMapping("/{id}")
    public Result<NoticeVO> detail(@PathVariable Long id){
        return Result.success(noticeService.detail(id));
    }

    @RequireRole("admin")
    @PostMapping
    public Result<Long> create(@RequestBody NoticeDTO dto){
        return Result.success(noticeService.create(dto));
    }

    @RequireRole("admin")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody NoticeDTO dto){
        noticeService.update(id,dto);
        return Result.success();
    }

    @RequireRole("admin")
    @PutMapping("/{id}/pin")
    public Result<Void> pin(@PathVariable Long id, @RequestBody NoticePinDTO dto){
        noticeService.pin(id,dto);
        return Result.success();
    }

    @RequireRole("admin")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id){
        noticeService.delete(id);
        return Result.success();
    }

    @PostMapping("/{id}/confirm")
    public Result<Void> confirm(@PathVariable Long id){
        noticeService.confirm(id);
        return Result.success();
    }

    @RequireRole("admin")
    @GetMapping("/{id}/readers")
    public Result<PageBean<NoticeReaderVO>> readers(@PathVariable Long id, NoticeQueryDTO q, @RequestParam(required = false) Boolean confirmed){
        return Result.success(noticeService.readers(id,q,confirmed));
    }

    @RequireRole("admin")
    @PostMapping("/attachments")
    public Result<NoticeAttachmentVO> uploadAttachment(@RequestParam("file") MultipartFile file, @RequestParam("type") String type){
        return Result.success(noticeService.uploadAttachment(file,type));
    }
}
