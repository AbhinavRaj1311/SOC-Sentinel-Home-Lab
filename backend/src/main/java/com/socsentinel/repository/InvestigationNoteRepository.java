package com.socsentinel.repository;

import com.socsentinel.entity.InvestigationNote;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InvestigationNoteRepository extends JpaRepository<InvestigationNote, Long> {
    List<InvestigationNote> findByAlertIdOrderByCreatedAtAsc(Long alertId);
    List<InvestigationNote> findByIncidentIdOrderByCreatedAtAsc(Long incidentId);
}
