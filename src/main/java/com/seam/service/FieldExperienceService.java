package com.seam.service;

import com.seam.entity.FieldExperience;
import com.seam.exception.ApiException;
import com.seam.repository.FieldExperienceRepository;
import com.seam.util.PiiUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class FieldExperienceService {

    private final FieldExperienceRepository repo;

    public FieldExperienceService(FieldExperienceRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public FieldExperience submit(FieldExperience exp) {
        if (repo.existsByBranchIdAndAuthorIdAndVisitDate(exp.getBranchId(), exp.getAuthorId(), exp.getVisitDate())) {
            throw new ApiException("동일한 지점, 작성자, 방문 일자의 신청 건이 이미 존재합니다.");
        }

        if (PiiUtils.containsPii(exp.getRequiredDocs()) || PiiUtils.containsPii(exp.getVisitResult())) {
            throw new ApiException("제출 내용에 포함 금지된 개인정보(PII)가 포함되어 있습니다.");
        }

        exp.setCreatedAt(OffsetDateTime.now());
        exp.setModerationStatus(FieldExperience.Moderation.PENDING);
        return repo.save(exp);
    }

    @Transactional(readOnly = true)
    public List<FieldExperience> listApprovedByBranch(String branchId) {
        return repo.findByBranchIdAndModerationStatus(branchId, FieldExperience.Moderation.APPROVED);
    }

    @Transactional
    public FieldExperience moderate(Long experienceId, FieldExperience.Moderation moderation, String failReason) {
        FieldExperience e = repo.findById(experienceId)
                .orElseThrow(() -> new ApiException("해당 현장 체험 정보를 찾을 수 없습니다."));

        e.setModerationStatus(moderation);
        e.setFailReason(failReason);
        return repo.save(e);
    }
}