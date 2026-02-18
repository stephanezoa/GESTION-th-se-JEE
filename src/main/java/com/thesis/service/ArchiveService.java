package com.thesis.service;

import com.thesis.entity.Thesis;
import com.thesis.repository.ThesisRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;

import java.io.File;
import java.util.List;

@Stateless
public class ArchiveService {

    @Inject
    private ThesisRepository thesisRepository;

    @Inject
    private ThesisService thesisService;

    public List<Thesis> browse() {
        return thesisRepository.findArchived();
    }

    public List<Thesis> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return browse();
        }
        return thesisRepository.search(keyword).stream()
                .filter(t -> t.getStatus() == Thesis.Status.ARCHIVED || t.getStatus() == Thesis.Status.APPROVED)
                .toList();
    }

    public File download(Long thesisId) {
        return thesisService.getFile(thesisId);
    }
}
