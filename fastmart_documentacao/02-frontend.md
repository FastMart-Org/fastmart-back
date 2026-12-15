# FastMart — Especificação Técnica do Frontend

## 1. Objectivo

Construir a aplicação web FastMart com Next.js, React e TypeScript. O frontend apresenta a experiência para compradores, vendedores, prestadores, anunciantes, fornecedores SaaS e administradores.

O frontend **não implementa regras comerciais críticas** e **não acede directamente ao PostgreSQL**. Todas as operações de negócio são realizadas através da API REST `/api/v1` do backend Spring Boot.

Este documento deve ser usado depois de o backend correspondente estar implementado e documentado no OpenAPI.

## 2. Stack

- Next.js com App Router.
- React.
- TypeScript em modo strict.
- CSS Modules ou Tailwind CSS: escolher uma abordagem no início e manter consistência. Recomendação: Tailwind CSS para velocidade de desenvolvimento e tokens de design centralizados.
- Biblioteca de componentes acessíveis, se necessária; evitar dependências pesadas sem benefício claro.
- React Hook Form + Zod para formulários e validação de UX. A validação do backend continua obrigatória.
- TanStack Query para cache, fetching, invalidação e mutações de dados remotos; Server Components podem ser usados para conteúdo público quando adequado.
- Cliente HTTP centralizado (fetch nativo ou Axios; escolher um, não misturar).
- OpenAPI como referência para tipos/contratos; gerar tipos quando a configuração estiver estável.

Não introduzir Redux por defeito. Usar estado local para UI, TanStack Query para estado remoto e Context apenas para estado global realmente necessário.

## 3. Princípios de arquitectura

1. Separar páginas, componentes visuais, funcionalidades de domínio e acesso à API.
2. Componentes não devem construir URLs ou repetir lógica de autenticação.
3. Criar um cliente API central com base URL configurável.
4. Tipar requests e responses com TypeScript.
5. Tratar loading, erro, vazio, sucesso e permissões em todas as páginas de dados.
6. Não confiar em preços, totais, comissões ou estados recebidos de estado local; apresentar valores calculados pelo backend.
7. Não guardar tokens sensíveis em localStorage. Preferir cookies HttpOnly/Secure/SameSite quando a estratégia do backend permitir; alinhar CSRF e refresh com o backend.
8. Nunca colocar secrets de gateway, chaves privadas ou credenciais de integração no bundle do browser.
9. Interfaces responsivas, acessíveis por teclado e com feedback claro.
10. Não criar páginas falsas com dados estáticos como se fossem funcionalidades concluídas. Mock data apenas em ambiente de desenvolvimento e identificada como tal.

## 4. Estrutura de pastas proposta

```text
src/
  app/
    (public)/
      page.tsx
      products/
      stores/
      digital/
      saas/
      services/
      rentals/
      search/
    (auth)/
      login/
      register/
      forgot-password/
    (account)/
      account/
      orders/
      cart/
      checkout/
      digital-library/
      subscriptions/
      service-requests/
      notifications/
    seller/
      dashboard/
      stores/
      products/
      orders/
      transactions/
    provider/
      services/
      requests/
      saas/
    admin/
      dashboard/
      users/
      moderation/
      categories/
      commissions/
      integrations/
  components/
    ui/
    layout/
    navigation/
    feedback/
    forms/
  features/
    auth/
    catalog/
    stores/
    cart/
    checkout/
    orders/
    payments/
    delivery/
    digital/
    saas/
    services/
    rentals/
    integrations/
    notifications/
    admin/
  lib/
    api/
    auth/
    config/
    utils/
    validators/
  hooks/
  types/
  styles/
```

A estrutura é indicativa. Manter cada funcionalidade coesa e evitar componentes gigantes. Não criar antecipadamente páginas vazias para todos os módulos.

## 5. Layout e navegação

### 5.1 Área pública

- Header com logótipo FastMart, pesquisa, navegação por categorias, acesso à conta e carrinho.
- Navegação para Produtos, Digitais, Software/SaaS, Serviços e Aluguer.
- Página inicial com pesquisa em destaque, categorias, ofertas e conteúdos seleccionados pelo backend.
- Footer com Sobre, Termos, Privacidade, Ajuda e contactos (conteúdo sujeito a validação do negócio).

### 5.2 Área autenticada do comprador

- Dashboard/conta.
- Perfil e endereços.
- Encomendas e detalhe.
- Carrinho e checkout.
- Biblioteca de produtos digitais.
- Subscrições SaaS.
- Solicitações de serviços.
- Notificações.

### 5.3 Área do vendedor

- Dashboard com indicadores fornecidos pela API.
- Gestão de lojas e membros.
- Gestão de produtos físicos e imagens.
- Gestão de encomendas e preparação.
- Transacções e comissões.
- Gestão de entregas/levantamentos.

### 5.4 Área de prestador/fornecedor

- Perfil profissional.
- Serviços publicados e solicitações recebidas.
- Soluções SaaS e planos.
- Subscrições/vendas quando a API disponibilizar esses dados.

### 5.5 Área de anunciante

- Criar e gerir anúncios de aluguer.
- Consultar estado de moderação e validade.
- Gerir plano de publicação/promoção.
- Consultar pedidos de contacto.

### 5.6 Área administrativa

- Visão geral.
- Utilizadores e estado das contas.
- Fila de moderação.
- Categorias.
- Regras de comissão.
- Integrações e estado de sincronizações.
- Auditoria e relatórios conforme permissões.

A navegação deve ser construída com base nas permissões devolvidas pelo backend. Ocultar um link não substitui autorização no servidor.

## 6. Páginas e funcionalidades por módulo

### 6.1 Página inicial e descoberta

- Hero com pesquisa global.
- Categorias e atalhos para os módulos.
- Produtos em destaque, produtos digitais, soluções SaaS, serviços e anúncios recentes.
- Secções só devem aparecer quando a API tiver dados.
- Cards com imagem, título, preço/condição, vendedor/fornecedor e link para detalhe.
- Filtros e ordenação com parâmetros sincronizados na URL quando apropriado.

### 6.2 Autenticação e conta

- Registo, login, recuperação e redefinição de palavra-passe.
- Formulários com mensagens de validação úteis.
- Estados de verificação de contacto, suspensão ou bloqueio.
- Perfil, contactos e endereços.
- Logout e tratamento de sessão expirada.

### 6.3 Lojas e produtos físicos

- Directório/listagem de lojas.
- Página pública da loja.
- Catálogo com filtros por categoria, preço e disponibilidade.
- Detalhe do produto com galeria, descrição, preço, stock e opções de entrega/levantamento.
- Dashboard de vendedor para criar, editar, activar/desactivar e consultar produtos.
- Upload de imagens para o endpoint de media definido pelo backend.

### 6.4 Carrinho, checkout e encomendas

- Carrinho persistido pelo backend para utilizadores autenticados; comportamento de visitante só se o backend/API o suportar.
- Alteração de quantidades e remoção de itens.
- Checkout preview para mostrar preço, disponibilidade, entrega e total calculado pelo servidor.
- Selecção de endereço e método de entrega/levantamento.
- Confirmação da encomenda e início do pagamento.
- Página de resultado de pagamento que consulta o backend; nunca considerar pagamento concluído apenas por query parameter/redirect.
- Histórico e detalhe de encomendas com timeline de estados.

### 6.5 Pagamentos

- Apresentar métodos disponibilizados pela API.
- Mostrar instruções/estado devolvidos pelo gateway.
- Estados: pendente, confirmado, falhado, expirado, cancelado ou reembolsado.
- Não recolher nem armazenar dados sensíveis de cartão/carteira no frontend se o gateway oferecer checkout hospedado/tokenização.
- Não mostrar comissão interna ao comprador, salvo regra comercial explícita.

### 6.6 Entregas

- Opções disponíveis no checkout.
- Estado, transportadora e código de rastreio quando fornecidos.
- Timeline de entrega.
- Área do vendedor para marcar preparação/expedição/levantamento conforme permissões.

### 6.7 Produtos digitais

- Listagem, detalhe e aquisição.
- Biblioteca pessoal de conteúdos comprados.
- Botão de acesso/download que solicita autorização ao backend.
- Não expor URLs permanentes de ficheiros privados.

### 6.8 SaaS

- Directório de soluções.
- Página de detalhe com fornecedor, descrição, funcionalidades e planos.
- Comparação de planos, se houver dados suficientes.
- Fluxo de compra/subscrição e página de gestão de subscrições.
- Informar claramente quando activação ou suporte são realizados pelo fornecedor externo.

### 6.9 Serviços

- Pesquisa/listagem de serviços e perfis.
- Detalhe do serviço e condições de preço.
- Formulário de solicitação.
- Área do cliente para acompanhar solicitações.
- Área do prestador para aceitar, rejeitar e actualizar o estado.
- Fluxo de pagamento apenas conforme contrato disponibilizado pela API.

### 6.10 Aluguer

- Pesquisa e filtros por categoria/localização/preço.
- Detalhe do anúncio, galeria, condições e contacto.
- Formulário de pedido de contacto.
- Dashboard do anunciante para criar, editar, pausar e acompanhar anúncios.
- Explicar que negociação, reserva e pagamento são feitos directamente entre as partes, fora da FastMart, conforme o modelo actual do projecto.

### 6.11 Lojas externas

- Área do proprietário para conectar uma loja, consultar estado da ligação e iniciar sincronização.
- Mostrar histórico e resultado dos jobs.
- Credenciais devem ser introduzidas apenas em fluxo seguro definido pelo backend; nunca persistir no browser nem em logs.

### 6.12 Administração e moderação

- Tabelas paginadas com filtros.
- Detalhe de utilizador/anúncio/produto e acções conforme permissões.
- Aprovar/rejeitar com motivo quando aplicável.
- Confirmação antes de acções irreversíveis.
- Histórico de acções e feedback após operação.

## 7. Integração com a API

### 7.1 Configuração

Usar variável pública de ambiente para a URL base, por exemplo:

`NEXT_PUBLIC_API_BASE_URL=http://localhost:8080/api/v1`

Não colocar segredos em variáveis `NEXT_PUBLIC_*`.

### 7.2 Cliente HTTP

Criar um módulo único que:
- define base URL e headers;
- serializa query parameters;
- trata respostas JSON e erros;
- inclui credenciais/cookies de acordo com a autenticação;
- trata 401/403 de forma centralizada;
- evita refresh concorrente em múltiplos pedidos;
- permite cancelamento de pedidos quando apropriado.

Criar funções por domínio (`authApi`, `productsApi`, `ordersApi`, etc.) em vez de espalhar fetches pelas páginas.

### 7.3 Tipos e contratos

- Usar os DTOs documentados pelo backend/OpenAPI.
- Não duplicar tipos manualmente em vários ficheiros.
- Distinguir DTO de API de modelo de apresentação quando necessário.
- Nunca assumir campos que não estejam no contrato.
- Se o contrato mudar, actualizar os tipos e os testes do frontend.

### 7.4 Estado remoto

TanStack Query deve gerir cache, loading, erro e invalidação. Após mutações, invalidar as queries afectadas. Não manter cópias divergentes de produtos, encomendas ou pagamentos em estado global.

## 8. Design system e experiência

Definir tokens para:
- cores da marca e estados;
- tipografia;
- espaçamento;
- raios e sombras;
- breakpoints;
- largura máxima de conteúdo.

Componentes base:
- Button, Input, Select, Textarea, Checkbox, Dialog, Dropdown, Tabs.
- Badge/Status, Card, ProductCard, StoreCard, EmptyState.
- DataTable, Pagination, SearchBar, FilterPanel.
- FormField, FileUploader, ImageGallery.
- LoadingSkeleton, Spinner, Toast, ErrorState, ConfirmDialog.

Requisitos:
- mobile-first;
- navegação por teclado e foco visível;
- labels e mensagens associadas aos campos;
- contraste adequado;
- imagens com dimensões e alt text;
- evitar layout shift;
- estados vazios com explicação e acção seguinte;
- mensagens de erro em linguagem clara.

## 9. Segurança no frontend

- Não incluir secrets no código cliente.
- Não confiar em permissões verificadas apenas no browser.
- Evitar XSS: não renderizar HTML arbitrário sem sanitização.
- Usar cookies seguros quando a estratégia de auth permitir.
- Proteger rotas privadas na camada de navegação/servidor quando aplicável, mas manter a autorização definitiva no backend.
- Não colocar tokens, dados de pagamento ou informação pessoal em logs de browser.
- Validar tipo/tamanho de ficheiro antes do upload para UX; o backend valida novamente.

## 10. SEO e desempenho

- Usar Server Components para páginas públicas sempre que fizer sentido.
- Metadata dinâmica para produto, loja, solução, serviço e anúncio.
- URLs legíveis/estáveis por slug.
- Imagens optimizadas com o mecanismo de imagem do Next.js e domínios permitidos configurados.
- Paginação ou carregamento progressivo em listas extensas.
- Evitar requests duplicados e bundles desnecessários.

## 11. Testes

- Testes unitários para utilitários, validadores e componentes complexos.
- Testes de integração para formulários e fluxos com API mockada.
- Testes end-to-end para registo/login, pesquisa, carrinho, checkout, gestão de produto e moderação.
- Testar estados de loading, vazio, erro, 401, 403 e sessão expirada.
- Verificar responsividade em larguras móveis, tablet e desktop.

## 12. Ordem de implementação do frontend

O frontend só começa quando os endpoints da fase correspondente estiverem disponíveis e descritos no OpenAPI.

### F1 — Fundação visual e integração
- Criar Next.js/TypeScript, layout, tokens, navegação, cliente API e tratamento de erros.
- Critério: aplicação inicia e consegue consultar health/public endpoint do backend.

### F2 — Autenticação e conta
- Registo, login, sessão, perfil e endereços.
- Critério: rotas privadas e permissões comportam-se correctamente.

### F3 — Marketplace físico
- Home, pesquisa, lojas, catálogo, detalhe, painel de vendedor e gestão de produtos.

### F4 — Carrinho, checkout, pagamento e encomendas
- Fluxo completo de compra e acompanhamento.

### F5 — Logística
- Opções, tracking e gestão de preparação/expedição.

### F6 — Produtos digitais
- Catálogo, compra, biblioteca e acesso seguro.

### F7 — Serviços
- Pesquisa, detalhe, solicitação e gestão pelo prestador.

### F8 — Aluguer
- Listagem, detalhe, contacto e painel de anúncios.

### F9 — SaaS e lojas externas
- Directório, planos, subscrições, ligação e sincronização.

### F10 — Administração e refinamento
- Moderação, gestão, relatórios, acessibilidade, SEO e optimização.

## 13. Critério global de conclusão

Uma funcionalidade só é considerada concluída quando:
- consome o endpoint real do backend correspondente;
- apresenta estados de carregamento, erro, vazio e sucesso;
- respeita permissões e propriedade dos recursos;
- funciona em desktop e mobile;
- tem validação de UX e tratamento de erros;
- possui testes adequados;
- não depende de dados mockados em produção.
