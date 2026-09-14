package com.petlife.base.common.handler;

import cn.hutool.core.util.StrUtil;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 字符串列表TypeHandler
 * 用于处理List<String>类型与数据库VARCHAR类型的转换
 * 
 * 数据库存储格式: "url1,url2,url3" (逗号分隔）
 * Java对象格式: List<String> ["url1", "url2", "url3"]
 * 
 * @author PetLife
 */
@MappedJdbcTypes(JdbcType.VARCHAR)
public class StringListTypeHandler extends BaseTypeHandler<List<String>> {

    /**
     * 分隔符
     */
    private static final String SEPARATOR = ",";

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<String> parameter, JdbcType jdbcType) throws SQLException {
        if (parameter == null || parameter.isEmpty()) {
            ps.setString(i, null);
            return;
        }
        
        String value = String.join(SEPARATOR, parameter);
        ps.setString(i, value);
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String value = rs.getString(columnName);
        return parseStringToList(value);
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String value = rs.getString(columnIndex);
        return parseStringToList(value);
    }

    @Override
    public List<String> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String value = cs.getString(columnIndex);
        return parseStringToList(value);
    }

    /**
     * 将字符串解析为列表
     * @param value 数据库中的字符串
     * @return 字符串列表
     */
    private List<String> parseStringToList(String value) {
        if (StrUtil.isBlank(value)) {
            return new ArrayList<>();
        }
        
        String[] parts = value.split(SEPARATOR);
        return new ArrayList<>(Arrays.asList(parts));
    }
}