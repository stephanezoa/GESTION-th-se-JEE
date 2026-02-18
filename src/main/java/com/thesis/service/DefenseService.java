package com.thesis.service;

import com.thesis.entity.DefenseSession;
import com.thesis.entity.Notification;
import com.thesis.entity.Thesis;
import com.thesis.entity.User;
import com.thesis.repository.DefenseRepository;
import com.thesis.repository.ThesisRepository;
import com.thesis.repository.UserRepository;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Stateless
public class DefenseService {

    @Inject
    private DefenseRepository defenseRepository;

    @Inject
    private ThesisRepository thesisRepository;

    @Inject
    private UserRepository userRepository;

    @Inject
    private NotificationService notificationService;

    public DefenseSession schedule(Long thesisId, LocalDate date, LocalTime heureDebut,
            LocalTime heureFin, String salle, List<Long> juryIds) {

        Thesis thesis = thesisRepository.findById(thesisId)
                .orElseThrow(() -> new IllegalArgumentException("Thèse introuvable"));

        if (thesis.getDefenseSession() != null) {
            throw new IllegalArgumentException("Une soutenance est déjà planifiée pour cette thèse");
        }

        DefenseSession session = new DefenseSession();
        session.setThesis(thesis);
        session.setDateDefense(date);
        session.setHeureDebut(heureDebut);
        session.setHeureFin(heureFin);
        session.setSalle(salle);
        session.setStatus(DefenseSession.Status.PLANNED);

        // Ajouter les membres du jury
        if (juryIds != null) {
            for (Long juryId : juryIds) {
                userRepository.findById(juryId).ifPresent(session.getJuryMembers()::add);
            }
        }

        DefenseSession saved = defenseRepository.save(session);

        // Notifier l'étudiant
        notificationService.notifyUser(thesis.getStudent(),
                "Votre soutenance est planifiée le " + date + " à " + heureDebut + " en salle " + salle,
                Notification.Type.SUCCESS);

        // Notifier le directeur
        if (thesis.getDirector() != null) {
            notificationService.notifyUser(thesis.getDirector(),
                    "Soutenance planifiée pour : " + thesis.getTitre() + " le " + date,
                    Notification.Type.INFO);
        }

        return saved;
    }

    public DefenseSession update(Long sessionId, LocalDate date, LocalTime heureDebut,
            LocalTime heureFin, String salle, DefenseSession.Status status, String remarques) {

        DefenseSession session = defenseRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session introuvable"));

        if (date != null)
            session.setDateDefense(date);
        if (heureDebut != null)
            session.setHeureDebut(heureDebut);
        if (heureFin != null)
            session.setHeureFin(heureFin);
        if (salle != null)
            session.setSalle(salle);
        if (status != null)
            session.setStatus(status);
        if (remarques != null)
            session.setRemarques(remarques);

        return defenseRepository.save(session);
    }

    public List<DefenseSession> getAll() {
        return defenseRepository.findAll();
    }

    public List<DefenseSession> getUpcoming() {
        return defenseRepository.findUpcoming();
    }

    public DefenseSession getById(Long id) {
        return defenseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Session introuvable"));
    }

    public void delete(Long id) {
        defenseRepository.delete(id);
    }
}
