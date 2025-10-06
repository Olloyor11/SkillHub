package com.skillhub.skillhub.user;

import com.skillhub.skillhub.user.dto.UserRequestDTO;
import com.skillhub.skillhub.user.dto.UserResponseDTO;

import java.util.List;

public interface UserService {
    List<UserResponseDTO> getAllUsers();
    UserResponseDTO getUserById(Long id);
    UserResponseDTO createUser(UserRequestDTO request);
    UserResponseDTO updateUser(Long id, UserRequestDTO request);
    void deleteUser(Long id);
}
