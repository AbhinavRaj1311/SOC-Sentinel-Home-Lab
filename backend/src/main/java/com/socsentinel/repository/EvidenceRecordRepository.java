package com.socsentinel.repository;

import com.socsentinel.entity.EvidenceRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EvidenceRecordRepository extends JpaRepository<EvidenceRecord, Long> {
    List<EvidenceRecord> findByAlertIdOrderByCollectedAtDesc(Long alertId);
    List<EvidenceRecord> findByIncidentIdOrderByCollectedAtDesc(Long incidentId);
}
