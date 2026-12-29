package br.com.gestorinventario.model;

/**
 * Perfis de acesso previstos para os usuários do sistema.
 */
public enum PerfilUsuario {
    GERENTE("Gerente"),
    ATENDENTE_TECNICO("Atendente / Técnico"),
    ALMOXARIFE("Almoxarife");

    private final String descricao;

    PerfilUsuario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
