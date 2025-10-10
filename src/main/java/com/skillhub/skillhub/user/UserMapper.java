package com.skillhub.skillhub.user;

import com.skillhub.skillhub.user.dto.UserRequestDTO;
import com.skillhub.skillhub.user.dto.UserResponseDTO;

public class UserMapper {
    public static UserEntity toEntity (UserRequestDTO dto){
        if (dto == null) return null;

        UserEntity user = new UserEntity();
        user.setFirstName(dto.getFirstName());
        user.setLastName(dto.getLastName());
        user.setEmail(dto.getEmail());
        user.setPassword(dto.getPassword());
        user.setRole(dto.getRole());
        return user;
    }

    public static UserResponseDTO todDTO (UserEntity user){

        if (user == null) return null;

        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setFirstName(user.getFirstName());
        dto.setLastName(user.getLastName());
        dto.setEmail(user.getEmail());
        dto.setRole(user.getRole());

        dto.setCreatedAt(user.getCreatedAt());
        dto.setUpdatedAt(user.getUpdatedAt());
        dto.setCreatedBy(user.getCreatedBy());
        dto.setUpdatedBy(user.getUpdatedBy());


        return dto;

    }
}
