package com.thesis.service;

import com.thesis.entity.Notification;
import com.thesis.entity.Thesis;
import com.thesis.entity.ThesisDeposit;
import com.thesis.entity.User;
import com.thesis.entity.DirectorAssignment;
import com.thesis.repository.DirectorAssignmentRepository;
import com.thesis.repository.ThesisDepositRepository;
import com.thesis.repository.ThesisRepository;
import com.thesis.repository.UserRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Stateless
public class ThesisService {

    private static final String UPLOAD_DIR = System.getProperty("user.home") + "/thesis-uploads/";

    @Inject
    private ThesisRepository thesisRepository;

    @Inject
    private UserRepository userRepository;

    @Inject
    private NotificationService notificationService;

    @Inject
    private ThesisDepositRepository thesisDepositRepository;

    @Inject
    private DirectorAssignmentRepository directorAssignmentRepository;

    public Thesis deposit(Long studentId, String titre, String resume, String motsCles,
            String domaine, Integer annee, InputStream fileStream, String fileName) throws IOException {

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Étudiant introuvable"));

        // Sauvegarder le fichier
        String savedFileName = null;
        String filePath = null;
        if (fileStream != null && fileName != null) {
            Files.createDirectories(Paths.get(UPLOAD_DIR));
            String uniqueName = UUID.randomUUID() + "_" + fileName;
            Path dest = Paths.get(UPLOAD_DIR + uniqueName);
            Files.copy(fileStream, dest, StandardCopyOption.REPLACE_EXISTING);
            savedFileName = fileName;
            filePath = dest.toString();
        }

        Thesis thesis = new Thesis();
        thesis.setTitre(titre);
        thesis.setResume(resume);
        thesis.setMotsCles(motsCles);
        thesis.setDomaine(domaine);
        thesis.setAnnee(annee != null ? annee : LocalDateTime.now().getYear());
        thesis.setStudent(student);
        thesis.setStatus(Thesis.Status.SUBMITTED);
        thesis.setSubmittedAt(LocalDateTime.now());
        thesis.setFileName(savedFileName);
        thesis.setFilePath(filePath);

        Thesis saved = thesisRepository.save(thesis);

        ThesisDeposit deposit = new ThesisDeposit();
        deposit.setThesis(saved);
        deposit.setStudent(student);
        deposit.setFileName(savedFileName);
        deposit.setFilePath(filePath);
        deposit.setStatus(ThesisDeposit.Status.SUBMITTED);
        thesisDepositRepository.save(deposit);

        // Notifier les admins
        notificationService.notifyAdmins(
                "Nouvelle thèse soumise : " + titre + " par " + student.getNom() + " " + student.getPrenom(),
                Notification.Type.INFO);

        return saved;
    }

    public Thesis updateStatus(Long thesisId, Thesis.Status newStatus, String feedback, Long directorId) {
        Thesis thesis = thesisRepository.findById(thesisId)
                .orElseThrow(() -> new IllegalArgumentException("Thèse introuvable"));

        thesis.setStatus(newStatus);
        thesis.setUpdatedAt(LocalDateTime.now());

        if (feedback != null && !feedback.isBlank()) {
            thesis.setDirectorFeedback(feedback);
        }

        if (directorId != null && thesis.getDirector() == null) {
            userRepository.findById(directorId).ifPresent(thesis::setDirector);
        }

        Thesis updated = thesisRepository.save(thesis);

        // Notifier l'étudiant
        String msg = switch (newStatus) {
            case APPROVED -> "Votre thèse \"" + thesis.getTitre() + "\" a été approuvée !";
            case REJECTED ->
                "Votre thèse \"" + thesis.getTitre() + "\" a été rejetée. " + (feedback != null ? feedback : "");
            case UNDER_REVIEW -> "Votre thèse \"" + thesis.getTitre() + "\" est en cours de révision.";
            case ARCHIVED -> "Votre thèse \"" + thesis.getTitre() + "\" a été archivée.";
            default -> "Statut de votre thèse mis à jour : " + newStatus;
        };

        notificationService.notifyUser(thesis.getStudent(), msg, Notification.Type.INFO);

        return updated;
    }

    public Thesis assignDirector(Long thesisId, Long directorId) {
        Thesis thesis = thesisRepository.findById(thesisId)
                .orElseThrow(() -> new IllegalArgumentException("Thèse introuvable"));
        User director = userRepository.findById(directorId)
                .orElseThrow(() -> new IllegalArgumentException("Directeur introuvable"));

        thesis.setDirector(director);
        thesis.setStatus(Thesis.Status.UNDER_REVIEW);
        thesis.setUpdatedAt(LocalDateTime.now());

        Thesis updated = thesisRepository.save(thesis);

        DirectorAssignment assignment = directorAssignmentRepository.findActiveByThesisId(thesisId)
                .orElseGet(DirectorAssignment::new);
        assignment.setThesis(updated);
        assignment.setDirector(director);
        assignment.setStatus(DirectorAssignment.Status.ACTIVE);
        directorAssignmentRepository.save(assignment);

        notificationService.notifyUser(director,
                "Vous avez été assigné comme directeur de la thèse : " + thesis.getTitre(),
                Notification.Type.INFO);

        return updated;
    }

    public List<Thesis> getByStudent(Long studentId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Étudiant introuvable"));
        return thesisRepository.findByStudent(student);
    }

    public List<Thesis> getByDirector(Long directorId) {
        User director = userRepository.findById(directorId)
                .orElseThrow(() -> new IllegalArgumentException("Directeur introuvable"));
        return thesisRepository.findByDirector(director);
    }

    public List<Thesis> getAll() {
        return thesisRepository.findAll();
    }

    public Thesis getById(Long id) {
        return thesisRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Thèse introuvable"));
    }

    public List<Thesis> search(String keyword) {
        return thesisRepository.search(keyword);
    }

    public List<Thesis> getArchived() {
        return thesisRepository.findArchived();
    }

    public File getFile(Long thesisId) {
        Thesis thesis = getById(thesisId);
        if (thesis.getFilePath() == null) {
            throw new IllegalArgumentException("Aucun fichier associé à cette thèse");
        }
        File file = new File(thesis.getFilePath());
        if (!file.exists()) {
            throw new IllegalArgumentException("Fichier introuvable sur le serveur");
        }
        return file;
    }
}
