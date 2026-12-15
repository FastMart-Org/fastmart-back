# FastMart — Documentação Técnica

## Objectivo

Este conjunto de documentos orienta a implementação do FastMart com apoio do Codex. O desenvolvimento deve ocorrer em duas grandes etapas: **backend primeiro** e **frontend depois**. O frontend deve consumir exclusivamente a API HTTP do backend; não deve aceder directamente à base de dados.

## Documentos

- `01-backend.md`: arquitectura, domínio, modelo de dados, segurança, módulos, API, regras e ordem de implementação do backend.
- `02-frontend.md`: arquitectura Next.js, estrutura de páginas/componentes, fluxos, integração com a API, estados e ordem de implementação do frontend.
- `03-plano-de-implementacao-codex.md`: instruções operacionais para o Codex, fases, critérios de conclusão e regras para evitar alterações descontroladas.
- `04-pendencias-backend.md`: limitações actuais, integrações e decisões necessárias para completar a preparação operacional do backend.
- `05-rotas-backend.md`: inventário das rotas HTTP actualmente declaradas nos controllers do backend, com acesso e finalidade resumida.

## Stack definida pelo projecto

| Camada | Tecnologia |
|---|---|
| Backend | Java + Spring Boot |
| Frontend | Next.js + React + TypeScript |
| Base de dados | PostgreSQL |
| Comunicação | REST API, HTTPS e JSON |

A documentação original identifica estas tecnologias no diagrama de implantação. Não introduzir outra stack sem uma decisão explícita do responsável pelo projecto.

## Âmbito funcional

A visão global documentada contempla:

1. Marketplace de produtos físicos.
2. Marketplace de produtos digitais.
3. Directório e comercialização de soluções SaaS.
4. Integração com lojas de comércio electrónico externas.
5. Marketplace de prestação de serviços.
6. Marketplace de aluguer de bens.
7. Serviços transversais: utilizadores/autenticação, pagamentos/comissões, encomendas/contratações, logística, pesquisa, notificações, administração/moderação e integrações.

A implementação deve ser incremental. A existência de um módulo nesta especificação não significa que todos os módulos devam ser construídos na primeira entrega.

## Decisões que exigem configuração ou validação antes de produção

- Prestador de pagamentos e respectivos contratos/API.
- Prestador de logística e respectivos contratos/API.
- Serviço de e-mail/transaccional.
- Política de comissões, taxas, reembolsos e liquidação aos fornecedores.
- Requisitos legais, fiscais, de privacidade e de protecção do consumidor aplicáveis em Moçambique.
- Regras finais de verificação de vendedores/prestadores e moderação.
- Estratégia de armazenamento de ficheiros digitais e imagens.

Enquanto estes pontos não forem definidos, implementar interfaces/adaptadores e ambientes de teste; não simular integrações reais nem guardar credenciais no código.

## Regra de execução

O Codex deve começar pelo backend, implementar e testar os contratos da API e só depois iniciar o frontend. Antes de criar, apagar ou substituir ficheiros existentes, deve explicar a alteração e pedir autorização ao utilizador. Deve inspeccionar o repositório antes de propor a estrutura e preservar trabalho existente.
