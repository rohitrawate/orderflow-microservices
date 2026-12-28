package com.orderflow.user.service;

import com.orderflow.user.dto.CreateUserRequest;
import com.orderflow.user.dto.UpdateUserRequest;
import com.orderflow.user.dto.UserResponse;
import com.orderflow.user.model.User;
import com.orderflow.user.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class UserService {

        private final UserRepository userRepository;

        public UserService(UserRepository userRepository) {
            this.userRepository = userRepository;
        }

        public UserResponse createUser(CreateUserRequest request) {

            if (userRepository.existsByEmail(request.email())) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Email already exists"
                );
            }

            User user = new User(
                    null,
                    request.name(),
                    request.email(),
                    request.phone()
            );

            User savedUser = userRepository.save(user);

            return mapToResponse(savedUser);
        }


        public List<UserResponse> getAllUsers() {

            return userRepository.findAll()
                    .stream()
                    .map(this::mapToResponse)
                    .toList();
        }

        public UserResponse getUserById(Long id) {

            User user = userRepository.findById(id)
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "User not found with ID: " + id
                            )
                    );

            return mapToResponse(user);
        }

        public UserResponse updateUser(Long id, UpdateUserRequest request)
        {
            User existingUser = userRepository.findById(id)
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "User not found with ID: " + id
                            )
                    );

            boolean emailUsedByAnotherUser =
                    userRepository.existsByEmailIgnoreCaseAndIdNot(
                            request.email(), id
                    );

            if (emailUsedByAnotherUser) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Email already belongs to another user"
                );
            }

            User updatedUser = new User(
                    id,
                    request.name(),
                    request.email(),
                    request.phone()
            );

            // Update the existing managed entity
            existingUser.setName(request.name());
            existingUser.setEmail(request.email());
            existingUser.setPhone(request.phone());

            // JPA dirty checking automatically persists the changes
            return mapToResponse(existingUser);
        }

        public void deleteUser(Long id) {

            User user = userRepository.findById(id)
                    .orElseThrow(() ->
                            new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    "User not found with ID: " + id
                            )
                    );

            userRepository.delete(user);
        }

        private UserResponse mapToResponse(User user) {

            return new UserResponse(
                    user.getId(),
                    user.getName(),
                    user.getEmail(),
                    user.getPhone()
            );
        }
}
