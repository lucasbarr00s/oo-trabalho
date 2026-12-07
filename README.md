# Trabalho de Orientação a Objetos — Controle de gastos

Sistema de controle financeiro pessoal em Java para gerenciar receitas, despesas e saldo de um titular. Objetivo: aplicar encapsulamento, herança, abstração, interfaces, polimorfismo e exceções.

## Diagrama UML

[Diagrama original do grupo](https://github.com/lucasbarr00s/oo-trabalho/blob/main/diagrama-uml.png)

A revisão de integração está em [docs/diagrama-uml-revisado.png](docs/diagrama-uml-revisado.png). Conferir com o grupo antes de substituir o original.

## Requisitos

JDK 17 ou superior; somente biblioteca padrão. Execute na raiz do repositório, após copiar os arquivos deste pacote. Este pacote contém apenas os arquivos da parte 5, não as classes dos demais integrantes.

### Windows (PowerShell)

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$fontes = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object FullName
javac --release 17 -encoding UTF-8 -d out $fontes
if ($LASTEXITCODE -ne 0) { throw "Falha na compilação" }
java -Dfile.encoding=UTF-8 -cp out controlegastos.app.Main
java -Dfile.encoding=UTF-8 -cp out controlegastos.testes.TesteIntegracao
```

### Linux / macOS

```bash
mkdir -p out
find src -name '*.java' -print > /tmp/oo-fontes.txt
javac --release 17 -encoding UTF-8 -d out @/tmp/oo-fontes.txt
java -Dfile.encoding=UTF-8 -cp out controlegastos.app.Main
java -Dfile.encoding=UTF-8 -cp out controlegastos.testes.TesteIntegracao
```

A Main reproduz as seções 4.1 a 4.3 do enunciado, incluindo o extrato e sete tentativas inválidas. O teste de integração retorna código 1 se houver falhas. O saldo esperado ao final é R$ 2.499,60.

## Estado de integração (06/12/2026)

Base: `7c11fc236083af3d0b43c384d12931b2e32e67f4`. Compilação com JDK 21 e `--release 17`, Main 7/7 exceções e saldo final R$ 2.499,60. Suíte: 32/34 aprovados. Os 17 arquivos Java da base foram conferidos pelos hashes de blob do GitHub; não houve clone direto por falha de DNS. Dois testes adicionais de unicidade/preservação de ID permanecem reprovados. Consulte `docs/INTEGRACAO.md`. O relatório requer confirmação dos integrantes e revisão final.

## Documentos

- `docs/RELATORIO.pdf`: relatório de cinco páginas para completar com nomes/matrículas e resultados finais.
- `docs/ROTEIRO_TESTES.md`: expectativas e resultados por caso.
- `docs/INTEGRACAO.md`: instruções de integração e checklist.
- `docs/execucao-main.txt` e `docs/execucao-testes.txt`: evidências da execução local.

Uso de IA: assistência na preparação da Main, testes, documentação e diagnóstico de integração; o grupo deve revisar, compreender e declarar o uso efetivo no relatório.

A classe auxiliar `Verificador` demonstra acesso de pacote no código de testes, sem expor suas funções na API pública.
