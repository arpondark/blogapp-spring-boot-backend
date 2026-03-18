package site.shazan.blogapp.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import site.shazan.blogapp.dtos.BlogRequest;
import site.shazan.blogapp.dtos.BlogResponse;
import site.shazan.blogapp.dtos.CommentDto;
import site.shazan.blogapp.model.Blog;
import site.shazan.blogapp.model.Comment;
import site.shazan.blogapp.model.User;
import site.shazan.blogapp.repository.BlogRepository;
import site.shazan.blogapp.repository.UserRepository;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BlogService {

    private final BlogRepository blogRepository;
    private final UserRepository userRepository;

    public ResponseEntity<List<BlogResponse>> getAllBlogs() {
        List<BlogResponse> blogs = blogRepository.findAll().stream()
                .map(this::mapToBlogResponse)
                .toList();
        return ResponseEntity.ok(blogs);
    }

    public ResponseEntity<?> getBlogById(Long id) {
        Optional<Blog> blogOptional = blogRepository.findById(id);
        if (blogOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Blog not found");
        }
        return ResponseEntity.ok(mapToBlogResponse(blogOptional.get()));
    }

    public ResponseEntity<?> addBlog(BlogRequest blogRequest) {
        Optional<User> authorOptional = resolveAuthor(blogRequest.getAuthorId());
        if (authorOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Author not found");
        }
        Blog blog = new Blog();
        applyRequestToBlog(blog, blogRequest);
        blog.setAuthor(authorOptional.get());
        Blog savedBlog = blogRepository.save(blog);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapToBlogResponse(savedBlog));
    }

    public ResponseEntity<?> updateBlog(Long id, BlogRequest blogRequest) {
        Optional<Blog> existingBlogOpt = blogRepository.findById(id);
        if (existingBlogOpt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Blog not found");
        }
        Blog existingBlog = existingBlogOpt.get();
        applyRequestToBlog(existingBlog, blogRequest);

        if (blogRequest.getAuthorId() != null) {
            Optional<User> authorOpt = resolveAuthor(blogRequest.getAuthorId());
            if (authorOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Author not found");
            }
            existingBlog.setAuthor(authorOpt.get());
        }

        Blog savedBlog = blogRepository.save(existingBlog);
        return ResponseEntity.ok(mapToBlogResponse(savedBlog));
    }

    public ResponseEntity<?> deleteBlog(Long id) {
        if (!blogRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Blog not found");
        }
        blogRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    private Optional<User> resolveAuthor(Long authorId) {
        if (authorId == null) {
            return Optional.empty();
        }
        return userRepository.findById(authorId);
    }

    private void applyRequestToBlog(Blog blog, BlogRequest blogRequest) {
        blog.setTitle(blogRequest.getTitle());
        blog.setContent(blogRequest.getContent());
    }

    private BlogResponse mapToBlogResponse(Blog blog) {
        BlogResponse response = new BlogResponse();
        response.setId(blog.getBlog_id());
        response.setTitle(blog.getTitle());
        response.setContent(blog.getContent());

        User author = blog.getAuthor();
        if (author != null) {
            response.setAuthorId(author.getId());
            response.setAuthorUsername(author.getUsername());
        }

        response.setComments(mapComments(blog.getComments()));
        response.setCreatedAt(blog.getCreatedAt());
        response.setUpdatedAt(blog.getUpdatedAt());
        return response;
    }

    private List<CommentDto> mapComments(List<Comment> comments) {
        if (comments == null || comments.isEmpty()) {
            return List.of();
        }
        return comments.stream()
                .map(comment -> {
                    CommentDto dto = new CommentDto();
                    dto.setId(comment.getId());
                    dto.setContent(comment.getContent());
                    if (comment.getAuthor() != null) {
                        dto.setAuthorId(comment.getAuthor().getId());
                        dto.setAuthorUsername(comment.getAuthor().getUsername());
                    }
                    dto.setCreatedAt(comment.getCreatedAt());
                    return dto;
                })
                .toList();
    }
}
