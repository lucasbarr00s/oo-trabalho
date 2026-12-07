# Trabalho de Orientação a Objetos — Controle de gastos

Sistema de controle financeiro pessoal em Java para gerenciar receitas, despesas e saldo de um titular. Objetivo: aplicar encapsulamento, herança, abstração, interfaces, polimorfismo e exceções.

## Diagrama UML

[Diagrama original do grupo](https://github.com/lucasbarr00s/oo-trabalho/blob/main/diagrama-uml.png)

A revisão de integração está em [docs/diagrama-uml-revisado.png](docs/diagrama-uml-revisado.png). A revisão acompanha a entrega acadêmica.

## Requisitos

JDK 17 ou superior; somente biblioteca padrão. Execute na raiz do repositório.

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

Validacao final: compilacao com JDK 21 e --release 17. Main com 7/7 excecoes corretas e saldo final de R$ 2.499,60. Suite de integracao: 34/34 testes aprovados, sem falhas. Os problemas de integridade dos IDs foram corrigidos e validados.

Versão do código: `3e46099853d2e23e0e2034498d15e4af2d3f8cd3` (main).

## Documentos

- `docs/ROTEIRO_TESTES.md`: expectativas e resultados por caso.
- `docs/INTEGRACAO.md`: registro da integração e validação final.
- `docs/execucao-main.txt` e `docs/execucao-testes.txt`: evidências da execução local.
- `docs/base-verificada.txt`: hashes dos 20 arquivos Java da versão validada.

Uso de IA: assistência na preparação da Main, testes, documentação e diagnóstico de integração; o grupo deve revisar, compreender e declarar o uso efetivo no relatório.

A classe auxiliar `Verificador` demonstra acesso de pacote no código de testes, sem expor suas funções na API pública.
