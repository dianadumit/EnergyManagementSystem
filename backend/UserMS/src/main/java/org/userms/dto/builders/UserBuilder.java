package org.userms.dto.builders;

import org.userms.dto.UserDTO;
import org.userms.entity.User;

public class UserBuilder {

  public static UserDTO toUserDTO(User user) {
    return new UserDTO(
        user.getId(),
        user.getUsername(),
        user.getEmail(),
        user.getRole()
    );
  }
}
