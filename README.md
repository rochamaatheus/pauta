# Pauta

Sistema de terminal para **gestão de agência de marketing digital**: clientes, serviços (tráfego
pago, social media e sites), contratos e faturamento.

Trabalho final de Programação Orientada a Objetos I (Univille, 2026-2).
Equipe: **Matheus Silveira Rocha** e **Felipe Ortiz**.

> **Situação:** sistema completo (domínio, arquivos, regras e menus). Falta a página HTML de documentação.

## Requisitos
- JDK 21 ou mais recente
- Internet na primeira execução, para o Maven Wrapper baixar o Maven e os plugins

## Compilar e testar
| Linux e macOS | Windows |
|---|---|
| `./mvnw verify` | `mvnw.cmd verify` |

## Executar
```
java -jar target/pauta.jar
```
Os dados ficam na pasta `dados/`, ao lado de onde o comando foi executado, e são gravados a cada
alteração. Na primeira execução, se `dados/` ainda não existir, o sistema copia a base fictícia de
`dados-exemplo/` (4 clientes, 3 contratos e faturas de setembro e outubro de 2026). Para começar do
zero, rode com outra pasta: `java -jar target/pauta.jar minha-pasta`. Para voltar ao exemplo, apague
`dados/`.

## Estrutura
```
src/main/java/br/com/pauta/
├── model/         entidades e enums
├── repository/    leitura e escrita em arquivos
├── service/       regras de negócio
├── ui/            menus no terminal
└── exception/     exceções do domínio
src/test/java/     testes
dados-exemplo/     base fictícia para demonstração
docs/              especificação, diagrama UML e página de documentação
```

## Documentação
- [Especificação: problema, requisitos, regras e menu](docs/especificacao.md)
- [Diagrama de classes (rascunho)](docs/uml/diagrama.svg)

## Contribuição
Fluxo de trabalho e divisão da equipe em [CONTRIBUINDO.md](CONTRIBUINDO.md).
