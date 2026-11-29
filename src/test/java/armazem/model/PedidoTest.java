package armazem.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class PedidoTest {

    private Armazem armazemComExemplo(Produto[] saida) {
        Armazem a = new Armazem("Central", "Av. Nazaré", 100, "Belém", 5000);
        Alimento arroz = new Alimento("Arroz 5 kg", "Arroz branco", 25.00, 5, 50, 5, 2,
                LocalDate.now().plusMonths(6), 20, "Grãos", false);
        Eletronico monitor = new Eletronico("Monitor 24 pol.", "Monitor LED", 800.00, 4, 10, 2, 5, 110, 12);
        a.adicionarProduto(arroz);
        a.adicionarProduto(monitor);
        saida[0] = arroz;
        saida[1] = monitor;
        return a;
    }

    @Test
    void exemploDoEnunciado() {
        Produto[] p = new Produto[2];
        Armazem a = armazemComExemplo(p);
        Pedido pedido = new Pedido(new Cliente("Maria Silva", "maria@email.com", "123456"), a);
        pedido.adicionarItem(p[0], 10);
        pedido.adicionarItem(p[1], 2);
        assertEquals(1943.00, pedido.getTotal(), 0.001);
        assertEquals(30, pedido.getTempoEspera());
    }

    @Test
    void finalizarBaixaEstoque() {
        Produto[] p = new Produto[2];
        Armazem a = armazemComExemplo(p);
        Pedido pedido = new Pedido(new Cliente("Maria Silva", "maria@email.com", "123456"), a);
        pedido.adicionarItem(p[0], 10);
        pedido.finalizar();
        assertEquals(40, p[0].getQuantidade());
        assertEquals(StatusPedido.FINALIZADO, pedido.getStatus());
        assertThrows(ValidacaoException.class, () -> pedido.adicionarItem(p[0], 1));
    }

    @Test
    void somaQuantidadeDeItemRepetido() {
        Produto[] p = new Produto[2];
        Armazem a = armazemComExemplo(p);
        Pedido pedido = new Pedido(new Cliente("Maria Silva", "maria@email.com", "123456"), a);
        pedido.adicionarItem(p[0], 3);
        pedido.adicionarItem(p[0], 4);
        assertEquals(1, pedido.getItens().size());
        assertEquals(7, pedido.getItens().get(0).getQuantidade());
    }

    @Test
    void pedidoVazioNaoFinaliza() {
        Armazem a = new Armazem("Central", "Av. Nazaré", 100, "Belém", 5000);
        Pedido pedido = new Pedido(new Cliente("Maria Silva", "maria@email.com", "123456"), a);
        assertThrows(ValidacaoException.class, pedido::finalizar);
    }

    @Test
    void capacidadeEhRespeitada() {
        Armazem a = new Armazem("Pequeno", "Rua Um", 1, "Belém", 100);
        Eletronico e = new Eletronico("Monitor", "x", 800, 10, 10, 1, 5, 220, 12); // 100 kg
        a.adicionarProduto(e);
        assertThrows(CapacidadeExcedidaException.class, () -> a.reabastecer(e.getCodigo(), 1, null));
    }

    @Test
    void validacoesRN01() {
        assertThrows(ValidacaoException.class, () -> new Cliente("Ab", "a@b.com", "123456"));
        assertThrows(ValidacaoException.class, () -> new Cliente("Abc", "sem-arroba", "123456"));
        assertThrows(ValidacaoException.class, () -> new Cliente("Abc", "a@b.com", "123"));
        assertThrows(ValidacaoException.class, () -> new Eletronico("Tv", "x", 10, 1, 1, 1, 1, 127, 12));
        assertThrows(ValidacaoException.class, () -> new Alimento("Leite", "x", 5, 1, 1, 1, 1,
                LocalDate.now().minusDays(1), 4, "Laticínios", true));
    }

    @Test
    void codigosSequenciais() {
        Produto[] p = new Produto[2];
        armazemComExemplo(p);
        assertEquals(1, p[0].getCodigo());
        assertEquals(2, p[1].getCodigo());
    }
}
