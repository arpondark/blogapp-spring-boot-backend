package site.shazan.blogapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import site.shazan.blogapp.model.Blog;

@Repository
public interface BlogRepository extends JpaRepository<Blog, Long> {
}
