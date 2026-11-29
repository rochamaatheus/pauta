# Como trabalhamos

## Prazo
Entrega: **terça, 01/12/2026, até 23h**. Meta interna: entregar até 18h.

## Divisão
| Frente | Matheus | Felipe |
|---|---|---|
| Código | domínio (`model`) e arquivos (`repository`) | regras (`service`) e menus (`ui`) |
| Entrega | publicação no GitHub e Pages | documentação HTML e teste no Windows |
| Juntos | requisitos, UML, revisão cruzada e ensaio | |

As duas pessoas precisam saber explicar **qualquer** parte na apresentação.

## Etapas
- [ ] Requisitos e diagrama aprovados pela equipe
- [ ] Domínio e exceções
- [ ] Persistência em arquivos
- [ ] Regras de negócio e relatórios
- [ ] Menus e dados de exemplo
- [ ] Revisão, testes e execução a partir de um clone limpo
- [ ] Documentação HTML e UML final
- [ ] Publicação e entrega
- [ ] Ensaio da apresentação

## Git
1. A `main` deve sempre compilar.
2. Um branch por tarefa: `feat/clientes`, `fix/multa`, `docs/uml`.
3. Commits pequenos em português, com prefixo `feat:`, `fix:`, `docs:`, `test:` ou `chore:`.
4. Pull request para a `main`, revisado pela outra pessoa.
5. Antes de abrir o pull request: `./mvnw verify`.

## Padrões de código
- Java 21, UTF-8, 4 espaços.
- Domínio em português, sem acentos nos identificadores.
- Dependências em um sentido só: `ui → service → repository → model`.
- Atributos privados; validação no construtor; sem setter desnecessário.
- Valores em dinheiro com `BigDecimal`, 2 casas, `HALF_UP`.
- Nenhuma dependência externa na aplicação (JUnit só nos testes).
- Nenhum dado real de pessoas ou empresas nos exemplos.
- Mudou uma classe ou relacionamento? Atualize `docs/uml/diagrama.puml`.
