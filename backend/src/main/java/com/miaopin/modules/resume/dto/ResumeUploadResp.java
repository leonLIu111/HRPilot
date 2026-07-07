package com.miaopin.modules.resume.dto;

public record ResumeUploadResp(
        String fileName,
        String fileType,
        Long fileSize,
        Long candidateId,
        boolean ok,
        String message
) {}
