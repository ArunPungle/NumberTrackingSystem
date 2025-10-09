package com.data.entity;

import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class User {
    @Id
    private Long id;

    private String firstName;

    private String lastName;

    private String city;
}
