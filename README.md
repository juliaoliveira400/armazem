# Projeto Armazém — Programação 2 (CESUPA)

Sistema de gestão de armazém em Java com interface JavaFX, para dois perfis: **Gerente do Armazém** e **Cliente**.

## Requisitos
- JDK 21 ou superior
- Maven 3.8+ (o JavaFX é baixado automaticamente pelo Maven)

## Como executar
```bash
mvn clean javafx:run
```
Para rodar os testes do modelo (inclui o exemplo do enunciado: R$ 1.943,00 e 30 min):
```bash
mvn test
```
Os dados são gravados em `dados_armazem.ser` (na pasta de execução) e recarregados ao iniciar (RN10).

## Como usar
1. Cadastre um usuário **Gerente** (tela de login → escolha o perfil → Cadastrar) e entre.
2. Aba **Armazém**: cadastre nome, endereço e capacidade.
3. Aba **Produtos**: cadastre Alimentos, Bebidas e Eletrônicos (o formulário muda conforme o tipo), edite, remova, reabasteça e clique em **Salvar alterações**. Vencidos aparecem em vermelho e estoque baixo em amarelo.
4. Saia e cadastre um **Cliente**: escolha o armazém, adicione produtos ao pedido, veja total e tempo de espera e finalize.

## Estrutura
```
src/main/java/armazem/
├── Main.java
├── model/        (sem dependência de JavaFX)
└── controller/   (telas JavaFX + controladores)
docs/diagrama.puml   (UML de classes em PlantUML)
src/test/            (testes JUnit do modelo)
```

## Conceitos de POO aplicados
| Conceito | Onde |
|---|---|
| Abstração / herança multinível | `Produto` → `ProdutoPerecivel` → `Alimento`/`Bebida`; `Produto` → `Eletronico`; `Usuario` → `Cliente`/`GerenteArmazem` |
| Polimorfismo | `calcularTaxaManuseio()`, `exibirDetalhes()`, `isVencido()`, `getTipo()` |
| Sobrecarga | `reabastecer(int)` e `reabastecer(int, LocalDate)` |
| Interfaces | `Fragil`, `GerenciavelEstoque`, `Persistivel` |
| Composição | `Armazem`→`Endereco`, `Pedido`→`ItemPedido` |
| Agregação | `Armazem`→`Produto`, `ItemPedido`→`Produto`, `Pedido`→`Cliente`/`Armazem`, `GerenteArmazem`→`Armazem` |

## UML
Arquivo `docs/diagrama.puml`. Renderize em https://www.plantuml.com/plantuml ou com a extensão PlantUML do VS Code, e exporte a imagem para a entrega.

