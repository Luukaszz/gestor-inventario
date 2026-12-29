package br.com.gestorinventario.model;

/**
 * Representa um usuário autenticado do sistema com controle de permissões por perfil.
 */
public class Usuario {
    private int id;
    private String nome;
    private String login;
    private String senha;
    private PerfilUsuario perfil;

    public Usuario() {
    }

    public Usuario(int id, String nome, String login, String senha, PerfilUsuario perfil) {
        this.id = id;
        this.nome = nome;
        this.login = login;
        this.senha = senha;
        this.perfil = perfil;
    }

    /**
     * Somente o perfil Gerente possui permissão para excluir produtos (RNF004 / RN06).
     */
    public boolean podeExcluirProdutos() {
        return perfil == PerfilUsuario.GERENTE;
    }

    public boolean podeGerenciarUsuarios() {
        return perfil == PerfilUsuario.GERENTE;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public PerfilUsuario getPerfil() {
        return perfil;
    }

    public void setPerfil(PerfilUsuario perfil) {
        this.perfil = perfil;
    }

    @Override
    public String toString() {
        return nome + " (" + (perfil != null ? perfil.getDescricao() : "Sem perfil") + ")";
    }
}
