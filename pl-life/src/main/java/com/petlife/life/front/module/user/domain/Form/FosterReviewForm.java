package com.petlife.life.front.module.user.domain.Form;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
public class FosterReviewForm {
    /** 订单编号 */
    private Long orderNo;
    /** 服务评分（1-5） */
    private Integer serviceScore;
    /** 环境评分（1-5） */
    private Integer environmentScore;
    /** 沟通评分（1-5） */
    private Integer communicationScore;
    /** 评价内容 */
    private String comment;
    /** 评价图片URL列表（前端上传后返回的地址） */
    private List<MultipartFile> reviewPhotos;
}