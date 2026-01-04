package com.cartoonworld.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.cartoonworld.entity.Game;
import com.cartoonworld.repository.CharacterRepository;
import com.cartoonworld.repository.GameRepository;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class GameImportService {

    private static final String API_URL = "https://www.freetogame.com/api/games";

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private CharacterRepository characterRepository;

    @Transactional
    public ImportResult importFromFreeToPlay(int limit, boolean relatedOnly) throws Exception {
        int targetCount = limit > 0 ? limit : 30;
        Set<String> keywords = relatedOnly ? buildCharacterKeywords() : new HashSet<>();
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(API_URL);
            request.setHeader("User-Agent", "CartoonWorld/1.0");
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getStatusLine().getStatusCode();
                if (statusCode != 200) {
                    throw new RuntimeException("Free-To-Play API 响应异常，状态码：" + statusCode);
                }
                String json = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                JSONArray array = JSON.parseArray(json);
                int created = 0;
                int skipped = 0;
                int filtered = 0;
                for (int i = 0; i < array.size() && created < targetCount; i++) {
                    JSONObject obj = array.getJSONObject(i);
                    String title = obj.getString("title");
                    if (title == null || title.isEmpty()) {
                        skipped++;
                        continue;
                    }
                    if (gameRepository.existsByName(title)) {
                        skipped++;
                        continue;
                    }

                    if (relatedOnly && !matchesKeywords(obj, keywords)) {
                        filtered++;
                        continue;
                    }

                    Game game = new Game();
                    game.setName(title);
                    game.setNameEn(title);
                    game.setGameType(obj.getString("genre"));
                    game.setPlatform(obj.getString("platform"));
                    game.setGameUrl(obj.getString("game_url"));
                    String desc = obj.getString("short_description");
                    if (desc != null) {
                        String moreInfo = String.format("Publisher: %s | Developer: %s | Release: %s",
                                safeText(obj.getString("publisher")),
                                safeText(obj.getString("developer")),
                                safeText(obj.getString("release_date")));
                        game.setDescription(desc + "\n\n" + moreInfo);
                        game.setDescriptionEn(game.getDescription());
                    }
                    game.setCoverUrl(obj.getString("thumbnail"));
                    game.setRating(BigDecimal.ZERO);
                    gameRepository.save(game);
                    created++;
                }
                return new ImportResult(array.size(), created, skipped, filtered, relatedOnly ? keywords.size() : 0);
            }
        }
    }

    private String safeText(String value) {
        return value == null ? "-" : value;
    }

    private boolean matchesKeywords(JSONObject obj, Set<String> keywords) {
        if (keywords.isEmpty()) {
            return true;
        }
        String combinedText = (obj.getString("title") + " "
                + obj.getString("short_description") + " "
                + obj.getString("genre") + " "
                + obj.getString("platform")).toLowerCase();
        for (String keyword : keywords) {
            if (keyword.length() > 2 && combinedText.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    private Set<String> buildCharacterKeywords() {
        List<com.cartoonworld.entity.Character> characters = characterRepository.findAll();
        Set<String> keywords = new HashSet<>();
        for (com.cartoonworld.entity.Character character : characters) {
            if (character.getName() != null) {
                keywords.add(character.getName().toLowerCase());
            }
            if (character.getNameEn() != null) {
                keywords.add(character.getNameEn().toLowerCase());
            }
            if (character.getOriginWork() != null) {
                keywords.add(character.getOriginWork().toLowerCase());
            }
            if (character.getAlias() != null) {
                try {
                    JSONArray aliasArray = JSON.parseArray(character.getAlias());
                    for (int i = 0; i < aliasArray.size(); i++) {
                        keywords.add(aliasArray.getString(i).toLowerCase());
                    }
                } catch (Exception ignored) {
                    keywords.add(character.getAlias().toLowerCase());
                }
            }
        }
        return keywords;
    }

    public static class ImportResult {
        private final int totalFetched;
        private final int created;
        private final int skipped;
        private final int filtered;
        private final int keywordCount;

        public ImportResult(int totalFetched, int created, int skipped, int filtered, int keywordCount) {
            this.totalFetched = totalFetched;
            this.created = created;
            this.skipped = skipped;
            this.filtered = filtered;
            this.keywordCount = keywordCount;
        }

        public int getTotalFetched() {
            return totalFetched;
        }

        public int getCreated() {
            return created;
        }

        public int getSkipped() {
            return skipped;
        }

        public int getFiltered() {
            return filtered;
        }

        public int getKeywordCount() {
            return keywordCount;
        }
    }
}


