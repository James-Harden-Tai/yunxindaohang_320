package com.redbook.controller;

import com.redbook.dto.ApiResponse;
import com.redbook.dto.ReportRequest;
import com.redbook.entity.Report;
import com.redbook.repository.ReportRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/report")
public class ReportController {
    
    @Autowired
    private ReportRepository reportRepository;
    
    @PostMapping
    public ApiResponse<String> report(HttpServletRequest request, @RequestBody ReportRequest reportRequest) {
        Long userId = (Long) request.getAttribute("currentUserId");
        if (userId == null) {
            return ApiResponse.error(401, "请先登录");
        }
        
        if (reportRepository.existsByUserIdAndTargetTypeAndTargetId(userId, reportRequest.getTargetType(), reportRequest.getTargetId())) {
            return ApiResponse.error("您已举报过该内容");
        }
        
        Report report = new Report();
        report.setUserId(userId);
        report.setTargetType(reportRequest.getTargetType());
        report.setTargetId(reportRequest.getTargetId());
        report.setReason(reportRequest.getReason());
        reportRepository.save(report);
        
        return ApiResponse.success("举报成功，我们会尽快处理");
    }
}
