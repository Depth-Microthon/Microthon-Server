package com.microthon.global.config;

import com.microthon.global.security.LoginCookie;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** API 문서 설정 */
@Configuration
public class OpenApiConfig {

  private static final String LOGIN_SESSION = "loginSession";

  @Bean
  public OpenAPI openApi() {
    return new OpenAPI()
        .info(new Info().title("마이크로톤 API").version("v1"))
        .components(
            new Components()
                .addSecuritySchemes(
                    LOGIN_SESSION,
                    new SecurityScheme()
                        .type(SecurityScheme.Type.APIKEY)
                        .in(SecurityScheme.In.COOKIE)
                        .name(LoginCookie.NAME)))
        .addSecurityItem(new SecurityRequirement().addList(LOGIN_SESSION));
  }
}
