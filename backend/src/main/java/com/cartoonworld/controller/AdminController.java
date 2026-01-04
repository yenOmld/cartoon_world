package com.cartoonworld.controller;

import com.cartoonworld.common.Result;
import com.cartoonworld.entity.AIConversation;
import com.cartoonworld.entity.Character;
import com.cartoonworld.entity.Game;
import com.cartoonworld.entity.Movie;
import com.cartoonworld.entity.User;
import com.cartoonworld.repository.AIConversationRepository;
import com.cartoonworld.repository.CharacterRepository;
import com.cartoonworld.repository.GameRepository;
import com.cartoonworld.repository.MovieRepository;
import com.cartoonworld.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * 管理员API - 提供完整的CRUD操作
 */
@RestController
@RequestMapping("/admin")
@CrossOrigin
public class AdminController {

    @Autowired
    private CharacterRepository characterRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AIConversationRepository aiConversationRepository;

    // ==================== 人物管理 ====================

    @GetMapping("/characters")
    public Result<Page<Character>> getCharacters(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword) {
        // 确保页码不小于0
        page = Math.max(0, page);
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Character> characters;
        if (keyword != null && !keyword.isEmpty()) {
            characters = characterRepository.searchByKeyword(keyword, pageable);
        } else {
            characters = characterRepository.findAll(pageable);
        }
        return Result.success(characters);
    }

    @GetMapping("/characters/{id}")
    public Result<Character> getCharacter(@PathVariable Long id) {
        return characterRepository.findById(id)
                .map(Result::success)
                .orElse(Result.error("人物不存在"));
    }

    @PostMapping("/characters")
    public Result<Character> createCharacter(@RequestBody Character character) {
        try {
            Character saved = characterRepository.save(character);
            return Result.success("创建成功", saved);
        } catch (Exception e) {
            return Result.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/characters/{id}")
    public Result<Character> updateCharacter(@PathVariable Long id, @RequestBody Character character) {
        try {
            if (!characterRepository.existsById(id)) {
                return Result.error("人物不存在");
            }
            character.setId(id);
            Character updated = characterRepository.save(character);
            return Result.success("更新成功", updated);
        } catch (Exception e) {
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/characters/{id}")
    public Result<String> deleteCharacter(@PathVariable Long id) {
        try {
            if (!characterRepository.existsById(id)) {
                return Result.error("人物不存在");
            }
            characterRepository.deleteById(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/characters/batch")
    public Result<String> deleteCharacters(@RequestBody List<Long> ids) {
        try {
            characterRepository.deleteAllById(ids);
            return Result.success("批量删除成功");
        } catch (Exception e) {
            return Result.error("批量删除失败: " + e.getMessage());
        }
    }

    // ==================== 动漫管理 ====================

    @GetMapping("/movies")
    public Result<Page<Movie>> getMovies(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword) {
        // 确保页码不小于0
        page = Math.max(0, page);
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Movie> movies;
        if (keyword != null && !keyword.isEmpty()) {
            movies = movieRepository.searchByKeyword(keyword, pageable);
        } else {
            movies = movieRepository.findAll(pageable);
        }
        return Result.success(movies);
    }

    @GetMapping("/movies/{id}")
    public Result<Movie> getMovie(@PathVariable Long id) {
        return movieRepository.findById(id)
                .map(Result::success)
                .orElse(Result.error("动漫不存在"));
    }

    @PostMapping("/movies")
    public Result<Movie> createMovie(@RequestBody Movie movie) {
        try {
            Movie saved = movieRepository.save(movie);
            return Result.success("创建成功", saved);
        } catch (Exception e) {
            return Result.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/movies/{id}")
    public Result<Movie> updateMovie(@PathVariable Long id, @RequestBody Movie movie) {
        try {
            if (!movieRepository.existsById(id)) {
                return Result.error("电影不存在");
            }
            movie.setId(id);
            Movie updated = movieRepository.save(movie);
            return Result.success("更新成功", updated);
        } catch (Exception e) {
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/movies/{id}")
    public Result<String> deleteMovie(@PathVariable Long id) {
        try {
            if (!movieRepository.existsById(id)) {
                return Result.error("电影不存在");
            }
            movieRepository.deleteById(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/movies/batch")
    public Result<String> deleteMovies(@RequestBody List<Long> ids) {
        try {
            movieRepository.deleteAllById(ids);
            return Result.success("批量删除成功");
        } catch (Exception e) {
            return Result.error("批量删除失败: " + e.getMessage());
        }
    }

    // ==================== 游戏管理 ====================

    @GetMapping("/games")
    public Result<Page<Game>> getGames(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword) {
        // 确保页码不小于0
        page = Math.max(0, page);
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Game> games;
        if (keyword != null && !keyword.isEmpty()) {
            games = gameRepository.searchByKeyword(keyword, pageable);
        } else {
            games = gameRepository.findAll(pageable);
        }
        return Result.success(games);
    }

    @GetMapping("/games/{id}")
    public Result<Game> getGame(@PathVariable Long id) {
        return gameRepository.findById(id)
                .map(Result::success)
                .orElse(Result.error("游戏不存在"));
    }

    @PostMapping("/games")
    public Result<Game> createGame(@RequestBody Game game) {
        try {
            Game saved = gameRepository.save(game);
            return Result.success("创建成功", saved);
        } catch (Exception e) {
            return Result.error("创建失败: " + e.getMessage());
        }
    }

    @PutMapping("/games/{id}")
    public Result<Game> updateGame(@PathVariable Long id, @RequestBody Game game) {
        try {
            if (!gameRepository.existsById(id)) {
                return Result.error("游戏不存在");
            }
            game.setId(id);
            Game updated = gameRepository.save(game);
            return Result.success("更新成功", updated);
        } catch (Exception e) {
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/games/{id}")
    public Result<String> deleteGame(@PathVariable Long id) {
        try {
            if (!gameRepository.existsById(id)) {
                return Result.error("游戏不存在");
            }
            gameRepository.deleteById(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/games/batch")
    public Result<String> deleteGames(@RequestBody List<Long> ids) {
        try {
            gameRepository.deleteAllById(ids);
            return Result.success("批量删除成功");
        } catch (Exception e) {
            return Result.error("批量删除失败: " + e.getMessage());
        }
    }

    // ==================== 用户管理 ====================

    @GetMapping("/users")
    public Result<Page<User>> getUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String keyword) {
        // 确保页码不小于0
        page = Math.max(0, page);
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<User> users;
        if (keyword != null && !keyword.isEmpty()) {
            users = userRepository.findByUsernameContainingOrEmailContaining(keyword, keyword, pageable);
        } else {
            users = userRepository.findAll(pageable);
        }
        return Result.success(users);
    }

    @GetMapping("/users/{id}")
    public Result<User> getUser(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(Result::success)
                .orElse(Result.error("用户不存在"));
    }

    @PutMapping("/users/{id}")
    public Result<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        try {
            Optional<User> existing = userRepository.findById(id);
            if (!existing.isPresent()) {
                return Result.error("用户不存在");
            }
            User existingUser = existing.get();
            // 不更新密码（密码需要单独接口）
            existingUser.setNickname(user.getNickname());
            existingUser.setEmail(user.getEmail());
            existingUser.setAvatarUrl(user.getAvatarUrl());
            existingUser.setLanguage(user.getLanguage());
            existingUser.setStatus(user.getStatus());
            User updated = userRepository.save(existingUser);
            return Result.success("更新成功", updated);
        } catch (Exception e) {
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    @DeleteMapping("/users/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        try {
            if (!userRepository.existsById(id)) {
                return Result.error("用户不存在");
            }
            userRepository.deleteById(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    // ==================== AI对话记录管理 ====================

    @GetMapping("/ai-conversations")
    public Result<Page<AIConversation>> getAIConversations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        // 确保页码不小于0
        page = Math.max(0, page);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createTime").descending());
        Page<AIConversation> conversations = aiConversationRepository.findAll(pageable);
        return Result.success(conversations);
    }

    @DeleteMapping("/ai-conversations/{id}")
    public Result<String> deleteAIConversation(@PathVariable Long id) {
        try {
            if (!aiConversationRepository.existsById(id)) {
                return Result.error("记录不存在");
            }
            aiConversationRepository.deleteById(id);
            return Result.success("删除成功");
        } catch (Exception e) {
            return Result.error("删除失败: " + e.getMessage());
        }
    }

    // ==================== 统计信息 ====================

    @GetMapping("/statistics")
    public Result<Statistics> getStatistics() {
        Statistics stats = new Statistics();
        stats.setTotalCharacters(characterRepository.count());
        stats.setTotalMovies(movieRepository.count());
        stats.setTotalGames(gameRepository.count());
        stats.setTotalUsers(userRepository.count());
        stats.setTotalConversations(aiConversationRepository.count());
        return Result.success(stats);
    }

    public static class Statistics {
        private long totalCharacters;
        private long totalMovies;
        private long totalGames;
        private long totalUsers;
        private long totalConversations;

        // Getters and Setters
        public long getTotalCharacters() { return totalCharacters; }
        public void setTotalCharacters(long totalCharacters) { this.totalCharacters = totalCharacters; }
        public long getTotalMovies() { return totalMovies; }
        public void setTotalMovies(long totalMovies) { this.totalMovies = totalMovies; }
        public long getTotalGames() { return totalGames; }
        public void setTotalGames(long totalGames) { this.totalGames = totalGames; }
        public long getTotalUsers() { return totalUsers; }
        public void setTotalUsers(long totalUsers) { this.totalUsers = totalUsers; }
        public long getTotalConversations() { return totalConversations; }
        public void setTotalConversations(long totalConversations) { this.totalConversations = totalConversations; }
    }
}

