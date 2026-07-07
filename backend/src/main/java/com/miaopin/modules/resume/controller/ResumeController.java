package com.miaopin.modules.resume.controller;

import com.miaopin.common.api.R;
import com.miaopin.modules.resume.dto.ResumeImportResp;
import com.miaopin.modules.resume.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "Resume", description = "简历导入（Mock）")
@RestController
@RequestMapping("/api/v1/resumes")
@RequiredArgsConstructor
public class ResumeController {

    private final ResumeService resumeService;

    @Operation(summary = "批量导入简历（PDF/DOCX，5MB×50 上限）")
    @PostMapping("/import")
    public R<ResumeImportResp> importResumes(
            @RequestParam Long targetJobId,
            @RequestParam("files") MultipartFile[] files) {
        return R.ok("imported", resumeService.importResumes(targetJobId, files));
    }
}
