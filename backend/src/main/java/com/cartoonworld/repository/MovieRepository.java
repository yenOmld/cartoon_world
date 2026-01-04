package com.cartoonworld.repository;

import com.cartoonworld.entity.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MovieRepository extends JpaRepository<Movie, Long> {
    Page<Movie> findByCategory(String category, Pageable pageable);
    
    @Query("SELECT m FROM Movie m WHERE m.title LIKE %:keyword% OR m.titleEn LIKE %:keyword% OR m.description LIKE %:keyword%")
    Page<Movie> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT m FROM Movie m ORDER BY m.rating DESC")
    Page<Movie> findTopRatedMovies(Pageable pageable);
    
    @Query("SELECT m FROM Movie m ORDER BY m.releaseDate DESC")
    Page<Movie> findLatestMovies(Pageable pageable);
}

