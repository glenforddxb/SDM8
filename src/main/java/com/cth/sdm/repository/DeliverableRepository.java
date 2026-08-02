package com.cth.sdm.repository;

import com.cth.sdm.model.Deliverable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DeliverableRepository extends JpaRepository<Deliverable, Long> {
    List<Deliverable> findByPhaseOrderByDocIdAsc(String phase);
    Optional<Deliverable> findByDocId(String docId);
}
