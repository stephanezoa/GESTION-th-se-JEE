package com.thesis.service;

import com.thesis.entity.PlagiarismReport;
import com.thesis.entity.Thesis;
import com.thesis.repository.ThesisRepository;
import jakarta.ejb.Asynchronous;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;

import java.io.File;
import java.time.LocalDateTime;
import java.util.*;

@Stateless
public class PlagiarismService {

    @PersistenceContext(unitName = "thesisPU")
    private EntityManager em;

    @Inject
    private ThesisRepository thesisRepository;

    @Asynchronous
    public void checkPlagiarism(Long thesisId) {
        Thesis thesis = thesisRepository.findById(thesisId)
                .orElseThrow(() -> new IllegalArgumentException("Thèse introuvable"));

        // Créer ou mettre à jour le rapport
        PlagiarismReport report = thesis.getPlagiarismReport();
        if (report == null) {
            report = new PlagiarismReport();
            report.setThesis(thesis);
        }
        report.setStatus(PlagiarismReport.Status.IN_PROGRESS);
        em.merge(report);

        try {
            String text = extractText(thesis.getFilePath());
            if (text == null || text.isBlank()) {
                report.setStatus(PlagiarismReport.Status.FAILED);
                report.setDetails("Impossible d'extraire le texte du fichier.");
                em.merge(report);
                return;
            }

            // Calculer le score de similarité avec les autres thèses
            List<Thesis> otherTheses = thesisRepository.findAll();
            double maxSimilarity = 0.0;
            StringBuilder details = new StringBuilder();
            int totalWords = countWords(text);

            for (Thesis other : otherTheses) {
                if (other.getId().equals(thesisId) || other.getFilePath() == null)
                    continue;

                String otherText = extractText(other.getFilePath());
                if (otherText == null)
                    continue;

                double similarity = computeSimHashSimilarity(text, otherText);
                if (similarity > 0.1) {
                    details.append(String.format("Similarité avec \"%s\" (ID:%d): %.1f%%\n",
                            other.getTitre(), other.getId(), similarity * 100));
                    if (similarity > maxSimilarity) {
                        maxSimilarity = similarity;
                    }
                }
            }

            report.setSimilarityScore(maxSimilarity * 100);
            report.setTotalWords(totalWords);
            report.setMatchedWords((int) (totalWords * maxSimilarity));
            report.setDetails(details.length() > 0 ? details.toString() : "Aucune similarité significative détectée.");
            report.setStatus(PlagiarismReport.Status.COMPLETED);
            report.setCheckedAt(LocalDateTime.now());

        } catch (Exception e) {
            report.setStatus(PlagiarismReport.Status.FAILED);
            report.setDetails("Erreur lors de la vérification : " + e.getMessage());
        }

        em.merge(report);
    }

    private String extractText(String filePath) {
        if (filePath == null)
            return null;
        File file = new File(filePath);
        if (!file.exists())
            return null;

        try {
            if (filePath.toLowerCase().endsWith(".pdf")) {
                try (PDDocument doc = Loader.loadPDF(file)) {
                    PDFTextStripper stripper = new PDFTextStripper();
                    return stripper.getText(doc);
                }
            } else {
                return new String(java.nio.file.Files.readAllBytes(file.toPath()));
            }
        } catch (Exception e) {
            return null;
        }
    }

    private int countWords(String text) {
        if (text == null || text.isBlank())
            return 0;
        return text.trim().split("\\s+").length;
    }

    /**
     * Calcule la similarité entre deux textes via SimHash (Jaccard sur les
     * n-grammes)
     */
    private double computeSimHashSimilarity(String text1, String text2) {
        Set<String> ngrams1 = getNgrams(text1.toLowerCase(), 3);
        Set<String> ngrams2 = getNgrams(text2.toLowerCase(), 3);

        if (ngrams1.isEmpty() || ngrams2.isEmpty())
            return 0.0;

        Set<String> intersection = new HashSet<>(ngrams1);
        intersection.retainAll(ngrams2);

        Set<String> union = new HashSet<>(ngrams1);
        union.addAll(ngrams2);

        return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
    }

    private Set<String> getNgrams(String text, int n) {
        Set<String> ngrams = new HashSet<>();
        String[] words = text.split("\\s+");
        for (int i = 0; i <= words.length - n; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = i; j < i + n; j++) {
                sb.append(words[j]).append(" ");
            }
            ngrams.add(sb.toString().trim());
        }
        return ngrams;
    }

    public PlagiarismReport getReport(Long thesisId) {
        Thesis thesis = thesisRepository.findById(thesisId)
                .orElseThrow(() -> new IllegalArgumentException("Thèse introuvable"));
        return thesis.getPlagiarismReport();
    }
}
