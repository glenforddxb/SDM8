package com.cth.sdm.repository;

import com.cth.sdm.model.Submission;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findByAppCodeOrderBySubmittedAtDesc(String appCode);
    List<Submission> findByStatusOrderBySubmittedAtDesc(String status);
    List<Submission> findByDocIdAndStatusOrderBySubmittedAtDesc(String docId, String status);
    List<Submission> findAllByOrderBySubmittedAtDesc();
}
