# Especificação (rascunho para revisão da dupla, 29/11/2026)

**Nome do projeto:** Pauta\
**Tema:** gestão de agência de marketing digital

## Problema
Uma agência pequena controla clientes, serviços contratados e cobranças em planilhas e conversas.
Cada serviço é cobrado de um jeito, o valor do mês é calculado à mão, faturas são esquecidas ou
duplicadas e ninguém sabe ao certo quem está em atraso.

## Objetivo
Um sistema de terminal que centraliza clientes e contratos, calcula o valor de cada serviço, gera
as faturas do mês, registra pagamentos e mostra inadimplência e receita, guardando tudo em arquivos.

## Requisitos funcionais
| ID | Requisito | Descrição |
|---|---|---|
| RF01 | Manter clientes | cadastrar, listar, buscar por nome ou documento, alterar e remover |
| RF02 | Criar contrato | vincular a um cliente, com data de início, dia de vencimento e um ou mais serviços |
| RF03 | Gerenciar serviços do contrato | adicionar e remover tráfego pago, social media ou site e ver o valor calculado |
| RF04 | Consultar e encerrar contratos | listar, detalhar e encerrar |
| RF05 | Gerar faturas do mês | criar as faturas de todos os contratos vigentes numa competência |
| RF06 | Registrar pagamento | baixar a fatura, calculando multa e juros se houver atraso |
| RF07 | Consultar faturas | filtrar por cliente, competência e situação |
| RF08 | Relatórios | inadimplência por cliente e receita (faturado e recebido) por competência |
| RF09 | Persistir dados | salvar a cada alteração e recarregar ao iniciar |

## Regras de negócio
| ID | Regra |
|---|---|
| RN01 | Documento obrigatório e único, com 11 (CPF) ou 14 (CNPJ) dígitos |
| RN02 | Cliente com contrato não pode ser removido |
| RN03 | Contrato tem ao menos um serviço; o último não pode ser removido |
| RN04 | Tráfego pago: o maior entre `verba × percentual` e a taxa mínima |
| RN05 | Social media: `posts por mês × valor por post` |
| RN06 | Site: valor total em N parcelas; a última absorve os centavos; depois dela, zero |
| RN07 | Serviço só é cobrado a partir do seu mês de início |
| RN08 | Uma fatura por contrato por competência, só para contrato vigente e com valor maior que zero |
| RN09 | Vencimento no dia escolhido (1 a 28) do mês seguinte à competência |
| RN10 | Atraso: multa de 2% mais juros de 1% ao mês, proporcionais aos dias (mês de 30 dias) |
| RN11 | Fatura paga não pode ser paga de novo; seus itens não mudam se o contrato mudar |
| RN12 | Contrato encerrado não gera fatura para meses posteriores ao encerramento |

Valores em `BigDecimal`, arredondados em 2 casas (`HALF_UP`).

## Menu
```
1 Clientes    → cadastrar · listar · buscar · alterar · remover
2 Contratos   → criar · listar · detalhar · adicionar serviço · remover serviço · encerrar
3 Faturas     → gerar do mês · listar/filtrar · registrar pagamento
4 Relatórios  → inadimplência · receita por competência
0 Sair
```

## Arquivos (pasta `dados/`)
`clientes.csv`, `contratos.csv`, `servicos.csv` (com coluna de tipo), `faturas.csv`,
`itens_fatura.csv`.
