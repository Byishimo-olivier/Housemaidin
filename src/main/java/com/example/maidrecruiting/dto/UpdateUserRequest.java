package com.example.maidrecruiting.dto;

import lombok.Data;

import jakarta.validation.constraints.Pattern;
import java.util.List;

@Data
public class UpdateUserRequest {
    // optional phone update
    @Pattern(regexp = "^$|^\\+?[0-9]{7,20}$", message = "Invalid phone number")
    private String phone;

    private Boolean profileCompleted;

    // added profile fields
    private String name; // full name or company name
    private String avatar; // profile image url
    private String location;
    private List<String> skills; // for maids, will map to maid_profile.specializations (json)
}
