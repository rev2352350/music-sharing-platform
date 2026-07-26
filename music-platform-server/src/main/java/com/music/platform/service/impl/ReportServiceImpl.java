package com.music.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.music.platform.common.exception.BusinessException;
import com.music.platform.common.result.PageResult;
import com.music.platform.dto.ReportDTO;
import com.music.platform.entity.Report;
import com.music.platform.mapper.ReportMapper;
import com.music.platform.service.ReportService;
import org.springframework.stereotype.Service;

@Service
public class ReportServiceImpl extends ServiceImpl<ReportMapper, Report> implements ReportService {

    @Override
    public void submitReport(Long userId, ReportDTO dto) {
        Report r = new Report();
        r.setReporterId(userId);
        r.setTargetId(dto.getTargetId());
        r.setTargetType(dto.getTargetType());
        r.setReason(dto.getReason());
        r.setDescription(dto.getDescription());
        r.setStatus(0);
        save(r);
    }

    @Override
    public PageResult<Report> getReports(Integer status, int pageNum, int pageSize) {
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(Report::getStatus, status);
        wrapper.orderByDesc(Report::getCreatedAt);
        Page<Report> page = page(new Page<>(pageNum, pageSize), wrapper);
        return new PageResult<>(page.getTotal(), pageNum, pageSize, page.getRecords());
    }

    @Override
    public void handleReport(Long reportId, Long handlerId, Integer status, String remark) {
        Report r = getById(reportId);
        if (r == null) throw new BusinessException("Report record not found");
        r.setStatus(status);
        r.setHandlerId(handlerId);
        r.setHandleRemark(remark);
        updateById(r);
    }
}
