package br.com.boardverse.boardverse_backend.auditoria;

import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.HandlerMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class UsuarioAuditoriaInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        UsuarioAuditoriaContext.definir(resolverUsuario(request));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UsuarioAuditoriaContext.limpar();
    }

    @SuppressWarnings("unchecked")
    private String resolverUsuario(HttpServletRequest request) {
        Object atributo = request.getAttribute(HandlerMapping.URI_TEMPLATE_VARIABLES_ATTRIBUTE);
        if (atributo instanceof Map<?, ?> variaveis && variaveis.get("clienteId") != null) {
            return "CLIENTE#" + ((Map<String, String>) variaveis).get("clienteId");
        }
        if ("POST".equalsIgnoreCase(request.getMethod()) && request.getRequestURI().matches(".*/v1/cliente/?$")) {
            return "CLIENTE#novo";
        }
        return UsuarioAuditoriaContext.ADMIN;
    }
}
