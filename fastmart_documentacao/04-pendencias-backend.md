# FastMart — Pendências do backend

Este documento regista o trabalho conhecido que falta para aproximar o backend de uma operação completa. As fases documentadas B1–B10 estão implementadas; esta lista não introduz uma fase B11 nem declara as integrações abaixo concluídas. O âmbito deve ser revisto à medida que decisões de produto, fornecedores e requisitos de produção forem confirmados.

## Integrações e operação

| Área | Estado actual | Trabalho pendente / decisão necessária |
|---|---|---|
| Pagamentos | Existe fluxo sandbox, validação de webhook assinado, idempotência e registo de comissões. | Escolher gateway comercial, integrar criação/captura/reembolso, validar contratos e callbacks reais, e definir liquidação aos vendedores. |
| Logística | A opção `SELLER` permite taxa fixa por loja, levantamento e acompanhamento registado pelo vendedor. | Escolher transportadoras, definir cobertura, tarifas, etiquetas, tracking e tratamento de falhas/devoluções, caso sejam necessárias integrações externas. |
| Ficheiros digitais | Adapter local para desenvolvimento e links temporários assinados. | Configurar storage privado de produção, políticas de retenção e limites de upload; confirmar antivírus/verificação de ficheiros e entrega segura. |
| Imagens e media | Produtos físicos mantêm referências de media fornecidas pela aplicação cliente. | Definir storage, validação, transformação, limites, remoção e entrega de imagens em produção. |
| Lojas externas | Contrato neutral de ligações e jobs; aceita referência `secret://` ou `vault://`. | Implementar adapters para plataformas escolhidas, gestão real de segredos, mapeamento de catálogo, sincronização, retries, observabilidade e reconciliação. |
| SaaS | Catálogo, planos e pedidos de subscrição existem; pedidos ficam pendentes. | Escolher gateway recorrente e adapter de provisionamento/licenciamento; definir renovação, falhas, cancelamento e reconciliação. |
| E-mail e mensagens | Não há fornecedor de entrega transaccional documentado/configurado. | Escolher fornecedor e templates para verificação, recuperação de conta, recibos e notificações, conforme os fluxos aprovados. |

## Regras de negócio e conteúdo operacional

- Inserir e manter categorias para produtos físicos, produtos digitais, serviços e alugueres através de um processo administrativo controlado.
- Definir políticas finais de onboarding e verificação de vendedores/prestadores, suspensão, moderação e recurso.
- Definir regras comerciais para comissões, taxas, reembolsos, chargebacks, pagamentos aos vendedores e reconciliação financeira. Hoje a comissão é zero quando não existe regra aplicável.
- Definir fluxo de contratação e cobrança de serviços: orçamento/preço, aceitação, pagamento, cancelamento, conclusão e eventual disputa.
- Definir se alugueres permanecem apenas anúncios e contactos ou se passam a ter disponibilidade, reserva, caução, pagamento e cancelamento na plataforma.
- Definir as condições para reservar/baixar stock, tratar expiração de checkout e recuperar encomendas não pagas.
- Definir fusos horários, moedas, impostos, facturação e requisitos legais/fiscais aplicáveis aos mercados de operação.

## Administração e notificações

- A atribuição inicial de `ADMIN` e `MODERATOR` é feita directamente na base de dados; definir um procedimento operacional seguro, auditado e de recuperação de acesso.
- O dashboard actual contém contagens operacionais básicas; relatórios financeiros, exportação e métricas avançadas não estão implementados.
- As notificações estão disponíveis na API, mas o envio externo (e-mail/SMS/push) depende da escolha e integração de fornecedores.
- Rever retenção, pesquisa, paginação e acesso aos dados administrativos à medida que o volume operacional crescer.

## Preparação para produção

Antes de expor o serviço a utilizadores reais, rever e validar pelo menos:

1. Segredos e variáveis por ambiente, rotação de chaves JWT/webhook e política de cookies `Secure`.
2. CORS com origens explícitas, HTTPS, rate limiting e protecção contra abuso nos endpoints públicos e de autenticação.
3. Backups, recuperação, migrações, pool de ligações e limites de utilização da base de dados Neon.
4. Logs estruturados, métricas, alertas, tracing e remoção de dados pessoais/segredos dos logs.
5. Política de privacidade, retenção/eliminação de dados, consentimentos e resposta a incidentes.
6. Limites e segurança de uploads, armazenamento privado, recuperação de ficheiros e análise de conteúdo malicioso.
7. Revisão de autorização por recurso, concorrência/idempotência, transições de estado e cenários de falha dos adapters.
8. Plano de operação para suporte, reembolsos, disputas, moderação e incidentes.

Esta lista é uma avaliação documental baseada no estado descrito em `FastSmart/README.md` e nos contratos actuais. Não substitui auditoria de segurança, validação legal ou confirmação funcional em ambiente de produção.

## Próximo passo recomendado

Manter o foco no backend e escolher uma área pendente com decisões suficientes para implementação. Como primeira opção, fechar os requisitos de operação e segurança para produção e definir regras de conteúdo/categorias. Integrações comerciais devem começar apenas depois de seleccionar os fornecedores e obter os respectivos contratos e credenciais por ambiente.
