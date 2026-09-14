#FROM openjdk:17-jdk-slim
FROM crpi-uq760qtokjltyyy2.cn-beijing.personal.cr.aliyuncs.com/pet-life/pet-life12138:openjdk17


# 避免交互模式
ENV DEBIAN_FRONTEND=noninteractive \
    FONTCONFIG_PATH=/etc/fonts


# 设置工作目录
WORKDIR /app

# 复制打包后的jar包到镜像中（对应云效流水线中Maven打包的产物路径）
COPY ./pl-life/target/*.jar app.jar

# 暴露项目端口（与SpringBoot配置的server.port一致）
EXPOSE 8085

# 启动命令
ENTRYPOINT ["java", \
            "-jar", \
            "-Duser.timezone=Asia/Shanghai", \
            "-Dfile.encoding=UTF-8", \
            "-Dsun.java2d.fontpath=/usr/share/fonts", \
            "-Djava.awt.fonts=/usr/share/fonts", \
            "-XX:+UseContainerSupport", \
            "-XX:MaxRAMPercentage=75.0", \
            "app.jar"]

