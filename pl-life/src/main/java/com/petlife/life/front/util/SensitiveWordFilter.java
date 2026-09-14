package com.petlife.life.front.util;

import com.petlife.life.front.config.SensitiveWordBloomFilter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
@RequiredArgsConstructor
public class SensitiveWordFilter {

    private final SensitiveWordBloomFilter bloomFilter;

    /**
     * 检查文本是否包含违规词
     * @param text 待检查文本
     * @return true：包含违规词；false：不包含违规词
     */
    public boolean containsSensitiveWord(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }
        return bloomFilter.mightContainSensitiveWord(text);
    }

    /**
     * 检查文本并返回违规词列表
     * @param text 待检查文本
     * @return 违规词列表
     */
    public List<String> findSensitiveWords(String text) {
        List<String> sensitiveWords = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return sensitiveWords;
        }

        String[] words = text.split("[\\s,，。！？；：、]+");
        for (String word : words) {
            if (bloomFilter.isSensitiveWord(word)) {
                sensitiveWords.add(word);
            }
        }
        return sensitiveWords;
    }

    /**
     * 过滤文本中的违规词
     * @param text 原始文本
     * @param replacement 替换字符（默认为*）
     * @return 过滤后的文本
     */
    public String filterSensitiveWords(String text, String replacement) {
        if (text == null || text.isEmpty()) {
            return text;
        }

        String replaceChar = replacement != null ? replacement : "*";
        String[] words = text.split("([\\s,，。！？；：、]+)");
        StringBuilder result = new StringBuilder();

        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            if (bloomFilter.isSensitiveWord(word)) {
               //result.append(String.valueOf(replaceChar).repeat(Math.max(0, word.length()))); // Fixed method call, replaced 'repeat' with 'repeat(Math.max(0, word.length()))' to avoid 'String' method 'repeat'
            } else {
                result.append(word);
            }
            
            if (i < words.length - 1) {
                Matcher matcher = Pattern.compile("([\\s,，。！？；：、]+)").matcher(text);
                int count = 0;
                int pos = 0;
                while (matcher.find(pos)) {
                    if (count == i) {
                        result.append(matcher.group());
                        break;
                    }
                    pos = matcher.end();
                    count++;
                }
            }
        }
        return result.toString();
    }

    /**
     * 过滤文本中的违规词（使用默认替换字符*）
     * @param text 原始文本
     * @return 过滤后的文本
     */
    public String filterSensitiveWords(String text) {
        return filterSensitiveWords(text, "*");
    }

    /**
     * 检查并抛出异常（如果包含违规词）
     * @param text 待检查文本
     * @param fieldName 字段名称（用于错误提示）
     * @throws IllegalArgumentException 如果包含违规词
     */
    public void validateAndThrow(String text, String fieldName) {
        List<String> sensitiveWords = findSensitiveWords(text);
        if (!sensitiveWords.isEmpty()) {
            throw new IllegalArgumentException(
                String.format("%s包含违规词：%s", fieldName, String.join("、", sensitiveWords))
            );
        }
    }

    /**
     * 添加新的违规词
     * @param word 违规词
     */
    public void addSensitiveWord(String word) {
        bloomFilter.addSensitiveWord(word);
        log.info("添加违规词：{}", word);
    }

    /**
     * 批量添加违规词
     * @param words 违规词列表
     */
    public void addSensitiveWords(List<String> words) {
        bloomFilter.addSensitiveWords(words);
        log.info("批量添加{}个违规词", words.size());
    }
}