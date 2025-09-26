package com.blog.util;

import com.blog.dto.UserDTO;
import com.blog.model.User;

public class Mapper {
  public static UserDTO toUserDTO(User u){
    if (u == null) return null;
    return new UserDTO(u.getId(), u.getUsername(), u.getEmail());
  }
}
