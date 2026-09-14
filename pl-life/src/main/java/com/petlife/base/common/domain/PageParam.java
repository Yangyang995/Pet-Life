package com.petlife.base.common.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.hibernate.validator.constraints.Length;

import java.util.List;

/**
 * 分页基础参数
 * 兼容 Ant Design Pro 的分页格式
 * @author gp
 * @since 2023-11-01
 */
@EqualsAndHashCode
@ToString
@RequiredArgsConstructor
public class PageParam {

    // Getter 和 Setter 方法
    @Setter
    @Getter
    @Schema(description = "是否查询总条数")
    protected Boolean searchCount;
    
    @Schema(description = "页码(不能为空)", example = "1")
    @NotNull(message = "分页参数不能为空")
    private Long pageNum = 1L;
    
    @Setter
    @Getter
    @Schema(description = "每页数量(不能为空)", example = "10")
    @NotNull(message = "每页数量不能为空")
    @Max(value = 500, message = "每页最大为500")
    private Long pageSize = 10L;
    
    @Schema(description = "当前页码(Ant Design Pro 格式)", example = "1")
    private Long current  = 1L;
    
    @Setter
    @Getter
    @Schema(description = "排序字段集合")
    @Size(max = 10, message = "排序字段最多10")
    @Valid
    private List<SortItem> sortItemList;

    /**
     * 获取当前页码(Ant Design Pro 格式)
     * @return 当前页码
     */
    public Long getCurrent() {
        // 返回 current 和 pageNum 中的最大值
        return Math.max(current, pageNum);
    }

    /**
     * 设置当前页码(Ant Design Pro 格式)
     * 同时更新 pageNum 字段以保持同步
     * @param current 当前页码
     */
    public void setCurrent(Long current) {
        this.current = current;
        if (current != null) {
            this.pageNum = current;
        }
    }

    /**
     * 获取页码
     * @return 页码
     */
    public Long getPageNum() {
        // 返回 pageNum 和 current 中的最大值
        return Math.max(pageNum, current);
    }

    /**
     * 设置页码
     * 同时更新 current 字段以保持同步
     * @param pageNum 页码
     */
    public void setPageNum(Long pageNum) {
        this.pageNum = pageNum;
        if (pageNum != null) {
            this.current = pageNum;
        }
    }

    /**
     * 排序DTO类
     */
    @Data
    public static class SortItem {

        @Schema(description = "true正序|false倒序")
        @NotNull(message = "排序规则不能为空")
        private Boolean isAsc;

        @Schema(description = "排序字段")
        @NotBlank(message = "排序字段不能为空")
        @Length(max = 30, message = "排序字段最多30")
        private String column;
    }
}