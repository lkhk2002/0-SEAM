package com.seam.service;

import com.seam.entity.UserCondition;
import com.seam.exception.ApiException;
import com.seam.repository.UserConditionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Optional;

@Service
public class UserConditionService {

    private final UserConditionRepository repo;

    public UserConditionService(UserConditionRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public UserCondition upsert(UserCondition cond, String requesterUserId) {
        if (!requesterUserId.equals(cond.getUserId())) {
            throw new ApiException("본인의 정보만 수정할 수 있습니다.");
        }
        cond.setUpdatedAt(OffsetDateTime.now());
        return repo.save(cond);
    }

    @Transactional(readOnly = true)
    public Optional<UserCondition> findByUserId(String userId, String requesterUserId) {
        if (!requesterUserId.equals(userId)) {
            throw new ApiException("본인의 정보만 조회할 수 있습니다.");
        }
        return repo.findById(userId);
    }
}