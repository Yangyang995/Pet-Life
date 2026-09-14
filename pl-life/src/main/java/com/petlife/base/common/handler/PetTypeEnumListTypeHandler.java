package com.petlife.base.common.handler;

import com.petlife.base.common.domain.BaseEnum;
import com.petlife.life.front.module.pet.enums.PetTypeEnum;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * PetTypeEnum列表专用TypeHandler
 */
@MappedTypes(List.class)
@MappedJdbcTypes(org.apache.ibatis.type.JdbcType.VARCHAR)
public class PetTypeEnumListTypeHandler extends GenericEnumListTypeHandler<PetTypeEnum> {
    
    public PetTypeEnumListTypeHandler() {
        super(PetTypeEnum.class);
    }

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<PetTypeEnum> parameter, org.apache.ibatis.type.JdbcType jdbcType) throws SQLException {
        String value = BaseEnum.formatListToString(parameter);
        ps.setString(i, value);
    }

    @Override
    public List<PetTypeEnum> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String value = rs.getString(columnName);
        return BaseEnum.parseListFromString(value, PetTypeEnum.class);
    }

    @Override
    public List<PetTypeEnum> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String value = rs.getString(columnIndex);
        return BaseEnum.parseListFromString(value, PetTypeEnum.class);
    }

    @Override
    public List<PetTypeEnum> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String value = cs.getString(columnIndex);
        return BaseEnum.parseListFromString(value, PetTypeEnum.class);
    }
}