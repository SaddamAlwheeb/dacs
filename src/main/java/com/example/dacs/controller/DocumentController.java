package com.example.dacs.controller;

import com.example.dacs.dto.*;
import com.example.dacs.service.DocumentService;
import com.example.dacs.util.UserContext;
import org.springframework.http.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.*;

@RestController
@RequestMapping("/documents")
@Validated
public class DocumentController {

    private final DocumentService service;

    public DocumentController(DocumentService service) {
        this.service = service;
    }

    private String currentUser() {
        String u = UserContext.getCurrentUser();
        if (u == null || u.isBlank()) {
            throw new IllegalArgumentException("Missing X-User header");
        }
        return u;
    }

    
    @PostMapping
    public ResponseEntity<DocumentDto> create(@Valid @RequestBody DocumentDto dto) {
        String user = currentUser();
        DocumentDto created = service.createDocument(dto, user);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<DocumentDto>> list() {
        String user = currentUser();
        return ResponseEntity.ok(service.listAccessibleDocuments(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentDto> get(@PathVariable Long id) {
        String user = currentUser();
        return ResponseEntity.ok(service.getDocument(id, user));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        String user = currentUser();
        service.deleteDocument(id, user);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/grant")
    public ResponseEntity<Void> grant(@PathVariable Long id, @Valid @RequestBody GrantRequest req) {
        String user = currentUser();
        service.grantPermission(id, req, user);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/access-check")
    public ResponseEntity<AccessCheckResponse> accessCheck(@Valid @RequestBody AccessCheckRequest req) {
        String user = currentUser();
        AccessCheckResponse resp = service.accessCheck(req, user);
        return ResponseEntity.ok(resp);
    }
}
