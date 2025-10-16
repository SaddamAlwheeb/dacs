package com.example.dacs.util;

import com.example.dacs.dto.*;
import com.example.dacs.model.*;

import java.util.*;
import java.util.stream.Collectors;

public final class DocumentMapper {

    private DocumentMapper(){}

    public static DocumentDto toDto(Document doc) {
        if (doc == null) return null;
        DocumentDto dto = new DocumentDto();
        dto.setId(doc.getId());
        dto.setName(doc.getName());
        dto.setContent(doc.getContent());
        dto.setFileType(doc.getFileType());
        dto.setAccessibleUsers(doc.getPermissions().stream()
                .map(p -> new UserPermissionDto(p.getUsername(), p.getPermission().name()))
                .collect(Collectors.toList()));
        return dto;
    }

    public static Document toEntity(DocumentDto dto) {
        if (dto == null) return null;
        Document d = new Document();
        d.setName(dto.getName());
        d.setContent(dto.getContent());
        d.setFileType(dto.getFileType());
        return d;
    }
}
