package com.petlife.base.common.handler;

import com.petlife.base.common.domain.BaseEnum;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.List;

/**
 * 通用枚举列表TypeHandler
 * 支持任何实现BaseEnum接口的枚举列表类型
 */
@MappedTypes(List.class)
@MappedJdbcTypes(JdbcType.VARCHAR)
public class GenericEnumListTypeHandler<E extends Enum<E> & BaseEnum> extends BaseTypeHandler<List<E>> {
    
    private final Class<E> enumClass;
    
    @SuppressWarnings("unchecked")
    public GenericEnumListTypeHandler() {
        // 通过反射获取泛型参数类型
        Type superClass = getClass().getGenericSuperclass();
        if (superClass instanceof ParameterizedType) {
            Type[] typeArgs = ((ParameterizedType) superClass).getActualTypeArguments();
            if (typeArgs.length > 0 && typeArgs[0] instanceof Class) {
                this.enumClass = (Class<E>) typeArgs[0];
                return;
            }
        }
        throw new IllegalArgumentException("无法确定枚举类型，请使用GenericEnumListTypeHandler(Class<E> enumClass)构造函数");
    }
    
    public GenericEnumListTypeHandler(Class<E> enumClass) {
        this.enumClass = enumClass;
    }

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<E> parameter, JdbcType jdbcType) throws SQLException {
        String value = BaseEnum.formatListToString(parameter);
        ps.setString(i, value);
    }

    @Override
    public List<E> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String value = rs.getString(columnName);
        return BaseEnum.parseListFromString(value, enumClass);
    }

    @Override
    public List<E> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String value = rs.getString(columnIndex);
        return BaseEnum.parseListFromString(value, enumClass);
    }

    @Override
    public List<E> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String value = cs.getString(columnIndex);
        return BaseEnum.parseListFromString(value, enumClass);
    }
}
