package com.example.dacs.model;

import lombok.*;

import jakarta.persistence.*;

@Entity
@Table(name = "document_permissions",
       uniqueConstraints = @UniqueConstraint(columnNames = {"document_id", "username"}))
@Getter 
@Setter 
@NoArgsConstructor
public class DocumentPermission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;

    @Enumerated(EnumType.STRING)
    private Permission permission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id")
    private Document document;
}
