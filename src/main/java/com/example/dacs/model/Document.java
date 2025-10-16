package com.example.dacs.model;

import lombok.*;
import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "documents")
@Getter 
@Setter 
@NoArgsConstructor
public class Document {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Lob
    private String content;

    private String fileType;

    private String ownerUsername;

    @OneToMany(mappedBy = "document", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<DocumentPermission> permissions = new HashSet<>();

    public void addPermission(DocumentPermission dp) {
        dp.setDocument(this);
        permissions.add(dp);
    }

    public void removePermission(DocumentPermission dp) {
        permissions.remove(dp);
        dp.setDocument(null);
    }
}
