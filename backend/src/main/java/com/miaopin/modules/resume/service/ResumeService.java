package com.miaopin.modules.resume.service;

import com.miaopin.modules.resume.dto.ResumeImportResp;
import org.springframework.web.multipart.MultipartFile;

public interface ResumeService {
    ResumeImportResp importResumes(Long targetJobId, MultipartFile[] files);
}
