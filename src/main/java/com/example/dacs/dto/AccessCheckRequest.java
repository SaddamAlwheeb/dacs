package com.example.dacs.dto;

import lombok.*;

import jakarta.validation.constraints.*;
import java.util.*;

@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor
public class AccessCheckRequest {
    @NotBlank
    private String permission;
    @NotNull
    private List<Long> documentIds;
}
