package com.example.dacs.dto;

import lombok.*;

import jakarta.validation.constraints.*;
import java.util.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DocumentDto {
    private Long id;

    @NotBlank
    private String name;

    @NotNull
    private String content;

    private String fileType;

    private List<UserPermissionDto> accessibleUsers = new ArrayList<>();
}
