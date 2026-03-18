package site.shazan.blogapp.dtos;

import lombok.Data;

@Data
public class BlogRequest {
    private String title;
    private String content;
    private Long authorId;
}
