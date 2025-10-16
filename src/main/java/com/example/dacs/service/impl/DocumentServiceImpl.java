package com.example.dacs.service.impl;

import com.example.dacs.dto.*;
import com.example.dacs.exception.*;
import com.example.dacs.model.*;
import com.example.dacs.repository.*;
import com.example.dacs.service.DocumentService;
import com.example.dacs.util.DocumentMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentPermissionRepository permissionRepository;

    public DocumentServiceImpl(DocumentRepository documentRepository,
                               DocumentPermissionRepository permissionRepository) {
        this.documentRepository = documentRepository;
        this.permissionRepository = permissionRepository;
    }

    @Override
    @Transactional
    public DocumentDto createDocument(DocumentDto dto, String currentUser) {
        if (currentUser == null || !"admin".equals(currentUser)) {
            throw new UnauthorizedException("Only admin may create documents.");
        }
        Document entity = DocumentMapper.toEntity(dto);
        entity.setOwnerUsername(currentUser);
        Document saved = documentRepository.save(entity);
        return DocumentMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentDto> listAccessibleDocuments(String currentUser) {
        if (currentUser == null) throw new UnauthorizedException("Missing X-User header");
        List<Document> all = documentRepository.findAll();
        return all.stream()
                .filter(d -> hasAnyPermission(d, currentUser))
                .map(DocumentMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DocumentDto getDocument(Long id, String currentUser) {
        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Document not found: " + id));
        if (!hasPermission(doc, currentUser, Permission.READ)) {
            throw new UnauthorizedException("No READ permission for document: " + id);
        }
        return DocumentMapper.toDto(doc);
    }

    @Override
    @Transactional
    public void deleteDocument(Long id, String currentUser) {
        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Document not found: " + id));
        if (!hasPermission(doc, currentUser, Permission.DELETE)) {
            throw new UnauthorizedException("No DELETE permission for document: " + id);
        }
        documentRepository.delete(doc);
    }

    @Override
    @Transactional
    public void grantPermission(Long id, GrantRequest req, String currentUser) {
        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Document not found: " + id));

        boolean allowed = "admin".equals(currentUser) || hasPermission(doc, currentUser, Permission.WRITE);
        if (!allowed) throw new UnauthorizedException("You can't grant permissions on this document");

        Permission perm;
        try {
            perm = Permission.valueOf(req.getPermission().toUpperCase());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid permission: " + req.getPermission());
        }

        Optional<DocumentPermission> existing = permissionRepository.findByDocumentIdAndUsername(id, req.getUsername());
        DocumentPermission dp;
        if (existing.isPresent()) {
            dp = existing.get();
            dp.setPermission(perm);
        } else {
            dp = new DocumentPermission();
            dp.setUsername(req.getUsername());
            dp.setPermission(perm);
            dp.setDocument(doc);
            doc.getPermissions().add(dp);
        }
        documentRepository.save(doc);
    }

    @Override
    @Transactional(readOnly = true)
    public AccessCheckResponse accessCheck(AccessCheckRequest req, String currentUser) {
        if (currentUser == null) throw new UnauthorizedException("Missing X-User header");
        Permission needed;
        try {
            needed = Permission.valueOf(req.getPermission().toUpperCase());
        } catch (Exception e) {
            throw new IllegalArgumentException("Unknown permission: " + req.getPermission());
        }
        List<Long> allowed = new ArrayList<>();
        for (Long id : req.getDocumentIds()) {
            Optional<Document> docOpt = documentRepository.findById(id);
            if (docOpt.isEmpty()) continue;
            if (hasPermission(docOpt.get(), currentUser, needed)) allowed.add(id);
        }
        return new AccessCheckResponse(allowed);
    }

    private boolean hasAnyPermission(Document d, String user) {
        if ("admin".equals(user)) return true;
        if (d.getOwnerUsername() != null && d.getOwnerUsername().equals(user)) return true;
        return d.getPermissions().stream().anyMatch(p -> p.getUsername().equals(user));
    }

    private boolean hasPermission(Document d, String user, Permission required) {
        if ("admin".equals(user)) return true;
        if (d.getOwnerUsername() != null && d.getOwnerUsername().equals(user)) return true;
        return d.getPermissions().stream()
                .filter(p -> p.getUsername().equals(user))
                .anyMatch(p -> p.getPermission() == required);
    }
}
