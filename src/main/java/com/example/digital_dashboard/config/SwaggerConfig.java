package com.example.digital_dashboard.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("大学生就业可视化数字大屏 API")
                        .version("1.0.0")
                        .description("提供就业数据仪表盘的 RESTful API，包括行业分布、人员变化、年龄分布、技能掌握、播放趋势、地区分布和中国地图数据。")
                        .contact(new Contact().name("Admin").email("admin@example.com"))
                        .license(new License().name("Apache 2.0").url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
