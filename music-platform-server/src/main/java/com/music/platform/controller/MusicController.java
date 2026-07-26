package com.music.platform.controller;

import com.music.platform.common.exception.BusinessException;
import com.music.platform.common.result.PageResult;
import com.music.platform.common.result.R;
import com.music.platform.common.utils.UserContext;
import com.music.platform.config.UploadConfig;
import com.music.platform.dto.MusicUploadDTO;
import com.music.platform.service.MusicService;
import com.music.platform.vo.MusicVO;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/music")
@RequiredArgsConstructor
public class MusicController {

    private final MusicService musicService;
    private final UploadConfig uploadConfig;

    @PostMapping
    public R<Long> uploadMusic(
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) MultipartFile cover,
            MusicUploadDTO dto) throws IOException {
        validateAudioFile(file);
        String fileUrl = saveToLocal(file, "music");
        String coverUrl = cover != null ? saveToLocal(cover, "covers") : null;
        return R.ok(musicService.uploadMusic(dto, fileUrl, coverUrl));
    }

    @GetMapping("/{id}")
    public R<MusicVO> getMusicDetail(@PathVariable Long id) {
        return R.ok(musicService.getMusicDetail(id));
    }

    @GetMapping
    public R<PageResult<MusicVO>> searchMusic(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String recommender,
            @RequestParam(defaultValue = "new") String sort,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        return R.ok(musicService.searchMusic(keyword, categoryId, tag, recommender, sort, pageNum, pageSize));
    }

    @PutMapping("/{id}")
    public R<Void> updateMusic(@PathVariable Long id, @RequestBody MusicUploadDTO dto) {
        musicService.updateMusic(id, dto);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> deleteMusic(@PathVariable Long id) {
        musicService.deleteMusic(id);
        return R.ok();
    }

    @PostMapping("/{id}/play")
    public R<Void> playMusic(@PathVariable Long id) {
        musicService.incrementPlayCount(id);
        return R.ok();
    }

    @GetMapping("/{id}/related")
    public R<List<MusicVO>> getRelatedMusic(@PathVariable Long id, @RequestParam(defaultValue = "10") int limit) {
        return R.ok(musicService.getRelatedMusic(id, limit));
    }

    private void validateAudioFile(MultipartFile file) {
        if (file.getSize() > uploadConfig.getAudioMaxSize()) {
            throw new BusinessException("Audio file must not exceed 50MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !uploadConfig.getAudioAllowedTypes().contains(contentType)) {
            throw new BusinessException("Unsupported audio format");
        }
    }

    private String saveToLocal(MultipartFile file, String folder) throws IOException {
        String basePath = uploadConfig.getLocalStoragePath();
        Path dirPath = Paths.get(basePath, folder);
        if (!Files.exists(dirPath)) {
            Files.createDirectories(dirPath);
        }
        String originalFilename = file.getOriginalFilename();
        String ext = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf(".")) : "";
        String fileName = System.currentTimeMillis() + "_" + UserContext.getCurrentUserId() + ext;
        Path filePath = dirPath.resolve(fileName);
        file.transferTo(filePath.toFile());
        return "/api/uploads/" + folder + "/" + fileName;
    }
}
