package com.petlife.base.config;

import org.springframework.context.annotation.ImportSelector;
import org.springframework.core.type.AnnotationMetadata;

public class MyImportSelector  implements ImportSelector {
    /**
     * 自定义导入选择器 例子：导入 MyConfig 类和 MyConfig2 类
     * 可以在项目结束之后，根据需要导入其他的配置类。
     */
    public String [] myImports = {"com.petlife.base.config.MyConfig","com.petlife.base.config.MyConfig2"};
    @Override
    public String[] selectImports(AnnotationMetadata importingClassMetadata) {
        return myImports;
    }
}
