package com.petlife.life.front.module.user.domain.entity;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.core.handlers.MybatisEnumTypeHandler;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.petlife.life.front.module.user.enums.reviewStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.apache.tika.config.Field;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class AuthRecord {
    private Long id;
    private Long userId;
    private String realName;
    private String idCard;
    private Integer gender;
    private Date birthday;
    private String address;
    private reviewStatusEnum status;
    /**
     * 使用MyBatis-Plus的JacksonTypeHandler来处理pictureUrl字段的JSON序列化和反序列化
     * 当从数据库读取数据时，JacksonTypeHandler会自动将JSON字符串转换为List<String>
     * 当向数据库写入数据时，JacksonTypeHandler会自动将List<String>转换为JSON字符串
     *
     * @TableField注解的value属性指定数据库字段名为"picture_url"
     * typeHandler属性指定使用JacksonTypeHandler来处理该字段的类型转换
     */
    private String pictureUrl;
    @JsonIgnore
    public List<String> getPictureUrlList() {
        if (this.pictureUrl == null) {
            return new ArrayList<>();
        }
        return JSONUtil.toList(this.pictureUrl, String.class);
    }

    public void setPictureUrlList(List<String> pictureUrl) {
        this.pictureUrl = JSONUtil.toJsonStr(pictureUrl);
    }
    private LocalDateTime pendTime;
    private LocalDateTime passTime;
    private String email;
    private String account;
    private String avatar;
    private String username;
    @TableField(exist = false)
    private Integer userStatus;
}
