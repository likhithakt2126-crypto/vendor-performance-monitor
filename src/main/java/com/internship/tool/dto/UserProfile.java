package com.internship.tool.dto;

import com.internship.tool.entity.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserProfile {

    private final Long id;
    private final String username;
    private final String email;
    private final Role role;
}
