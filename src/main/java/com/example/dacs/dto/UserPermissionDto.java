package com.example.dacs.dto;

import lombok.*;

import jakarta.validation.constraints.*;

@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor
public class UserPermissionDto {
    @NotBlank
    private String username;

    @NotBlank
    private String permission;
}
