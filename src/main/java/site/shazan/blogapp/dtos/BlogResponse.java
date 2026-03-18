package site.shazan.blogapp.dtos;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class BlogResponse {

    private Long id;
    private String title;
    private String content;
    private Long authorId;
    private String authorUsername;
    private List<CommentDto> comments;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}