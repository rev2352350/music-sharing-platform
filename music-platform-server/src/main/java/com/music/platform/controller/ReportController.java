package com.music.platform.controller;

import com.music.platform.common.result.R;
import com.music.platform.common.utils.UserContext;
import com.music.platform.dto.ReportDTO;
import com.music.platform.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @PostMapping
    public R<Void> submitReport(@RequestBody ReportDTO dto) {
        reportService.submitReport(UserContext.getCurrentUserId(), dto);
        return R.ok();
    }
}
