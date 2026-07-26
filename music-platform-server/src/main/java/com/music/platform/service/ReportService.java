package com.music.platform.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.music.platform.common.result.PageResult;
import com.music.platform.dto.ReportDTO;
import com.music.platform.entity.Report;

public interface ReportService extends IService<Report> {
    void submitReport(Long userId, ReportDTO dto);
    PageResult<Report> getReports(Integer status, int pageNum, int pageSize);
    void handleReport(Long reportId, Long handlerId, Integer status, String remark);
}
