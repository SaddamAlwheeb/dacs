package com.example.dacs.service;

import com.example.dacs.dto.*;

import java.util.*;

public interface DocumentService {

    DocumentDto createDocument(DocumentDto dto, String currentUser);

    List<DocumentDto> listAccessibleDocuments(String currentUser);
    
    DocumentDto getDocument(Long id, String currentUser);

    void deleteDocument(Long id, String currentUser);

    void grantPermission(Long id, GrantRequest req, String currentUser);
    
    AccessCheckResponse accessCheck(AccessCheckRequest req, String currentUser);
}
