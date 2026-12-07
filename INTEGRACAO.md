# Integração — parte 5

1. Atualizar a main local: `git switch main` e `git pull --ff-only origin main` (preservar trabalho local; não forçar).
2. Criar `git switch -c feat/main-testes-documentacao`.
3. Extrair o ZIP em pasta temporária e copiar `src/controlegastos/app`, `src/controlegastos/testes`, e `docs`; mesclar o README, preservando contribuições novas. Não copiar sobre classes de modelo, validação ou exceções.
4. Compilar e executar conforme README. Conferir saídas e comparar com os arquivos de evidência.
5. Comunicar as duas falhas de integridade dos IDs (atualização divergente e inserção repetida); aplicar as correções somente com alinhamento do grupo. Atualizar os resultados da suíte após as correções reais.
6. Completar nomes e matrículas, revisar mapa de conceitos, confirmar autoria, atualizar UML e relatório PDF, conferir roteiro de testes.
7. Conferir `git status` e `git diff`; adicionar apenas os arquivos de sua responsabilidade. Commit sugerido: `feat: adiciona demonstracao, testes e documentacao`. Enviar a branch com `git push -u origin feat/main-testes-documentacao` e abrir PR.
8. Após revisão e merge, fazer build a partir de checkout limpo. Preparar ZIP único do trabalho completo contendo código, README, UML, relatório (3–5 páginas) e roteiro de testes. Excluir `out`, `.git` e temporários.

## Apresentação (até 10 minutos para o grupo)

Pessoa 5: demonstrar Main, saldo após cinco transações, atualização/remoção e extrato, sete exceções tratadas e conferência final. Mostrar testes e explicar `BigDecimal.compareTo`, interface `RegistroTransacoes`, tratamento de exceções e preservação de estado. Não apresentar os casos pendentes como aprovados.

## Bloqueios

Não houve alterações remotas. A pasta Drive retornou 404 em 06/12. A clonagem falhou por DNS, mas os 17 arquivos Java locais da base conferem com os hashes de blob do commit 7c11fc2. Compilação e execução realizadas em JDK 21 com --release 17. Confirmar em checkout limpo antes da entrega.

## Pendências técnicas para os responsáveis

- Conta.atualizarTransacao: rejeitar ID divergente antes de alterar saldo/lista, ou criar substituição preservando o ID original. A Main já usa o construtor com o ID existente.
- Conta.inserirTransacao: rejeitar ID duplicado antes de alterar saldo/lista. Definir com a equipe o tipo de exceção e documentar a decisão.
- Não substituir as classes dos colegas sem revisão.
- Confirmar nomes e matrículas, autoria e uso de ferramentas de IA; atualizar o relatório após a correção e rerodar a suíte.
