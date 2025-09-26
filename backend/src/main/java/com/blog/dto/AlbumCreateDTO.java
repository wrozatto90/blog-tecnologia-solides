package com.blog.dto;

import javax.validation.constraints.NotBlank;

public class AlbumCreateDTO {
  @NotBlank(message = "title is required")
  private String title;

  public String getTitle(){return title;}
  public void setTitle(String t){this.title=t;}
}
