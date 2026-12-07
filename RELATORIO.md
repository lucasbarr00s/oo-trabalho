UNIVERSIDADE DE BRASÍLIA · FCTE

# Controle de gastos pessoais

## Relatório técnico — Orientação por Objetos

Professor André Luiz Peron Martins Lanna · 2026/2

Relatório atualizado em 06/12/2026

### Identificação dos integrantes

| Integrante / responsabilidade | Matrícula |
| --- | --- |
| Lucas Vinicius Barros Campos — Modelagem | 242024280 |
| Tiago Paes Leme Azevedo — Conta | 252004236 |
| Davi Carneiro de Moura — Exceções | 241012187 |
| João Pedro de Sousa Jaime — Polimorfismo | 242004789 |
| Lucas Teodoro Nunes — Integração | 252032188 |

### 1. Objetivo e escopo

O projeto implementa uma aplicação de console para controlar receitas e despesas, classificá-las em categorias, manter o saldo atualizado e gerar extratos. O objetivo acadêmico é aplicar os conceitos de orientação por objetos em Java, utilizando somente a biblioteca padrão.

### 2. Organização do projeto

Os pacotes modelo, excecoes, validacao e util separam o domínio e seus serviços auxiliares. Os pacotes app e testes, acrescentados na integração, contêm a demonstração e os testes independentes. O diagrama UML revisado acompanha o relatório.

Base: commit 7c11fc236083af3d0b43c384d12931b2e32e67f4. A versão local dos 17 arquivos Java de base foi conferida pelos hashes de blob do GitHub. A compilação ocorreu com JDK 21, opção --release 17.


---

## 3. Mapa de conceitos — estrutura

| Conceito | Local no código e justificativa |
| --- | --- |
| Classes e objetos | Titular, Conta, Transacao, Receita e Despesa representam o domínio. Main.demonstrar() instancia e utiliza os objetos. |
| Pacotes | modelo, excecoes, validacao, util, app e testes separam responsabilidades. |
| Interface | Conta implementa RegistroTransacoes. Main.demonstrar() usa uma referência RegistroTransacoes para operar a conta. |
| Acesso private e public | Conta: titular, transacoes e saldo são privados; consultarSaldo() e getTransacoes() são públicos. A lista retornada é uma cópia. |
| Acesso protected e de pacote | Transacao: atributos e construtores protected permitem especialização. Verificador e conferir() têm acesso de pacote, restringindo o auxiliar aos testes. |
| Escopo estático e dinâmico | Transacao.proximoId e UtilFormatacao.moeda() são estáticos; Conta.saldo e os atributos de transações pertencem às instâncias. |
| Herança simples | Receita e Despesa estendem Transacao e chamam super(...). As exceções próprias estendem ControleGastosException, que estende Exception. |
| Exceções | ValidadorTransacao.validar() verifica nome/descrição, categoria e valor. Conta lança SaldoInsuficienteException antes de modificar o estado; Main.demonstrarErro() captura e verifica a exceção e a preservação do estado. |

### Decisões de projeto

BigDecimal representa os valores sem os erros binários típicos de double; compareTo() permite comparar valores de escalas diferentes. ArrayList conserva a ordem de registro. A Conta calcula o novo saldo antes de alterar a lista e usa o efeito polimórfico das transações. A Main coordena o roteiro, sem duplicar as regras financeiras.


---

## 4. Mapa de conceitos — polimorfismo

| Tipo | Local no código e justificativa |
| --- | --- |
| Sobrescrita | Receita.efeitoNoSaldo() e Despesa.efeitoNoSaldo() retornam efeitos positivo e negativo; getTipo() retorna o subtipo. Conta usa o método abstrato definido em Transacao. |
| Sobrecarga | Conta.extrato(), extrato(CategoriaTransacao) e extrato(LocalDate, LocalDate) permitem consultas distintas. Os construtores e UtilFormatacao.moeda() também são sobrecarregados. |
| Coerção | Main chama UtilFormatacao.moeda(100): o int é ampliado implicitamente para double. Conta.filtrarPorTipo() usa isInstance() e cast() para conversão verificada. |
| Inclusão | Conta mantém List<Transacao> com Receita e Despesa. Main usa RegistroTransacoes como referência de uma Conta. |
| Paramétrico | Relatorio<T extends Transacao> calcula total, maior e quantidade. Conta.filtrarPorTipo(Class<T>) devolve lista tipada. Main demonstra Relatorio<Despesa>. |

### 5. Demonstração e integração

Main reproduz as cinco inserções, exibe o extrato completo, atualiza a despesa do supermercado e remove a receita de honorários. Executa separadamente E1–E7, conferindo o tipo da exceção e o estado da conta. Também mostra os extratos filtrados e um relatório genérico.

A suíte TesteIntegracao utiliza apenas Java padrão, com casos independentes e código de saída não zero quando há falha. Verificador concentra as asserções de acesso de pacote. A Main retorna código de saída zero quando o roteiro obrigatório é bem-sucedido.

O uso de BigDecimal e os extratos filtrados por categoria e período são recursos adicionais previstos no enunciado. O bônus efetivo depende da avaliação do professor.


---

## 6. Roteiro de testes — resultados obrigatórios

| Caso / entrada | Resultado esperado | Obtido |
| --- | --- | --- |
| 1. Receita R$ 3.500,00 | Saldo 3.500,00 | 3.500,00 |
| 2. Despesa R$ 180,50 | Saldo 3.319,50 | 3.319,50 |
| 3. Despesa R$ 650,00 | Saldo 2.669,50 | 2.669,50 |
| 4. Receita R$ 800,00 | Saldo 3.469,50 | 3.469,50 |
| 5. Despesa R$ 119,90 | Saldo 3.349,60 | 3.349,60 |
| Atualizar 650 para 700 | Saldo 3.299,60 | 3.299,60 |
| Remover receita de 800 | Saldo 2.499,60 | 2.499,60 |
| E1: despesa de 5.000 | SaldoInsuficienteException | Correto |
| E2: valor -50 | ValorInvalidoException | Correto |
| E3: nome vazio | NomeInvalidoOuNuloException | Correto |
| E4: categoria nula | CategoriaNaoDefinidaException | Correto |
| E5: receita categoria LUZ | CategoriaNaoDefinidaException | Correto |
| E6: remover receita de 3.500 | SaldoInsuficienteException | Correto |
| E7: atualizar luz para 9.000 | SaldoInsuficienteException | Correto |

Todas as sete exceções foram tratadas sem alteração do saldo ou dos registros. Saldo final: R$ 2.499,60. A suíte completa teve 32 aprovações em 34 testes; dois testes adicionais de integridade de IDs falharam. Os detalhes das entradas, expectativas e resultados estão em ROTEIRO_TESTES.md e nos logs de execução.


---

## 7. Divisão de tarefas

| Responsabilidade | Escopo das atividades |
| --- | --- |
| Lucas Vinicius Barros Campos | Modelagem das classes, herança e atributos. |
| Tiago Paes Leme Azevedo | Conta, inserção, atualização, remoção e saldo. |
| Davi Carneiro de Moura | Hierarquia de exceções e validações. |
| João Pedro de Sousa Jaime | Extrato e cinco tipos de polimorfismo. |
| Lucas Teodoro Nunes | Main, testes, integração, revisão do README, relatório e UML. |

### 8. Limitações e próximos passos

O fluxo obrigatório foi validado. Entretanto, Conta.atualizarTransacao() aceita uma transação com ID diferente do solicitado; Conta.inserirTransacao() permite repetir o mesmo objeto e ID. A Main utiliza o construtor de atualização com o ID original. Recomenda-se validar a identidade e a unicidade antes de alterar o estado, com o tipo de exceção acordado pela equipe.

O armazenamento é em memória, conforme o escopo de console. Recomenda-se resolver as duas falhas e reexecutar os testes no checkout final. Os resultados deste relatório correspondem à base verificada e à versão local de integração, ainda não publicada no GitHub.

### 9. Autoria e ferramentas de apoio

Lucas Teodoro Nunes utilizou assistência de IA na preparação e revisão da Main, dos testes, da documentação e do UML. O uso de IA pelos demais integrantes ainda não foi confirmado. Cada integrante deve revisar e compreender o código apresentado.

### Referências

Enunciado: github.com/andrelanna/fga0158/blob/master/trabalhoPratico/README.md. Código-base: github.com/lucasbarr00s/oo-trabalho/tree/7c11fc236083af3d0b43c384d12931b2e32e67f4.
