package com.cartoonworld.controller;

import com.cartoonworld.common.Result;
import com.cartoonworld.entity.Movie;
import com.cartoonworld.repository.MovieRepository;
import com.cartoonworld.service.AniListService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/movies")
@CrossOrigin
public class MovieController {

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private AniListService aniListService;

    /**
     * 获取动漫列表
     */
    @GetMapping
    public Result<Page<Movie>> getMovies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sortBy) {
        
        Pageable pageable;
        if ("rating".equals(sortBy)) {
            pageable = PageRequest.of(page, size, Sort.by("rating").descending());
        } else if ("releaseDate".equals(sortBy)) {
            pageable = PageRequest.of(page, size, Sort.by("releaseDate").descending());
        } else {
            pageable = PageRequest.of(page, size);
        }

        Page<Movie> movies;
        if (keyword != null && !keyword.isEmpty()) {
            movies = movieRepository.searchByKeyword(keyword, pageable);
        } else if (category != null && !category.isEmpty()) {
            movies = movieRepository.findByCategory(category, pageable);
        } else {
            movies = movieRepository.findAll(pageable);
        }

        return Result.success(movies);
    }

    /**
     * 获取动漫详情
     */
    @GetMapping("/{id}")
    public Result<Movie> getMovie(@PathVariable Long id) {
        return movieRepository.findById(id)
                .map(movie -> Result.success(movie))
                .orElse(Result.error("动漫不存在"));
    }

    /**
     * 获取高分动漫
     */
    @GetMapping("/top-rated")
    public Result<Page<Movie>> getTopRatedMovies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Movie> movies = movieRepository.findTopRatedMovies(pageable);
        return Result.success(movies);
    }

    /**
     * 获取最新动漫
     */
    @GetMapping("/latest")
    public Result<Page<Movie>> getLatestMovies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Movie> movies = movieRepository.findLatestMovies(pageable);
        return Result.success(movies);
    }

    /**
     * 从 AniList API 导入动漫
     */
    @PostMapping("/import/anilist")
    public Result<AniListService.ImportResult> importFromAniList(
            @RequestParam(defaultValue = "30") int limit) {
        try {
            AniListService.ImportResult result = aniListService.importAnimeMovies(limit);
            return Result.success("导入完成", result);
        } catch (Exception e) {
            return Result.error("导入失败: " + e.getMessage());
        }
    }
}

