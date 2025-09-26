package com.blog.dto;

import javax.validation.constraints.NotBlank;

public class CommentCreateDTO {
  @NotBlank(message = "text is required")
  private String text;

  public String getText(){return text;}
  public void setText(String t){this.text=t;}
}
