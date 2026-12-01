# Sistema de Gestão de Transporte de Cargas

## Descrição

Sistema em Java (CLI) que ajuda uma empresa de transporte a gerenciar suas operações logísticas.
No contexto de uso, uma empresa **A** precisa entregar um produto a um cliente **B** e contrata a
transportadora **C**, que usa o sistema para registrar o pedido, cotar o frete, formalizar o contrato,
planejar a operação e alocar veículo e motorista.

Esta é uma **implementação reduzida**: apenas 4 casos de uso do diagrama de casos de uso foram
implementados, com persistência em **SQLite** e o padrão de projeto **Factory**.

## Casos de uso implementados

| UC | Nome | O que faz no sistema |
|----|------|----------------------|
| UC01 | Solicitar transporte | A empresa informa origem, destino, carga e datas. Os dados são validados (UC14) e gravados (UC35). Em seguida o frete é cotado (UC02/UC15): o sistema simula as três formas de cálculo, o usuário escolhe uma e a cotação é gravada. |
| UC03 | Confirmar contratação | Estende o UC01: quando a empresa aceita uma cotação válida, ela vira um contrato ativo e a solicitação passa a "contratada". Pode ocorrer logo após a cotação ou depois, pela opção 2 do menu. |
| UC04 | Planejar operação de transporte | Gera a ordem de transporte de um contrato ativo, calcula rota e previsão de chegada (UC17) e encaminha para a alocação de recursos (UC05). |
| UC05 | Alocar recursos para transporte | Escolhe veículo e motorista para uma ordem planejada, verificando compatibilidade e disponibilidade do veículo (UC18) e habilitação e disponibilidade do motorista (UC19). A alocação é gravada e consultada no SQLite (UC36). |

Os casos de uso incluídos (UC02, UC14, UC15, UC17, UC18, UC19, UC35, UC36) são executados como parte dos quatro acima, como definem os relacionamentos `<<include>>` do diagrama.

## Justificativa da seleção

Os quatro formam a **espinha dorsal do fluxo** do transporte, do pedido até o recurso designado:
`Solicitar (com cotação) → Confirmar contratação → Planejar → Alocar`.
Cada um depende diretamente do anterior (a ordem nasce de um contrato, que nasce de uma cotação aceita,
que nasce de uma solicitação), então o programa é funcional de ponta a ponta. Foram preteridos casos de
uso que dependem de execuções em campo (coleta, entrega, sinistros) e o faturamento, que só fazem sentido
depois deste núcleo existir. O UC06 (liberar veículo/inspeção), embora incluído pelo UC05 no diagrama,
ficou de fora para respeitar o limite de 4 casos de uso (ver "Adaptações").

## Tecnologias utilizadas

- Java (POO, `java.sql`, `java.time`)
- SQLite via JDBC (`org.xerial:sqlite-jdbc`)
- Terminal (menu interativo)

## Versão do JDK

Desenvolvido e compilado com **OpenJDK 21**. O código usa apenas recursos do Java 8 em diante;
recomenda-se JDK 11 ou superior.

## Estrutura do projeto

```
src/
├── main/        Main (inicialização), MenuConsole (CLI), DadosIniciais (cadastros de apoio)
├── model/       Entidades de domínio, enums e as estratégias de precificação
├── interfaces/  EstrategiaPrecificacao
├── factory/     VeiculoFactory, PrecificacaoFactory
├── repository/  Acesso ao SQLite (PreparedStatement), um repositório por entidade
├── service/     Regras de negócio e transações: um serviço por caso de uso
├── database/    ConexaoSQLite e InicializadorBanco (cria as tabelas)
└── exception/   RegraNegocioException, PersistenciaException
lib/             Local do driver JDBC (não versionado)
```

O banco `transporte.db` é criado automaticamente na pasta onde o programa é executado.
Na primeira execução também são carregados cadastros de apoio (2 empresas, 4 motoristas e 5 veículos),
necessários porque os casos de uso escolhidos dependem deles, mas o cadastro em si não faz parte do escopo.

## Dependências (driver JDBC do SQLite)

1. Baixe o `.jar` no Maven Central:
   <https://repo1.maven.org/maven2/org/xerial/sqlite-jdbc/3.36.0.3/sqlite-jdbc-3.36.0.3.jar>
2. Salve-o em `lib/` (resultado: `lib/sqlite-jdbc-3.36.0.3.jar`).
3. Inclua-o no classpath ao executar (`-cp`), como nos comandos abaixo.

Foi adotada a versão 3.36.0.3 por não exigir bibliotecas adicionais. Versões mais novas do driver
podem exigir também o `slf4j-api` no classpath. A compilação não precisa do driver, apenas a execução.

## Compilação

Na raiz do projeto.

Linux / macOS:
```bash
mkdir -p out
javac -encoding UTF-8 -d out $(find src -path 'src/test' -prune -o -name "*.java" -print)
```

Windows (PowerShell):
```powershell
mkdir out
javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java | Where-Object { $_.FullName -notlike '*\src\test\*' }).FullName
```

Windows (cmd):
```bat
mkdir out
dir /s /b src\*.java | findstr /v /i "\\src\\test\\" > fontes.txt
javac -encoding UTF-8 -d out @fontes.txt
```

## Execução

Linux / macOS:
```bash
java -cp "out:lib/sqlite-jdbc-3.36.0.3.jar" main.Main
```

Windows:
```bat
java -cp "out;lib/sqlite-jdbc-3.36.0.3.jar" main.Main
```

Se os acentos aparecerem incorretos no terminal, use `chcp 65001` (Windows) antes de executar ou
acrescente `-Dstdout.encoding=UTF-8` ao comando `java` (JDK 19+).

### Roteiro rápido de teste

1. Opção **1**: escolha uma empresa, informe a carga (ex.: 900 kg, 8 m³, tipo REFRIGERADA), datas futuras e distância; escolha a forma de cálculo e aceite a cotação.
2. Opção **3**: planeje o contrato criado e aceite alocar recursos.
3. Na alocação, observe as marcações: o caminhão de baú não suporta carga refrigerada, o caminhão em manutenção está indisponível, o motorista com CNH vencida e a categoria insuficiente são recusados. Escolha a van refrigerada e um motorista apto (ex.: Carlos Lima).
4. Encerre e execute de novo: os dados continuam salvos.

## Padrão de projeto: Factory

Foi usada a variação **Simple Factory** (métodos estáticos que centralizam o `new`), em dois pontos onde o tipo concreto só é conhecido em tempo de execução:

- **`VeiculoFactory.criar(tipo, ...)`** devolve `Caminhao`, `Carreta` ou `Van` a partir do código do tipo.
  É usada ao carregar os veículos do banco (`VeiculoRepository`, coluna `tipo`) e no cadastro inicial.
- **`PrecificacaoFactory.criar(codigo)`** devolve `PrecificacaoPorPeso`, `PrecificacaoPorDistancia` ou
  `PrecificacaoPorVolume` com as tarifas padrão da transportadora; `criarTodas()` alimenta a simulação do
  UC01. É usada ao cotar e ao reconstruir cotações do banco (coluna `estrategia`).

Problemas que resolve: o restante do sistema trabalha só com `Veiculo` e `EstrategiaPrecificacao`, sem conhecer as
classes concretas; a lógica de "qual classe instanciar" e a configuração das tarifas ficam em um só lugar;
e incluir um novo tipo de veículo ou forma de cálculo exige alterar apenas a fábrica e criar a nova classe.

## Conceitos de POO

| Conceito | Onde |
|----------|------|
| **Classe abstrata** | `Pessoa` (subclasses `EmpresaContratante` e `Motorista`) e `Veiculo` (subclasses `Caminhao`, `Carreta` e `Van`). `Veiculo` declara `getTipo()`, `getCategoriaCnhExigida()` e `getCaracteristica()` como abstratos e define `suportaCarga()` com um gancho `suportaRefrigeracao()` que cada subclasse sobrescreve. |
| **Interface** | `EstrategiaPrecificacao`, implementada por `PrecificacaoPorPeso`, `PrecificacaoPorDistancia` e `PrecificacaoPorVolume`. |
| **Polimorfismo** | (1) `MenuConsole`/`SolicitacaoService`/`Cotacao` calculam o frete por `EstrategiaPrecificacao.calcular()` sem saber a implementação; (2) a alocação chama `Veiculo.suportaCarga()`, `getTipo()` e `getCategoriaCnhExigida()` sobre qualquer veículo; (3) as listagens usam `Pessoa.exibirDados()`/`getPerfil()` para empresas e motoristas. |
| **Encapsulamento** | Atributos `private`/`final` com getters; estado só muda por métodos de negócio (`Veiculo.alocar()`, `Motorista.ocupar()`, `Cotacao.aceitar()`, `Contrato.confirmar()`, `OrdemTransporte.alocarRecursos()`); `protected` em `Veiculo.validarCapacidade()`, `suportaRefrigeracao()` e no construtor de `Pessoa`/`Veiculo`; `public` apenas na API dos objetos. |

## Adaptações em relação aos diagramas

Para manter a solução simples e dentro do escopo reduzido:

- **UC06 fora do escopo:** o UC05 inclui o UC06 (inspeção) no diagrama. Aqui, o status `DISPONIVEL` do veículo faz o papel do resultado de uma liberação; `EM_MANUTENCAO` representa o veículo não liberado.
- **Hierarquia de pessoas:** `Funcionario`, `Destinatario` e `OperadorLogistico` não foram modelados (`Motorista` herda direto de `Pessoa`). As operações do operador logístico e do responsável financeiro ficam nos serviços.
- **Carga e endereços simplificados:** a solicitação tem uma única `Carga` (diagrama: 1..\*) gravada na própria tabela da solicitação, sem `Volume`; `Endereco` foi substituído por cidades de origem e destino em texto.
- **Atributos e enums reduzidos** aos usados pelos casos de uso (ex.: sem `anoFabricacao`, `quilometragem`, `limiteCredito`; enums só com os valores utilizados).
- **Operações acrescentadas:** `Veiculo.alocar()` e `Motorista.ocupar()` (para o estado "alocado"); `EstrategiaPrecificacao.getCodigo()` (chave de persistência); `SolicitacaoTransporte.gerarCotacao()` recebe também a distância em km, que o diagrama de sequência usa em `calcular(solicitacao, distanciaKm)` sem indicar de onde vem.
- **Sobrescrita de `suportaCarga`:** o diagrama a sobrescreve só em `Carreta`; aqui a diferença entre os tipos (refrigeração) foi resolvida com o gancho `suportaRefrigeracao()`, evitando duplicar a regra.
- **Rota:** o tempo estimado usa velocidade média fixa de 60 km/h e saída às 08:00 da data de coleta.
