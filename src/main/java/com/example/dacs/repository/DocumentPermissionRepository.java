package com.example.dacs.repository;

import com.example.dacs.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface DocumentPermissionRepository extends JpaRepository<DocumentPermission, Long> {
    Optional<DocumentPermission> findByDocumentIdAndUsername(Long documentId, String username);
    List<DocumentPermission> findByUsernameAndPermission(String username, Permission permission);
    List<DocumentPermission> findByDocumentId(Long documentId);
}
