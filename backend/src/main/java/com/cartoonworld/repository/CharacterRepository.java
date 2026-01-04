package com.cartoonworld.repository;

import com.cartoonworld.entity.Character;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CharacterRepository extends JpaRepository<Character, Long> {
    Page<Character> findByCategory(String category, Pageable pageable);
    
    @Query("SELECT c FROM Character c WHERE c.name LIKE %:keyword% OR c.nameEn LIKE %:keyword% OR c.originWork LIKE %:keyword%")
    Page<Character> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);
    
    Page<Character> findByOriginWork(String originWork, Pageable pageable);
    
    @Query("SELECT c FROM Character c ORDER BY c.popularity DESC")
    Page<Character> findPopularCharacters(Pageable pageable);
    
    @Query("SELECT DISTINCT c.category FROM Character c WHERE c.category IS NOT NULL")
    List<String> findAllCategories();
    
    @Query("SELECT DISTINCT c.originWork FROM Character c WHERE c.originWork IS NOT NULL")
    List<String> findAllOriginWorks();
    
    Optional<Character> findByName(String name);
}

