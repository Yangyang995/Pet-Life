package com.petlife.life.front.module.shop.module_product.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.petlife.life.front.module.shop.module_product.domain.entity.ProductTypeEntity;
import com.petlife.life.front.module.shop.module_product.mapper.ProductTypeMapper;
import com.petlife.life.front.module.shop.module_product.service.IProductTypeService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * ProductTypeServiceImpl
 * </p>
 *
 * @author han
 * @since 2025/11/13
 */
@Service
public class ProductTypeServiceImpl extends ServiceImpl<ProductTypeMapper, ProductTypeEntity> implements IProductTypeService {
}
