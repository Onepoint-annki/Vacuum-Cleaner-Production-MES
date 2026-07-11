package com.shiyou.mes.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("吸尘器生产 MES 系统接口文档")
                        .version("1.0.0")
                        .description("参考老师 ems 框架完成的课程项目，包含登录认证、员工、设备、物料、工序、工单、生产报工、质检和入库等模块。先调用 /auth/login 获取 token，再点击 Authorize 填写 token。"))
                .addSecurityItem(new SecurityRequirement().addList("Authorization"))
                .components(new Components()
                        .addSecuritySchemes("Authorization", new SecurityScheme()
                                .name("Authorization")
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("登录成功后复制返回的 token，填入这里，Swagger 会自动添加 Bearer 前缀")));
    }

    @Bean
    public GroupedOpenApi mesApi() {
        return GroupedOpenApi.builder()
                .group("MES 业务接口")
                .pathsToMatch("/**")
                .packagesToScan("com.shiyou.mes.controller")
                .build();
    }
}
