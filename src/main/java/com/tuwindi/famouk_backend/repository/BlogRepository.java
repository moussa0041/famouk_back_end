package com.tuwindi.famouk_backend.repository;

import com.tuwindi.famouk_backend.entity.Blog;
import com.tuwindi.famouk_backend.entity.Categorie;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface BlogRepository extends JpaRepository<Blog, String>{
        List<Blog> findByCategorie(Categorie categorie);
        List<Blog> findByActive(boolean isActive);

        // Optionnel : limiter le nombre de blogs similaires
    
    @Query("SELECT b FROM Blog b WHERE b.id <> :id AND b.active = true ORDER BY b.datePublication DESC")
    List<Blog> findSimilar(@Param("id") String id, Pageable pageable);

}
