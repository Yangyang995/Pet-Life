package com.petlife.life.front.module.travel.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.petlife.life.front.module.travel.domain.entity.ProductReviewEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.math.BigDecimal;
import java.util.List;

@Mapper
public interface ProductReviewMapper extends BaseMapper<ProductReviewEntity> {

    @Select("SELECT AVG(rating) FROM t_product_review WHERE product_id = #{productId} AND is_deleted = 0 AND parent_id IS NULL")
    BigDecimal getAverageRatingByProductId(@Param("productId") Long productId);

    @Select("SELECT COUNT(*) FROM t_product_review WHERE product_id = #{productId} AND is_deleted = 0 AND parent_id IS NULL")
    Long getTotalCountByProductId(@Param("productId") Long productId);

    @Select("SELECT COUNT(*) FROM t_product_review WHERE product_id = #{productId} AND is_deleted = 0 AND parent_id IS NULL AND rating = #{rating}")
    Long getCountByRating(@Param("productId") Long productId, @Param("rating") Integer rating);

    @Select("SELECT * FROM t_product_review WHERE product_id = #{productId} AND is_deleted = 0 AND parent_id IS NULL ORDER BY create_time DESC LIMIT #{offset}, #{limit}")
    List<ProductReviewEntity> getMainReviewsByProductId(@Param("productId") Long productId, @Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT * FROM t_product_review WHERE parent_id = #{parentId} AND is_deleted = 0 ORDER BY create_time ASC")
    List<ProductReviewEntity> getAppendReviewsByParentId(@Param("parentId") Long parentId);

    @Select("SELECT * FROM t_product_review WHERE order_id = #{orderId} AND user_id = #{userId} AND parent_id IS NULL ORDER BY create_time DESC LIMIT 1")
    ProductReviewEntity getMainReviewByOrderIdAndUserId(@Param("orderId") Long orderId, @Param("userId") Long userId);
}