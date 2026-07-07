package com.miaopin.modules.resume.service.impl;

import com.miaopin.common.enums.CandidateInterviewStatusEnum;
import com.miaopin.common.enums.CandidateSourceEnum;
import com.miaopin.common.enums.PoolStatusEnum;
import com.miaopin.common.exception.BizException;
import com.miaopin.common.exception.ErrorCode;
import com.miaopin.modules.candidate.entity.CandidateEntity;
import com.miaopin.modules.candidate.repository.CandidateRepository;
import com.miaopin.modules.job.entity.JobEntity;
import com.miaopin.modules.job.repository.JobRepository;
import com.miaopin.modules.resume.dto.ResumeImportResp;
import com.miaopin.modules.resume.dto.ResumeUploadResp;
import com.miaopin.modules.resume.service.ResumeService;
import com.miaopin.modules.resume_file.entity.ResumeFileEntity;
import com.miaopin.modules.resume_file.repository.ResumeFileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class ResumeServiceImpl implements ResumeService {

    private static final long MAX_FILE_SIZE = 5L * 1024L * 1024L;
    private static final int MAX_FILES = 50;
    private static final Set<String> ALLOWED_TYPES = Set.of("pdf", "docx");

    private static final Path UPLOAD_DIR = Paths.get(
            System.getProperty("user.home"), ".miaopin", "upload"
    );

    private final CandidateRepository candidateRepository;
    private final JobRepository jobRepository;
    private final ResumeFileRepository resumeFileRepository;

    @Override
    @Transactional
    public ResumeImportResp importResumes(Long targetJobId, MultipartFile[] files) {
        if (targetJobId == null) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "targetJobId 不能为空");
        }
        if (files == null || files.length == 0) {
            throw new BizException(ErrorCode.MISSING_PARAMETER, "files 不能为空");
        }
        if (files.length > MAX_FILES) {
            throw new BizException(ErrorCode.BAD_REQUEST,
                    "单次最多上传 " + MAX_FILES + " 个文件，实际 " + files.length);
        }

        JobEntity job = jobRepository.findById(targetJobId)
                .filter(j -> !j.isDeleted())
                .orElseThrow(() -> new BizException(ErrorCode.NOT_FOUND,
                        "目标岗位不存在: id=" + targetJobId));

        try {
            Files.createDirectories(UPLOAD_DIR);
        } catch (IOException e) {
            throw new BizException(ErrorCode.INTERNAL_ERROR,
                    "无法创建上传目录: " + e.getMessage());
        }

        List<ResumeUploadResp> items = new ArrayList<>();
        int success = 0;
        int failed = 0;

        for (MultipartFile file : files) {
            String original = file.getOriginalFilename() == null ? "unknown" : file.getOriginalFilename();
            String ext = extractExt(original);

            if (!ALLOWED_TYPES.contains(ext.toLowerCase())) {
                items.add(new ResumeUploadResp(original, ext, file.getSize(),
                        null, false, "文件类型不支持（仅 pdf / docx）"));
                failed++;
                continue;
            }
            if (file.getSize() > MAX_FILE_SIZE) {
                items.add(new ResumeUploadResp(original, ext, file.getSize(),
                        null, false, "文件超过 5MB 上限"));
                failed++;
                continue;
            }
            if (file.isEmpty()) {
                items.add(new ResumeUploadResp(original, ext, 0L,
                        null, false, "文件为空"));
                failed++;
                continue;
            }

            try {
                String stored = saveToDisk(file, original, ext);
                String mockText = "Mock 解析文本：" + stripExt(original) +
                        "（" + job.getName() + " · " + LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE) + "）";

                CandidateEntity c = new CandidateEntity();
                c.setName(stripExt(original));
                c.setContact(null);
                c.setSource(CandidateSourceEnum.IMPORT);
                c.setTargetJobId(job.getId());
                c.setAppliedJobName(job.getName());
                c.setInterviewStatus(CandidateInterviewStatusEnum.TO_EVALUATE);
                c.setPoolStatus(PoolStatusEnum.NOT_IN_POOL);
                c.setResumeVersion(1);
                CandidateEntity savedC = candidateRepository.save(c);

                ResumeFileEntity rf = new ResumeFileEntity();
                rf.setCandidateId(savedC.getId());
                rf.setFileName(original);
                rf.setFilePath(stored);
                rf.setFileSize(file.getSize());
                rf.setFileType(ext.toLowerCase());
                rf.setParsedText(mockText);
                rf.setUploadTime(Instant.now());
                ResumeFileEntity savedR = resumeFileRepository.save(rf);

                savedC.setLatestResumeId(savedR.getId());
                candidateRepository.save(savedC);

                items.add(new ResumeUploadResp(original, ext, file.getSize(),
                        savedC.getId(), true, "ok"));
                success++;
            } catch (Exception ex) {
                log.warn("import resume failed: {} - {}", original, ex.getMessage());
                items.add(new ResumeUploadResp(original, ext, file.getSize(),
                        null, false, ex.getMessage()));
                failed++;
            }
        }

        return new ResumeImportResp(files.length, success, failed, items);
    }

    private String extractExt(String name) {
        int i = name.lastIndexOf('.');
        return i < 0 ? "" : name.substring(i + 1);
    }

    private String stripExt(String name) {
        int i = name.lastIndexOf('.');
        return i < 0 ? name : name.substring(0, i);
    }

    private String saveToDisk(MultipartFile file, String original, String ext) throws IOException {
        String ts = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
        String safe = original.replaceAll("[^a-zA-Z0-9._-]", "_");
        String fname = ts + "_" + safe;
        Path dest = UPLOAD_DIR.resolve(fname);
        Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);
        return dest.toAbsolutePath().toString();
    }
}
