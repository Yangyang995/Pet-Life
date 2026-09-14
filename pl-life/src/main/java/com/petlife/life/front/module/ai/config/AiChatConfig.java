package com.petlife.life.front.module.ai.config;

import com.petlife.life.front.module.ai.repository.RedisChatMemoryStore;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@Configuration
public class AiChatConfig {

    @Autowired
    private RedisChatMemoryStore redisChatMemoryStore;



    @Bean
    public dev.langchain4j.memory.chat.ChatMemoryProvider chatMemoryProvider() {
        return memoryId -> dev.langchain4j.memory.chat.MessageWindowChatMemory.builder()
                .maxMessages(20)
                .chatMemoryStore(redisChatMemoryStore)
                .id(memoryId.toString())
                .build();
    }
    // 向量存储
    @Bean
    public EmbeddingStore<TextSegment> petLifeEmbeddingStore() {
        return new InMemoryEmbeddingStore<>();
    }

    // 加载所有业务表 → 向量化 → 给AI用
    @Bean
    public ContentRetriever petLifeBusinessRetriever(
            JdbcTemplate jdbcTemplate,
            EmbeddingModel embeddingModel,
            EmbeddingStore<TextSegment> petLifeEmbeddingStore
    ) throws IOException {
        // 读取 SQL 文件
        ClassPathResource resource = new ClassPathResource("sql/ai.sql");
        // 读取 SQL 文件内容
       String sql = new String(resource.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

        // 1. 查询数据库
        List<String> contents = jdbcTemplate.queryForList(sql, String.class);

        // 2. 过滤掉 null 和空字符串
        List<TextSegment> segments = contents.stream()
                .filter(StringUtils::hasText)  // 过滤空值
                .map(TextSegment::from)
                .distinct()  // 去重
                .collect(Collectors.toList());


        // 3.逐条向量化，避开批量10条限制
        for (TextSegment segment : segments) {
            try {
                var embedding = embeddingModel.embed(segment).content();
                petLifeEmbeddingStore.add(embedding, segment);
            } catch (Exception ignored) {}
        }

        return EmbeddingStoreContentRetriever.builder()
                .embeddingStore(petLifeEmbeddingStore)
                .embeddingModel(embeddingModel)
                .maxResults(10)      // 一次返回足够多的结果
                .minScore(0.5)       // 过滤低匹配度
                .build();
    }

}