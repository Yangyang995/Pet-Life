package com.petlife.base.common.domain;

import com.petlife.life.front.module.shop.module_comment.enums.ProductScoreEnums;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

/**
 * <p>
 * CommentPageParam
 * </p>
 * 评论分页参数
 * @author han
 * @Date 2026/3/27 15:27
 */
@EqualsAndHashCode
@ToString
@Data
public class CommentPageParam {

    @Schema(description = "是否查看 有图/视频(0-全部,1-图/视频)")
    private Integer hasImageOrVideo = 0;

    @Schema(description = "是否查看 追评(0-全部/1-有追评)")
    private Integer hasAppend = 0;

    @Schema(description = "排序方式 (0-全部/1-最新/时间倒序)")
    private Integer sortType = 0;

    @Schema(description = "评价分数(1-好评-5星/2-中评-3-4星/3-差评-1-2星)")
    private ProductScoreEnums score;

    @Schema(description = "页码(不能为空)", example = "1")
    @NotNull(message = "分页参数不能为空")
    private Long pageNum = 1L;

    @Schema(description = "每页数量(不能为空)", example = "10")
    @NotNull(message = "每页数量不能为空")
    @Max(value = 100, message = "每页最大为100")
    private Long pageSize = 10L;

    @Schema(description = "当前页码", example = "1")
    private Long current  = 1L;

    public Long getCurrent() {
        // 返回 current 和 pageNum 中的最大值
        return Math.max(current, pageNum);
    }

    public void setCurrent(Long current) {
        this.current = current;
        if (current != null) {
            this.pageNum = current;
        }
    }

    public Long getPageNum() {
        // 返回 pageNum 和 current 中的最大值
        return Math.max(pageNum, current);
    }

    public void setPageNum(Long pageNum) {
        this.pageNum = pageNum;
        if (pageNum != null) {
            this.current = pageNum;
        }
    }

}
