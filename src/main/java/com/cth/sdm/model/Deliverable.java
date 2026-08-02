package com.cth.sdm.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "sdm_deliverables")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Deliverable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String phase;

    @Column(name = "doc_id", nullable = false, unique = true, length = 50)
    private String docId; // e.g., P001, P002

    @Column(name = "doc_title", nullable = false, length = 255)
    private String docTitle;

    @Column(name = "doc_description", length = 1000)
    private String docDescription;
}
