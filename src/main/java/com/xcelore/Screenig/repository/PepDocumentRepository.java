package com.xcelore.Screenig.repository;

import com.xcelore.Screenig.document.PepDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PepDocumentRepository extends JpaRepository<PepDocument, String> {
}