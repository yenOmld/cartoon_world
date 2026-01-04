package com.cartoonworld.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.cartoonworld.entity.Character;
import com.cartoonworld.entity.Movie;
import com.cartoonworld.repository.CharacterRepository;
import com.cartoonworld.repository.MovieRepository;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class AniListService {

    private static final String GRAPHQL_URL = "https://graphql.anilist.co";

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private CharacterRepository characterRepository;

    /**
     * 从 AniList 导入动漫
     */
    @Transactional
    public ImportResult importAnimeMovies(int limit) throws Exception {
        int targetCount = limit > 0 ? limit : 30;
        String query = buildAnimeMovieQuery(targetCount);
        JSONObject response = executeGraphQLQuery(query);
        
        int created = 0;
        int skipped = 0;
        int failed = 0;

        if (response != null && response.containsKey("data")) {
            JSONObject data = response.getJSONObject("data");
            if (data != null && data.containsKey("Page")) {
                JSONObject page = data.getJSONObject("Page");
                if (page != null && page.containsKey("media")) {
                    com.alibaba.fastjson.JSONArray mediaArray = page.getJSONArray("media");
                    if (mediaArray != null) {
                        for (int i = 0; i < mediaArray.size(); i++) {
                            try {
                                JSONObject media = mediaArray.getJSONObject(i);
                                if (importAnimeMovie(media)) {
                                    created++;
                                } else {
                                    skipped++;
                                }
                            } catch (Exception e) {
                                failed++;
                                e.printStackTrace();
                            }
                        }
                    }
                }
            }
        }

        return new ImportResult(created, skipped, failed);
    }

    /**
     * 从 AniList 导入动漫人物
     */
    @Transactional
    public ImportResult importAnimeCharacters(int limit) throws Exception {
        int targetCount = limit > 0 ? limit : 50;
        String query = buildAnimeCharactersQuery(targetCount);
        JSONObject response = executeGraphQLQuery(query);
        
        int created = 0;
        int skipped = 0;
        int failed = 0;

        if (response != null && response.containsKey("data")) {
            JSONObject data = response.getJSONObject("data");
            if (data != null && data.containsKey("Page")) {
                JSONObject page = data.getJSONObject("Page");
                if (page != null && page.containsKey("media")) {
                    com.alibaba.fastjson.JSONArray mediaArray = page.getJSONArray("media");
                    if (mediaArray != null) {
                        for (int i = 0; i < mediaArray.size(); i++) {
                            try {
                                JSONObject media = mediaArray.getJSONObject(i);
                                // 获取作品中的角色
                                if (media.containsKey("characters")) {
                                    JSONObject charactersObj = media.getJSONObject("characters");
                                    if (charactersObj != null && charactersObj.containsKey("nodes")) {
                                        com.alibaba.fastjson.JSONArray charactersArray = charactersObj.getJSONArray("nodes");
                                        if (charactersArray != null) {
                                            // 获取作品标题
                                            String originWork = getMediaTitle(media);
                                            
                                            // 遍历角色（每个作品最多取前5个主要角色）
                                            int charCount = Math.min(5, charactersArray.size());
                                            for (int j = 0; j < charCount && created + skipped < targetCount; j++) {
                                                try {
                                                    JSONObject characterNode = charactersArray.getJSONObject(j);
                                                    if (importAnimeCharacter(characterNode, originWork)) {
                                                        created++;
                                                    } else {
                                                        skipped++;
                                                    }
                                                } catch (Exception e) {
                                                    failed++;
                                                    e.printStackTrace();
                                                }
                                            }
                                        }
                                    }
                                }
                            } catch (Exception e) {
                                failed++;
                                e.printStackTrace();
                            }
                        }
                    }
                }
            }
        }

        return new ImportResult(created, skipped, failed);
    }

    /**
     * 构建查询动漫角色的 GraphQL 查询
     */
    private String buildAnimeCharactersQuery(int perPage) {
        return String.format(
            "query { " +
            "  Page(page: 1, perPage: %d) { " +
            "    media(type: ANIME, sort: POPULARITY_DESC) { " +
            "      id " +
            "      title { " +
            "        romaji " +
            "        english " +
            "        native " +
            "      } " +
            "      characters(page: 1, perPage: 5, sort: ROLE) { " +
            "        nodes { " +
            "          id " +
            "          name { " +
            "            full " +
            "            native " +
            "            alternative " +
            "          } " +
            "          description " +
            "          image { " +
            "            large " +
            "          } " +
            "          favourites " +
            "        } " +
            "      } " +
            "    } " +
            "  } " +
            "}",
            Math.max(1, perPage / 5) // 每个作品大约5个角色
        );
    }

    /**
     * 获取媒体标题
     */
    private String getMediaTitle(JSONObject media) {
        JSONObject title = media.getJSONObject("title");
        if (title != null) {
            String englishTitle = title.getString("english");
            String romajiTitle = title.getString("romaji");
            String nativeTitle = title.getString("native");
            
            if (englishTitle != null && !englishTitle.isEmpty()) {
                return englishTitle;
            } else if (romajiTitle != null && !romajiTitle.isEmpty()) {
                return romajiTitle;
            } else if (nativeTitle != null && !nativeTitle.isEmpty()) {
                return nativeTitle;
            }
        }
        return "未知作品";
    }

    /**
     * 导入单个动漫人物
     */
    private boolean importAnimeCharacter(JSONObject characterNode, String originWork) {
        try {
            JSONObject name = characterNode.getJSONObject("name");
            if (name == null) {
                return false;
            }

            String fullName = name.getString("full");
            String nativeName = name.getString("native");
            String alternativeName = name.getString("alternative");
            
            // 使用日文名或英文名作为主名称
            String mainName = (nativeName != null && !nativeName.isEmpty()) 
                ? nativeName 
                : (fullName != null && !fullName.isEmpty() ? fullName : alternativeName);

            if (mainName == null || mainName.isEmpty()) {
                return false;
            }

            // 检查是否已存在
            Optional<Character> existing = characterRepository.findByName(mainName);
            if (existing.isPresent()) {
                return false;
            }

            Character character = new Character();
            character.setName(mainName);
            character.setNameEn(fullName != null && !fullName.equals(mainName) ? fullName : null);
            
            // 设置别名
            if (alternativeName != null && !alternativeName.isEmpty() && !alternativeName.equals(mainName)) {
                character.setAlias(alternativeName);
            }
            
            // 处理描述（移除 HTML 标签）
            String description = characterNode.getString("description");
            if (description != null) {
                description = description.replaceAll("<[^>]+>", "").trim();
                if (description.length() > 1000) {
                    description = description.substring(0, 1000) + "...";
                }
                character.setDescription(description);
            }

            // 处理图片
            JSONObject image = characterNode.getJSONObject("image");
            if (image != null) {
                String imageUrl = image.getString("large");
                if (imageUrl != null && !imageUrl.isEmpty()) {
                    character.setImageUrl(imageUrl);
                }
            }

            // 设置所属作品
            if (originWork != null && !originWork.isEmpty()) {
                character.setOriginWork(originWork);
            }

            // 设置分类（默认为日漫）
            character.setCategory("日漫");

            // 处理热度（使用favourites数量）
            Integer favourites = characterNode.getInteger("favourites");
            if (favourites != null && favourites > 0) {
                character.setPopularity(favourites);
            } else {
                character.setPopularity(100 + (int)(Math.random() * 400)); // 默认100-500
            }

            characterRepository.save(character);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 构建查询动漫的 GraphQL 查询
     */
    private String buildAnimeMovieQuery(int perPage) {
        return String.format(
            "query { " +
            "  Page(page: 1, perPage: %d) { " +
            "    media(type: ANIME, format: MOVIE, sort: SCORE_DESC) { " +
            "      id " +
            "      title { " +
            "        romaji " +
            "        english " +
            "        native " +
            "      } " +
            "      description " +
            "      averageScore " +
            "      coverImage { " +
            "        large " +
            "      } " +
            "      startDate { " +
            "        year " +
            "        month " +
            "        day " +
            "      } " +
            "      duration " +
            "      genres " +
            "    } " +
            "  } " +
            "}",
            perPage
        );
    }

    /**
     * 执行 GraphQL 查询
     */
    private JSONObject executeGraphQLQuery(String query) throws Exception {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost request = new HttpPost(GRAPHQL_URL);
            request.setHeader("Content-Type", "application/json");
            request.setHeader("Accept", "application/json");
            request.setHeader("User-Agent", "CartoonWorld/1.0");

            JSONObject requestBody = new JSONObject();
            requestBody.put("query", query);
            request.setEntity(new StringEntity(requestBody.toJSONString(), StandardCharsets.UTF_8));

            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getStatusLine().getStatusCode();
                if (statusCode != 200) {
                    throw new RuntimeException("AniList API 响应异常，状态码：" + statusCode);
                }
                String json = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                return JSON.parseObject(json);
            }
        }
    }

    /**
     * 导入单个动漫
     */
    private boolean importAnimeMovie(JSONObject media) {
        try {
            JSONObject title = media.getJSONObject("title");
            if (title == null) {
                return false;
            }

            String romajiTitle = title.getString("romaji");
            String englishTitle = title.getString("english");
            String nativeTitle = title.getString("native");

            // 使用英文标题或日文标题作为主标题
            String mainTitle = (englishTitle != null && !englishTitle.isEmpty()) 
                ? englishTitle 
                : (romajiTitle != null && !romajiTitle.isEmpty() ? romajiTitle : nativeTitle);

            if (mainTitle == null || mainTitle.isEmpty()) {
                return false;
            }

            // 检查是否已存在
            Optional<Movie> existing = movieRepository.findAll().stream()
                .filter(m -> mainTitle.equals(m.getTitle()) || 
                           (englishTitle != null && englishTitle.equals(m.getTitleEn())) ||
                           (romajiTitle != null && romajiTitle.equals(m.getTitle())))
                .findFirst();

            if (existing.isPresent()) {
                return false;
            }

            Movie movie = new Movie();
            movie.setTitle(mainTitle);
            movie.setTitleEn(englishTitle != null ? englishTitle : romajiTitle);
            
            // 处理描述（移除 HTML 标签）
            String description = media.getString("description");
            if (description != null) {
                description = description.replaceAll("<[^>]+>", "").trim();
                if (description.length() > 1000) {
                    description = description.substring(0, 1000) + "...";
                }
                movie.setDescription(description);
            }

            // 处理评分
            Integer averageScore = media.getInteger("averageScore");
            if (averageScore != null) {
                movie.setRating(BigDecimal.valueOf(averageScore / 10.0));
            }

            // 处理封面
            JSONObject coverImage = media.getJSONObject("coverImage");
            if (coverImage != null) {
                String coverUrl = coverImage.getString("large");
                if (coverUrl != null && !coverUrl.isEmpty()) {
                    movie.setCoverUrl(coverUrl);
                }
            }

            // 处理发布日期
            JSONObject startDate = media.getJSONObject("startDate");
            if (startDate != null) {
                Integer year = startDate.getInteger("year");
                Integer month = startDate.getInteger("month");
                Integer day = startDate.getInteger("day");
                if (year != null && month != null && day != null) {
                    try {
                        movie.setReleaseDate(LocalDate.of(year, month, day));
                    } catch (Exception e) {
                        // 日期无效，跳过
                    }
                }
            }

            // 处理时长
            Integer duration = media.getInteger("duration");
            if (duration != null) {
                movie.setDuration(duration);
            }

            // 设置类别
            movie.setCategory("动画电影");

            movieRepository.save(movie);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 导入结果类
     */
    public static class ImportResult {
        private int created;
        private int skipped;
        private int failed;

        public ImportResult(int created, int skipped, int failed) {
            this.created = created;
            this.skipped = skipped;
            this.failed = failed;
        }

        public int getCreated() {
            return created;
        }

        public int getSkipped() {
            return skipped;
        }

        public int getFailed() {
            return failed;
        }
    }
}

