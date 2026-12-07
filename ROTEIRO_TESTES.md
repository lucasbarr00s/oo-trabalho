# Roteiro de testes — 06/12/2026

Base reconstruída localmente a partir do commit `7c11fc2`. Entradas detalhadas em `TesteIntegracao.java`; a Main reproduz o enunciado.

| Nº | Caso | Entrada | Resultado esperado | Resultado obtido |
|---:|---|---|---|---|
| 1 | Conta nova | Conta sem movimentações | Saldo 0 e lista vazia | Aprovado |
| 2 | 4.1 - Cinco insercoes e saldos intermediarios | 3500 receita; 180,50 despesa; 650 despesa; 800 receita; 119,90 despesa | Cinco saldos: 3500; 3319,50; 2669,50; 3469,50; 3349,60 | Aprovado |
| 3 | 4.2 - Atualizacao preserva ID e posicao | Despesa de mercado 650 → 700 | Valor 700 e ID/posição preservados; saldo 3299,60 | Aprovado |
| 4 | 4.2 - Remocao preserva ordem e saldo | Remover honorários de 800 após atualização | IDs restantes na ordem; saldo 2499,60 | Aprovado |
| 5 | E1 - Saldo insuficiente | Despesa 5000 (transporte) | SaldoInsuficienteException; estado intacto | Aprovado |
| 6 | E2 - Valor negativo | Despesa -50 | ValorInvalidoException; estado intacto | Aprovado |
| 7 | E3 - Nome vazio | Nome vazio; 20 | NomeInvalidoOuNuloException; estado intacto | Aprovado |
| 8 | E4 - Categoria nula | Categoria nula; 40 | CategoriaNaoDefinidaException; estado intacto | Aprovado |
| 9 | E5 - Categoria incompativel | Receita com categoria LUZ; 100 | CategoriaNaoDefinidaException; estado intacto | Aprovado |
| 10 | E6 - Remocao recusada | Remover receita 3500 | SaldoInsuficienteException; estado intacto | Aprovado |
| 11 | E7 - Atualizacao recusada | Despesa luz 180,50 → 9000 | SaldoInsuficienteException; estado intacto | Aprovado |
| 12 | Valor zero | Receita de 0 | ValorInvalidoException | Aprovado |
| 13 | Descricao com espacos | Descrição apenas espaços | NomeInvalidoOuNuloException | Aprovado |
| 14 | Ordem: nome antes de categoria e valor | Nome nulo, categoria nula, valor -1 | Nome antes de categoria/valor | Aprovado |
| 15 | Ordem: categoria antes de valor | Nome válido, categoria nula, valor -1 | Categoria antes de valor | Aprovado |
| 16 | Ordem: valor antes de saldo | Despesa 0 em conta vazia | Valor antes de saldo | Aprovado |
| 17 | Remover despesa devolve valor | Remover despesa luz 180,50 | Saldo 3530,10 | Aprovado |
| 18 | Saldo pode chegar a zero | Receita 100 e despesa 100 | Saldo zero | Aprovado |
| 19 | IDs nao reutilizados apos remocao | Nova receita 10 após remover honorários | Novo ID maior que anterior | Aprovado |
| 20 | Lista retornada nao altera a conta | Limpar lista obtida por getTransacoes() | Lista externa não altera conta | Aprovado |
| 21 | Atualizacao invalida preserva conta | Atualizar valor da luz para -1 | ValorInvalidoException; estado intacto | Aprovado |
| 22 | Extrato completo: ordem, valores e saldos acumulados | Cinco operações do cenário 4.1 | Cinco linhas e saldos acumulados | Aprovado |
| 23 | Extrato apos atualizacao e remocao | Atualização e remoção do cenário 4.2 | Saldo 2499,60; sem receita removida | Aprovado |
| 24 | Extrato por categoria | Categoria LUZ | Somente categoria LUZ; saldo acumulado | Aprovado |
| 25 | Extrato por periodo: limites inclusivos | Datas 01, 02 e 03/10; filtrar 01–02/10 | Datas início/fim incluídas | Aprovado |
| 26 | Polimorfismo: sobrescrita e inclusao | Receita 100 e despesa 20 | Receita positiva; despesa negativa; tipos corretos | Aprovado |
| 27 | Polimorfismo: sobrecarga e coercao | Receita com int 100; moeda(100) | int para double e formatação | Aprovado |
| 28 | Polimorfismo parametrico: filtro e relatorio | Filtrar receitas/despesas do cenário inicial | Despesas 950,40; receitas 4300; quantidades | Aprovado |
| 29 | Extrato de conta vazia | Conta vazia | Saldo final zero | Aprovado |
| 30 | Centavos sem erro de arredondamento | Receitas 0,10 e 0,20 | 0,10 + 0,20 = 0,30 | Aprovado |
| 31 | ID da atualizacao deve corresponder ao ID solicitado | Atualizar ID da luz com objeto de outro ID | Preservar ID ou rejeitar sem alterar estado | Falhou: Atualizacao alterou identificador existente |
| 32 | Remover ID inexistente | ID -1 | TransacaoNaoEncontradaException; estado intacto | Aprovado |
| 33 | Atualizar ID inexistente | ID -1, despesa válida de 10 | TransacaoNaoEncontradaException; estado intacto | Aprovado |
| 34 | Inserção repetida não pode duplicar ID | Inserir novamente a mesma receita | Recusar sem alterar estado | Falhou: inserção repetida alterou a conta ou duplicou ID |

**Resultado: 32/34.** Todos os casos E1–E7 passaram, inclusive preservação do estado. Os dois testes adicionais de ID permanecem reprovados. Compilação com JDK 21 usando `--release 17`; execução local sobre os 17 arquivos Java do commit verificados por hash. Não houve execução no servidor do GitHub.
