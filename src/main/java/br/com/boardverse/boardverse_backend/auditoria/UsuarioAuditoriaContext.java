package br.com.boardverse.boardverse_backend.auditoria;

public final class UsuarioAuditoriaContext {

    public static final String SISTEMA = "SISTEMA";
    public static final String ADMIN = "ADMIN";

    private static final ThreadLocal<String> USUARIO = new ThreadLocal<>();

    private UsuarioAuditoriaContext() {
    }

    public static void definir(String usuario) {
        USUARIO.set(usuario);
    }

    public static String atual() {
        String usuario = USUARIO.get();
        return usuario != null ? usuario : SISTEMA;
    }

    public static void limpar() {
        USUARIO.remove();
    }
}
