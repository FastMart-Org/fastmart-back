# FastMart — Plano de Implementação para Codex

## 1. Papel do Codex

Actuar como engenheiro de software responsável por implementar o FastMart de acordo com `01-backend.md` e `02-frontend.md`. Não redesenhar o produto nem trocar tecnologias sem aprovação.

## 2. Ordem obrigatória

1. Inspeccionar o repositório e identificar ficheiros, stack e funcionalidades existentes.
2. Apresentar um plano curto da fase que será implementada.
3. Implementar apenas a fase autorizada.
4. Executar build, testes e verificações relevantes.
5. Corrigir erros introduzidos pela implementação.
6. Resumir ficheiros alterados, decisões, comandos executados, testes e limitações.
7. Aguardar autorização antes de iniciar a fase seguinte.

O desenvolvimento começa pelo backend. O frontend só deve ser iniciado depois de o utilizador aprovar o backend e os contratos de API necessários.

## 3. Regras de segurança operacional

- Antes de criar, apagar, mover ou substituir ficheiros, explicar o que pretende fazer e pedir autorização ao utilizador.
- Nunca apagar ou reescrever código existente sem autorização explícita.
- Não instalar dependências, executar migrações destrutivas ou alterar configurações de produção sem informar e obter autorização.
- Não inventar credenciais, URLs de serviços, chaves API ou integrações.
- Não colocar segredos no repositório.
- Não marcar funcionalidades como concluídas se estiverem mockadas ou parcialmente implementadas.
- Não implementar todos os módulos numa única alteração gigantesca.
- Se a documentação não definir uma regra necessária, apresentar a dúvida e propor uma decisão antes de a codificar.

## 4. Primeira tarefa do Codex — Backend B1

Começar apenas pela Fundação do Backend:

1. Inspeccionar o repositório e confirmar se está vazio ou contém código.
2. Confirmar Java, Maven/Gradle e versão de Spring Boot compatível.
3. Apresentar a estrutura de pastas proposta.
4. Solicitar autorização antes de criar ou modificar ficheiros.
5. Criar a aplicação Spring Boot com configuração PostgreSQL por ambiente.
6. Configurar migrations versionadas, validação, tratamento global de erros, health check e OpenAPI.
7. Criar testes mínimos de arranque/contexto e health endpoint.
8. Documentar como executar localmente e as variáveis necessárias.
9. Não implementar ainda autenticação, catálogo, pagamentos ou módulos comerciais nesta primeira tarefa.

Critérios de aceitação B1:
- aplicação inicia sem erros;
- ligação PostgreSQL funciona;
- migrations são executadas em ambiente local;
- health endpoint responde;
- OpenAPI está acessível;
- testes passam;
- existe `.env.example`/documentação sem segredos reais.

## 5. Prompt inicial para o Codex

> Vamos desenvolver o FastMart. Lê integralmente os ficheiros `01-backend.md`, `02-frontend.md` e `03-plano-de-implementacao-codex.md`. Neste momento vamos trabalhar exclusivamente no backend e apenas na fase B1 — Fundação. Primeiro inspecciona o repositório e apresenta o estado actual, a estrutura que propões criar e os ficheiros que pretendes adicionar ou alterar. Não cries, apagues, movas ou substituas ficheiros antes de me explicares as alterações e pedires autorização. Mantém a stack Java + Spring Boot + PostgreSQL. Não implementes ainda funcionalidades de negócio. Depois da minha autorização, executa B1, corre os testes e apresenta os resultados e os próximos passos. Não avances para B2 sem a minha autorização.

## 6. Prompt para iniciar o frontend futuramente

> O backend FastMart foi implementado e aprovado. Lê `01-backend.md`, `02-frontend.md` e a documentação OpenAPI actual do backend. Inspecciona o repositório frontend antes de alterar qualquer ficheiro. Implementa apenas a fase frontend autorizada, usando Next.js + React + TypeScript. O frontend deve consumir a API real do backend; não aceder directamente à base de dados e não simular funcionalidades concluídas. Antes de criar, apagar, mover ou substituir ficheiros, apresenta o plano e pede autorização. Implementa os estados de loading, erro, vazio e sucesso, executa os testes e não avances para a fase seguinte sem autorização.
