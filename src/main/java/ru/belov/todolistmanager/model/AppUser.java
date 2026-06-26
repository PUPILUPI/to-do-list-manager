package ru.belov.todolistmanager.model;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AppUser {

    private String login;

    private String passwordHash;

    private Role role;

    private List<Authority> authorities;
}
