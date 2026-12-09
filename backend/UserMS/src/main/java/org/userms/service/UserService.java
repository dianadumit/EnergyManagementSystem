package org.userms.service;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.userms.dto.UserCreateDTO;
import org.userms.dto.UserDTO;
import org.userms.dto.UserUpdateDTO;
import org.userms.dto.builders.UserBuilder;
import org.userms.entity.User;
import org.userms.handler.exceptions.ResourceNotFoundException;
import org.userms.rabbit.SyncPublisher;
import org.userms.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;


import java.util.List;
import java.util.UUID;

@Service
public class UserService {
  private static final Logger LOGGER = LoggerFactory.getLogger(UserService.class);
  private final UserRepository userRepository;
  private final SyncPublisher syncPublisher;

  @Autowired
  public UserService(UserRepository userRepository, SyncPublisher syncPublisher) {
    this.userRepository = userRepository;
    this.syncPublisher = syncPublisher;
  }

  public List<UserDTO> findUsers() {
    return userRepository.findAll().stream().map(UserBuilder::toUserDTO).toList();
  }

  public UserDTO findByUserId(UUID id) {
    Optional<User> prosumerOptional = userRepository.findById(id);
    if (!prosumerOptional.isPresent()) {
      LOGGER.error("User with id {} was not found in the database", id);
      throw new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + id);
    }
    return UserBuilder.toUserDTO((prosumerOptional.get()));
  }

  public UUID insert(UserCreateDTO userCreateDTO) {
    if (userRepository.existsByUsername(userCreateDTO.getUsername())) {
      LOGGER.error("Username already taken.");
    }
    if (userCreateDTO.getEmail() != null && userRepository.existsByEmail(
        userCreateDTO.getEmail())) {
      LOGGER.error("Email is associated with another user.");
    }
    User user = userRepository.save(
        new User(userCreateDTO.getUsername(), userCreateDTO.getEmail(),
            userCreateDTO.getRole()));
    LOGGER.debug("User with id {} was inserted in the database", user.getId());
    syncPublisher.sendUserCreated(user.getId(), user.getUsername());
    return user.getId();
  }

  public void update(UUID id, UserUpdateDTO userUpdateDTO) {
    User user = userRepository.findById(id).orElseThrow(() ->
        new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + id));

    if (userRepository.existsByUsername(userUpdateDTO.getUsername())) {
      LOGGER.error("Username already taken.");
    }
    if (userUpdateDTO.getEmail() != null && userRepository.existsByEmail(
        userUpdateDTO.getEmail())) {
      LOGGER.error("Email is associated with another user.");
    }

    user.setUsername(userUpdateDTO.getUsername());
    user.setEmail(userUpdateDTO.getEmail());
    if (userUpdateDTO.getRole() != null)
      user.setRole(userUpdateDTO.getRole());
    userRepository.save(user);
    syncPublisher.sendUserUpdated(id, user.getUsername());
  }

  public void delete(UUID id) {
    if (!userRepository.existsById(id)) {
      throw new ResourceNotFoundException(User.class.getSimpleName() + " with id: " + id);
    }
    userRepository.deleteById(id);
    syncPublisher.sendUserDeleted(id);
  }
}
