package com.cartoonworld.controller;

import com.cartoonworld.common.Result;
import com.cartoonworld.entity.Game;
import com.cartoonworld.repository.GameRepository;
import com.cartoonworld.service.GameImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/games")
@CrossOrigin
public class GameController {

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private GameImportService gameImportService;

    /**
     * 获取游戏列表
     */
    @GetMapping
    public Result<Page<Game>> getGames(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String gameType,
            @RequestParam(required = false) String keyword) {
        
        Pageable pageable = PageRequest.of(page, size);

        Page<Game> games;
        if (keyword != null && !keyword.isEmpty()) {
            games = gameRepository.searchByKeyword(keyword, pageable);
        } else if (gameType != null && !gameType.isEmpty()) {
            games = gameRepository.findByGameType(gameType, pageable);
        } else {
            games = gameRepository.findAll(pageable);
        }

        return Result.success(games);
    }

    /**
     * 获取游戏详情
     */
    @GetMapping("/{id}")
    public Result<Game> getGame(@PathVariable Long id) {
        return gameRepository.findById(id)
                .map(game -> Result.success(game))
                .orElse(Result.error("游戏不存在"));
    }

    /**
     * 获取高分游戏
     */
    @GetMapping("/top-rated")
    public Result<Page<Game>> getTopRatedGames(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Game> games = gameRepository.findTopRatedGames(pageable);
        return Result.success(games);
    }

    /**
     * 从Free-To-Play API导入游戏
     */
    @PostMapping("/import/free-to-play")
    public Result<GameImportService.ImportResult> importFromFreeToPlay(
            @RequestParam(defaultValue = "30") int limit,
            @RequestParam(defaultValue = "false") boolean relatedOnly) {
        try {
            GameImportService.ImportResult result = gameImportService.importFromFreeToPlay(limit, relatedOnly);
            String msg = relatedOnly ? "关联角色游戏导入完成" : "导入完成";
            return Result.success(msg, result);
        } catch (Exception e) {
            return Result.error("导入失败: " + e.getMessage());
        }
    }
}

