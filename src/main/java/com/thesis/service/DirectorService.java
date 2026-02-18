package com.thesis.service;

import com.thesis.entity.Thesis;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;

import java.util.List;

@Stateless
public class DirectorService {

    @Inject
    private ThesisService thesisService;

    public Thesis assignDirector(Long thesisId, Long directorId) {
        return thesisService.assignDirector(thesisId, directorId);
    }

    public Thesis submitFeedback(Long thesisId, Thesis.Status status, String feedback, Long directorId) {
        return thesisService.updateStatus(thesisId, status, feedback, directorId);
    }

    public List<Thesis> getAssignments(Long directorId) {
        return thesisService.getByDirector(directorId);
    }
}
