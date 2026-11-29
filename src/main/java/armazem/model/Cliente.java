package armazem.model;

public class Cliente extends Usuario {
    public Cliente() { super(); }

    public Cliente(String nome, String email, String senha) {
        super(nome, email, senha);
    }

    @Override
    public String getPerfil() { return "Cliente"; }
}
