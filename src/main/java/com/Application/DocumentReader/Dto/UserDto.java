package com.Application.DocumentReader.Dto;

import com.Application.DocumentReader.Model.Role;

public record UserDto(Long id, String username, String email, Role role) {
}