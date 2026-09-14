package com.petlife.base.common.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 分页返回对象
 * 兼容 Ant Design Pro 的分页格式
 * 
 * @author gp
 * @since 2023-11-01
 */
@Data
@Schema
@Accessors(chain = true)
public class PageResult<T> {

    /**
     * 当前页
     */
    @Schema(description = "当前页")
    private Long pageNum;

    /**
     * 每页的数量
     */
    @Schema(description = "每页的数量")
    private Long pageSize;

    /**
     * 总记录数
     */
    @Schema(description = "总记录数")
    private Long total;

    /**
     * 总页数
     */
    @Schema(description = "总页数")
    private Long pages;

    /**
     * 结果集
     */
    @Schema(description = "结果集")
    private List<T> list;
    //private List<T> records;

    /**
     * 是否为空
     */
    @Schema(description = "是否为空")
    private Boolean emptyFlag;

    /**
     * 兼容 Ant Design Pro 的分页数据字段
     * 当前页码（Ant Design Pro 格式）
     */
    @Schema(description = "当前页码，兼容 Ant Design Pro")
    private Long current;

    /**
     * 转换为 Ant Design Pro 格式的分页数据
     * 
     * @return 当前对象，便于链式调用
     */
    public PageResult<T> toAntDesignProFormat() {
        // 设置 Ant Design Pro 格式的字段
        this.current = this.pageNum;

        // 如果 emptyFlag 未设置，则根据 list 是否为空来设置
        if (this.emptyFlag == null) {
            this.emptyFlag = this.list == null || this.list.isEmpty();
        }

       // this.records = this.list;
        return this;
    }

    /**
     * 创建 Ant Design Pro 格式的分页数据
     * 
     * @param pageNum  当前页
     * @param pageSize 每页数量
     * @param total    总记录数
     * @param pages    总页数
     * @param list     数据列表
     * @return 分页结果对象
     */
    public static <T> PageResult<T> of(Long pageNum, Long pageSize, Long total, Long pages, List<T> list) {
        PageResult<T> pageResult = new PageResult<>();
        pageResult.setPageNum(pageNum);
        pageResult.setPageSize(pageSize);
        pageResult.setTotal(total);
        pageResult.setPages(pages);
        pageResult.setList(list);
        //pageResult.setRecords(list);
        pageResult.setEmptyFlag(list == null || list.isEmpty());

        // 自动转换为 Ant Design Pro 格式
        return pageResult.toAntDesignProFormat();
    }
}
