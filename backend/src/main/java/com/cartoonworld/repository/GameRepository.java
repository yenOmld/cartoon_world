package com.cartoonworld.repository;

import com.cartoonworld.entity.Game;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface GameRepository extends JpaRepository<Game, Long> {
    Page<Game> findByGameType(String gameType, Pageable pageable);
    
    @Query("SELECT g FROM Game g WHERE g.name LIKE %:keyword% OR g.nameEn LIKE %:keyword% OR g.description LIKE %:keyword%")
    Page<Game> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    @Query("SELECT g FROM Game g ORDER BY g.rating DESC")
    Page<Game> findTopRatedGames(Pageable pageable);

    boolean existsByName(String name);
}

