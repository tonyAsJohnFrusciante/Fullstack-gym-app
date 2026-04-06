package com.gymapp.gym_backend.dto;

public class UserResponse {

    private Long id;
    private String name;
    private String lastName;
    private String email;
    private String telephone;
    private String role;

    public UserResponse(Long id, String name, String lastName, String email, String telephone, String role) {
        this.id = id;
        this.name = name;
        this.lastName = lastName;
        this.email = email;
        this.telephone = telephone;
        this.role = role;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLastName() {
        return lastName;
    }

    public String getEmail() {
        return email;
    }

    public String getTelephone() {
        return telephone;
    }

    public String getRole() {
        return role;
    }
}
