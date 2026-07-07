package com.miaopin.modules.resume.dto;

import java.util.List;

public record ResumeImportResp(
        int total,
        int success,
        int failed,
        List<ResumeUploadResp> items
) {}
