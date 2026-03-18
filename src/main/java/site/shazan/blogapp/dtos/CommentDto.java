package site.shazan.blogapp.dtos;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CommentDto {
	private Long id;
	private String content;
	private Long authorId;
	private String authorUsername;
	private LocalDateTime createdAt;
}
