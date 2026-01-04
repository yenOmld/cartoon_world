package com.cartoonworld.controller;

import com.cartoonworld.common.Result;
import com.cartoonworld.entity.Character;
import com.cartoonworld.entity.Game;
import com.cartoonworld.entity.Movie;
import com.cartoonworld.repository.CharacterRepository;
import com.cartoonworld.repository.GameRepository;
import com.cartoonworld.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/search")
@CrossOrigin
public class SearchController {

    @Autowired
    private CharacterRepository characterRepository;

    @Autowired
    private MovieRepository movieRepository;


    @Autowired
    private GameRepository gameRepository;

    /**
     * 全局搜索
     */
    @GetMapping
    public Result<Map<String, Object>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);

        Page<Character> characters = characterRepository.searchByKeyword(keyword, pageable);
        Page<Movie> movies = movieRepository.searchByKeyword(keyword, pageable);
        Page<Game> games = gameRepository.searchByKeyword(keyword, pageable);

        Map<String, Object> result = new HashMap<>();
        result.put("characters", characters);
        result.put("movies", movies);
        result.put("games", games);

        return Result.success(result);
    }
}

