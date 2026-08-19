package com.seam.service;

import com.seam.entity.GuideContent;
import com.seam.repository.GuideContentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GuideContentService {

    private final GuideContentRepository repo;

    public GuideContentService(GuideContentRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<GuideContent> listByType(String type) {
        if (type == null || type.isBlank()) {
            return repo.findAll();
        }
        return repo.findByContentType(type);
    }
}