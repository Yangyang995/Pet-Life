package com.petlife.life.front.config;

import com.google.common.hash.BloomFilter;
import com.google.common.hash.Funnels;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.Charset;
import java.util.Arrays;
import java.util.List;

@Slf4j
@Component
public class SensitiveWordBloomFilter {

    private BloomFilter<String> bloomFilter;

    /**
     * 预期插入的违规词数量（根据业务场景调整）
     */
    private static final long EXPECTED_INSERTIONS = 10000L;

    /**
     * 可接受的误判率（0~1，值越小内存占用越高）
     */
    private static final double FALSE_POSITIVE_RATE = 0.001;

    /**
     * 初始化布隆过滤器（Spring 启动后自动执行）
     */
    @PostConstruct
    public void init() {
        bloomFilter = BloomFilter.create(
                Funnels.stringFunnel(Charset.forName("UTF-8")),
                EXPECTED_INSERTIONS,
                FALSE_POSITIVE_RATE
        );
        initWithData();
        log.info("违规词布隆过滤器初始化完成，预期元素数量：{}，误判率：{}",
                EXPECTED_INSERTIONS, FALSE_POSITIVE_RATE);
    }

    /**
     * 检查文本中是否包含违规词
     * @param text 待检查文本
     * @return true：可能包含违规词；false：一定不包含违规词
     */
    public boolean mightContainSensitiveWord(String text) {
        if (text == null || text.isEmpty()) {
            return false;
        }

        String[] words = text.split("[\\s,，。！？；：、]+");
        for (String word : words) {
            if (bloomFilter.mightContain(word)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 检查单个词是否为违规词
     * @param word 待检查词
     * @return true：可能是违规词；false：一定不是违规词
     */
    public boolean isSensitiveWord(String word) {
        return bloomFilter.mightContain(word);
    }

    /**
     * 添加违规词到布隆过滤器
     * @param word 违规词
     */
    public void addSensitiveWord(String word) {
        if (word != null && !word.isEmpty()) {
            bloomFilter.put(word.trim());
        }
    }

    /**
     * 批量添加违规词
     * @param words 违规词列表
     */
    public void addSensitiveWords(List<String> words) {
        if (words != null) {
            words.forEach(this::addSensitiveWord);
        }
    }

    /**
     * 初始化违规词数据
     */
    private void initWithData() {
        List<String> sensitiveWords = getDefaultSensitiveWords();
        addSensitiveWords(sensitiveWords);
        log.info("违规词初始化完成，已添加{}个违规词", sensitiveWords.size());
    }

    /**
     * 获取默认违规词列表
     * @return 违规词列表
     */
    private List<String> getDefaultSensitiveWords() {
        return Arrays.asList(
                "暴力", "恐怖", "色情", "赌博", "毒品",
                "诈骗", "传销", "枪支", "弹药", "爆炸",
                "杀人", "自杀", "卖淫", "嫖娼", "吸毒",
                "贩毒", "走私", "洗钱", "诈骗", "黑客",
                "病毒", "木马", "钓鱼", "攻击", "入侵",
                "诈骗", "传销", "非法", "违法", "犯罪",
                "杀人", "伤害", "暴力", "血腥", "恐怖",
                "色情", "淫秽", "裸体", "性交", "做爱",
                "赌博", "赌场", "赌资", "赌局", "赌球",
                "毒品", "海洛因", "冰毒", "摇头丸", "大麻",
                "枪支", "手枪", "步枪", "冲锋枪", "机枪",
                "弹药", "子弹", "炸弹", "手雷", "地雷"
        );
    }
}