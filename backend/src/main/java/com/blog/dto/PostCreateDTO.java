package com.blog.dto;

import javax.validation.constraints.NotBlank;

public class PostCreateDTO {
  @NotBlank(message = "title is required")
  private String title;

  private String content;
  private String links;

  public String getTitle(){return title;}
  public void setTitle(String t){this.title=t;}
  public String getContent(){return content;}
  public void setContent(String c){this.content=c;}
  public String getLinks(){return links;}
  public void setLinks(String l){this.links=l;}
}
