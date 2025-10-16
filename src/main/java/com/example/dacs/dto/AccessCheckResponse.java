package com.example.dacs.dto;

import lombok.*;

import java.util.*;

@Getter 
@Setter 
@NoArgsConstructor
@AllArgsConstructor
public class AccessCheckResponse {
    private List<Long> accessibleIds = new ArrayList<>();
}
