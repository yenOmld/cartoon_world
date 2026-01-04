package com.cartoonworld.controller;

import com.cartoonworld.common.Result;
import com.cartoonworld.entity.Character;
import com.cartoonworld.repository.CharacterRepository;
import com.cartoonworld.service.AniListService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/characters")
@CrossOrigin
public class CharacterController {

    @Autowired
    private CharacterRepository characterRepository;

    @Autowired
    private AniListService aniListService;

    /**
     * 获取人物列表（支持分页、筛选、排序）
     */
    @GetMapping
    public Result<Page<Character>> getCharacters(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String originWork,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? 
            Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Character> characters;
        if (keyword != null && !keyword.isEmpty()) {
            characters = characterRepository.searchByKeyword(keyword, pageable);
        } else if (category != null && !category.isEmpty()) {
            characters = characterRepository.findByCategory(category, pageable);
        } else if (originWork != null && !originWork.isEmpty()) {
            characters = characterRepository.findByOriginWork(originWork, pageable);
        } else {
            characters = characterRepository.findAll(pageable);
        }

        return Result.success(characters);
    }

    /**
     * 获取人物详情
     */
    @GetMapping("/{id}")
    public Result<Character> getCharacter(@PathVariable Long id) {
        return characterRepository.findById(id)
                .map(character -> Result.success(character))
                .orElse(Result.error("人物不存在"));
    }

    /**
     * 获取热门人物
     */
    @GetMapping("/popular")
    public Result<Page<Character>> getPopularCharacters(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Character> characters = characterRepository.findPopularCharacters(pageable);
        return Result.success(characters);
    }

    /**
     * 获取所有分类
     */
    @GetMapping("/categories")
    public Result<List<String>> getCategories() {
        List<String> categories = characterRepository.findAllCategories();
        return Result.success(categories);
    }

    /**
     * 获取所有作品
     */
    @GetMapping("/origin-works")
    public Result<List<String>> getOriginWorks() {
        List<String> originWorks = characterRepository.findAllOriginWorks();
        return Result.success(originWorks);
    }

    /**
     * 从 AniList API 导入动漫人物
     */
    @PostMapping("/import/anilist")
    public Result<AniListService.ImportResult> importFromAniList(
            @RequestParam(defaultValue = "50") int limit) {
        try {
            if (limit <= 0 || limit > 200) {
                return Result.error("导入数量必须在1-200之间");
            }
            AniListService.ImportResult result = aniListService.importAnimeCharacters(limit);
            return Result.success("导入完成", result);
        } catch (Exception e) {
            return Result.error("导入失败: " + e.getMessage());
        }
    }

    /**
     * 导入测试数据
     */
    @PostMapping("/import/test-data")
    public Result<String> importTestData() {
        try {
            List<Character> testCharacters = new ArrayList<>();
            
            // 路飞
            Character char1 = new Character();
            char1.setName("路飞");
            char1.setNameEn("Monkey D. Luffy");
            char1.setCategory("日漫");
            char1.setOriginWork("海贼王");
            char1.setDescription("草帽海贼团船长，橡胶果实能力者。梦想是成为海贼王，拥有强大的意志力和领导能力。");
            char1.setImageUrl("https://via.placeholder.com/300x400/FF6B6B/FFFFFF?text=路飞");
            char1.setPopularity(1000);
            testCharacters.add(char1);

            // 鸣人
            Character char2 = new Character();
            char2.setName("鸣人");
            char2.setNameEn("Naruto Uzumaki");
            char2.setCategory("日漫");
            char2.setOriginWork("火影忍者");
            char2.setDescription("木叶村的忍者，九尾人柱力。梦想是成为火影，拥有强大的查克拉和意志力。");
            char2.setImageUrl("https://via.placeholder.com/300x400/4ECDC4/FFFFFF?text=鸣人");
            char2.setPopularity(950);
            testCharacters.add(char2);

            // 悟空
            Character char3 = new Character();
            char3.setName("孙悟空");
            char3.setNameEn("Son Goku");
            char3.setCategory("日漫");
            char3.setOriginWork("龙珠");
            char3.setDescription("赛亚人，地球的守护者。拥有超级赛亚人变身能力，不断突破自己的极限。");
            char3.setImageUrl("https://via.placeholder.com/300x400/FFE66D/000000?text=悟空");
            char3.setPopularity(900);
            testCharacters.add(char3);

            // 一护
            Character char4 = new Character();
            char4.setName("黑崎一护");
            char4.setNameEn("Ichigo Kurosaki");
            char4.setCategory("日漫");
            char4.setOriginWork("死神");
            char4.setDescription("拥有死神和虚的力量，代理死神。为了保护重要的人而不断战斗。");
            char4.setImageUrl("https://via.placeholder.com/300x400/95E1D3/FFFFFF?text=一护");
            char4.setPopularity(850);
            testCharacters.add(char4);

            // 炭治郎
            Character char5 = new Character();
            char5.setName("灶门炭治郎");
            char5.setNameEn("Tanjiro Kamado");
            char5.setCategory("日漫");
            char5.setOriginWork("鬼灭之刃");
            char5.setDescription("鬼杀队剑士，为了拯救变成鬼的妹妹而战斗。拥有敏锐的嗅觉和强大的意志。");
            char5.setImageUrl("https://via.placeholder.com/300x400/F38181/FFFFFF?text=炭治郎");
            char5.setPopularity(800);
            testCharacters.add(char5);

            // 保存到数据库
            int imported = 0;
            int skipped = 0;
            for (Character character : testCharacters) {
                Optional<Character> existing = characterRepository.findByName(character.getName());
                if (!existing.isPresent()) {
                    characterRepository.save(character);
                    imported++;
                } else {
                    skipped++;
                }
            }

            return Result.success("测试数据导入完成！导入: " + imported + " 个，跳过: " + skipped + " 个");
        } catch (Exception e) {
            return Result.error("导入失败: " + e.getMessage());
        }
    }
}

