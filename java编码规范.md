# 一、Java 项目规范

## 1.1 Java 项目命名规范

全部采用小写方式， 以中划线分隔。

```java
正例：`mall-management-system / order-service-client / user-api`

反例：`mall_management-system / mallManagementSystem / orderServiceClient`
```

## 1.2 方法参数规范

无论是 **[controller]()**，**[service]()**，**[dao]()** 亦或是其他 class的代码，每个方法最多 **5** 个参数，如果超出 **5** 个参数的话，要封装成 **[javabean]()** 对象。

- 方便他人调用，降低出错几率。尤其是当参数是同一种类型，仅仅依靠顺序区分，稍有不慎便是灾难性后果，而且排查起来也极其恶心。

## 1.3、代码目录结构

···

···

<!-- TOC -->

src                               源码目录
|-- common                            各个项目的通用类库
|-- config                            项目的配置信息
|-- constant                          全局公共常量
|-- handler                           全局处理器
|-- interceptor                       全局连接器
|-- listener                          全局监听器
|-- module                            各个业务(方便将来拆成微服务)
|-- |--- employee                         员工模块
|-- |--- role                             角色模块
|-- |--- login                            登录模块
|-- third                             三方服务，比如redis, oss，微信sdk等等
|-- util                              全局工具类
|-- Application.java                  启动类
<!-- TOC -->

## 1.4、common 目录规范

<!-- TOC -->

src 源码目录
|-- common 各个项目的通用类库
|-- |--- anno          通用注解，比如权限，登录等等
|-- |--- constant      通用常量，比如 ResponseCodeConst
|-- |--- domain        全局的 javabean，比如 BaseEntity,PageParamDTO 等
|-- |--- exception     全局异常，如 BusinessException
|-- |--- json          json 类库，如 LongJsonDeserializer，LongJsonSerializer
|-- |--- swagger       swagger 文档
|-- |--- validator     适合各个项目的通用 validator，如 CheckEnum，CheckBigDecimal 等
<!-- TOC -->

## 1.5、module 目录规范

module 目录里写项目的各个业务，每个业务一个独立的顶级文件夹，在文件里进行 mvc 的相关划分。 其中，domain 包里存放 entity, dto, vo，bo 等 javabean 对象，service 包里存放 service 接口，service/impl 里存放 service 实现类，controller 里存放 controller 类，mapper 里存放 mapper 接口，mapper/xml 里存放 mapper.xml 文件。

<!-- TOC -->

src
|-- module                         所有业务模块
|-- |-- role                          角色模块
|-- |-- |--RoleController.java              controller
|-- |-- |--RoleConst.java                   role相关的常量
|-- |-- |--RoleService.java                 service
|-- |-- |--RoleDao.java                     dao
|-- |-- |--domain                           domain
|-- |-- |-- |-- RoleEntity.java                  表对应实体
|-- |-- |-- |-- RoleForm.java                     请求Form对象
|-- |-- |-- |-- RoleVO.java                      返回对象
|-- |-- employee                      员工模块
|-- |-- login                         登录模块
|-- |-- email                         邮件模块
|-- |-- ....                        
<!-- TOC -->

## 二、MVC 规范



## 三、javabean规范
```js
/domain/
|---entity                               数据库对应子包
|---|---EnterpriseEntity.java                企业实体类
|---form                                 表单子包
|---|---EnterpriseCreateForm.java            增加企业表单
|---|---EnterpriseQueryForm.java             查询企业列表表单
|---|---EnterpriseUpdateForm.java            更新企业表单
|---vo                                    返回前端对象子包
|---|---EnterpriseVO.java                    企业列表对象

```
