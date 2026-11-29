package armazem.model;

import java.io.Serializable;

/** Superclasse abstrata de Cliente e GerenteArmazem. */
public abstract class Usuario implements Serializable {
    private String nome;
    private String email;
    private String senha;

    public Usuario() { }

    public Usuario(String nome, String email, String senha) {
        setNome(nome);
        setEmail(email);
        setSenha(senha);
    }

    public String getNome() { return nome; }
    public String getEmail() { return email; }

    public void setNome(String nome) {
        if (nome == null || nome.trim().length() < 3)
            throw new ValidacaoException("O nome deve ter no mínimo 3 caracteres.");
        this.nome = nome.trim();
    }

    public void setEmail(String email) {
        if (email == null || !email.contains("@"))
            throw new ValidacaoException("O e-mail deve conter \"@\".");
        this.email = email.trim().toLowerCase();
    }

    public void setSenha(String senha) {
        if (senha == null || senha.length() < 6)
            throw new ValidacaoException("A senha deve ter no mínimo 6 caracteres.");
        this.senha = senha;
    }

    public boolean autenticar(String email, String senha) {
        return this.email.equalsIgnoreCase(email == null ? "" : email.trim()) && this.senha.equals(senha);
    }

    public abstract String getPerfil();

    @Override
    public String toString() {
        return nome + " (" + getPerfil() + ")";
    }
}
