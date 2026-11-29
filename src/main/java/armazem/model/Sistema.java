package armazem.model;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/** Raiz dos dados do sistema: usuários, armazéns e pedidos (RN10). */
public class Sistema implements Persistivel, Serializable {
    private final List<Usuario> usuarios = new ArrayList<>();
    private final List<Armazem> armazens = new ArrayList<>();
    private final List<Pedido> pedidos = new ArrayList<>();

    public List<Usuario> getUsuarios() { return new ArrayList<>(usuarios); }
    public List<Armazem> getArmazens() { return new ArrayList<>(armazens); }
    public List<Pedido> getPedidos() { return new ArrayList<>(pedidos); }

    public void cadastrarUsuario(Usuario usuario) {
        for (Usuario u : usuarios)
            if (u.getEmail().equalsIgnoreCase(usuario.getEmail()))
                throw new ValidacaoException("Já existe um usuário cadastrado com este e-mail.");
        usuarios.add(usuario);
    }

    public Usuario autenticar(String email, String senha) {
        for (Usuario u : usuarios) if (u.autenticar(email, senha)) return u;
        throw new ValidacaoException("E-mail ou senha incorretos.");
    }

    /** Cria o armazém e o associa ao gerente. */
    public Armazem cadastrarArmazem(GerenteArmazem gerente, String nome, String rua, int numero,
                                    String cidade, double capacidade) {
        if (gerente.getArmazem() != null)
            throw new ValidacaoException("Este gerente já possui um armazém cadastrado.");
        Armazem a = new Armazem(nome, rua, numero, cidade, capacidade);
        armazens.add(a);
        gerente.setArmazem(a);
        return a;
    }

    public void registrarPedido(Pedido pedido) { pedidos.add(pedido); }

    @Override
    public void salvar(String caminho) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(caminho))) {
            out.writeObject(this);
        }
    }

    /** Carrega do arquivo; se não existir (ou estiver corrompido), retorna um sistema vazio. */
    public static Sistema carregar(String caminho) {
        File f = new File(caminho);
        if (!f.exists()) return new Sistema();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(f))) {
            return (Sistema) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            return new Sistema();
        }
    }
}
