package br.com.boardverse.boardverse_backend.auditoria;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import lombok.RequiredArgsConstructor;

@Configuration
@RequiredArgsConstructor
public class AuditoriaWebConfig implements WebMvcConfigurer {

    private final UsuarioAuditoriaInterceptor usuarioAuditoriaInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(usuarioAuditoriaInterceptor).addPathPatterns("/v1/**");
    }
}
