
# 📦 Gerenciador de Estoque 

![Status](https://img.shields.io/badge/status-MVP-orange)
> 🚧 **Status do Projeto: MVP (Minimum Viable Product)**
> 
> Este projeto encontra-se atualmente em fase de **MVP**. O foco desta versão inicial é validar a arquitetura distribuída, a comunicação entre os microsserviços e o fluxo principal de controle de estoque. Novas funcionalidades, melhorias de resiliência e refinamentos estão sendo implementados de forma iterativa.

Sistema web de gerenciamento de estoque desenvolvido com Java e Spring Boot, utilizando arquitetura de microsserviços (Microservices Architecture).

## 🎯 Objetivo do Projeto

Desenvolvi um sistema de gerenciamento de estoque com arquitetura distribuída, aplicando conceitos de engenharia de software, separação de responsabilidades, comunicação entre serviços e conteinerização.

## 🏢 Contexto e Motivação do Projeto

Este projeto foi desenvolvido com o objetivo de solucionar uma dor real identificada em uma empresa do ramo de farmácia veterinária na qual eu atuo atualmente, que enfrentava dificuldades no controle de estoque e no gerenciamento de seus produtos.

Entre os principais problemas identificados estavam:

- Dificuldade no controle de entrada e saída de produtos.
- Falta de organização e visibilidade sobre a quantidade de produtos disponíveis em estoque.
- Dificuldade em acompanhar as movimentações dos produtos.
- Falta de controle eficiente das solicitações de reposição junto aos fornecedores.
- Processos de reposição que dependiam de controles manuais, dificultando o acompanhamento das necessidades de compra.

Diante desse cenário, surgiu a proposta de desenvolver um sistema web de gerenciamento de estoque, com o objetivo de centralizar essas operações, melhorar a organização das informações e proporcionar maior controle sobre os processos internos da empresa.

A solução busca facilitar o acompanhamento das movimentações de estoque, o gerenciamento de produtos e fornecedores e o controle das necessidades de reposição, contribuindo para reduzir falhas operacionais e tornar os processos mais eficientes.

Além de atender a uma necessidade real de negócio, o projeto também foi desenvolvido com foco na aplicação prática de conceitos de engenharia de software, arquitetura de microsserviços e desenvolvimento de sistemas distribuídos.

## 🏗️ Arquitetura do Sistema

O projeto utiliza uma arquitetura baseada em microsserviços, distribuindo as responsabilidades do sistema entre serviços independentes.

### Componentes da Arquitetura

| Componente | Responsabilidade |
|---|---|
| API Gateway | Centralizar a entrada das requisições e realizar o roteamento para os microsserviços. |
| Discovery Server | Realizar o registro e a descoberta dos microsserviços. |
| Usuario Service | Gerenciar operações relacionadas aos usuários. |
| Produto Service | Gerenciar os produtos cadastrados. |
| Fornecedor Service | Gerenciar os fornecedores. |
| Movimentacao Service | Gerenciar as movimentações de estoque. |
| Frontend | Disponibilizar a interface web para interação com o sistema. |

## 📁 Estrutura do Projeto

```text
GerenciadorEstoque/
│
├── api-gateway/
├── discovery-server/
├── fornecedor-service/
├── movimentacao-service/
├── produto-service/
├── usuario-service/
│
├── frontend/
│   ├── css/
│   ├── html/
│   ├── js/
│   ├── Dockerfile
│   ├── index.html
│   └── nginx.conf
│
├── docker-compose.yml
├── .env.example
├── pom.xml
└── README.md
```

## 🛠️ Tecnologias e Ferramentas

- **Java** — Linguagem de programação.
- **Spring Boot** — Desenvolvimento dos microsserviços.
- **Spring Cloud** — Recursos para arquitetura distribuída.
- **HTML5** — Estrutura da interface web.
- **CSS3** — Estilização da aplicação.
- **JavaScript** — Interatividade e comunicação com o backend.
- **Docker** — Conteinerização dos serviços.
- **Docker Compose** — Orquestração dos containers.
- **Nginx** — Servidor web para disponibilização do frontend.
- **Maven** — Gerenciamento de dependências e build do projeto.

## 🧠 DECISÕES TÉCNICAS

Esta seção apresenta as principais decisões arquiteturais e técnicas adotadas durante o desenvolvimento do projeto, considerando organização, escalabilidade, manutenção e separação de responsabilidades.

### 1. Adoção de Arquitetura de Microsserviços

**Decisão:** Substituir a arquitetura monolítica por uma arquitetura baseada em microsserviços.

**Justificativa:** A divisão do sistema em serviços independentes permite organizar as responsabilidades por domínio de negócio, reduzir o acoplamento entre componentes e facilitar a evolução individual das funcionalidades.

### 2. Separação dos Serviços por Domínio

**Decisão:** Distribuir as funcionalidades em serviços específicos para usuários, produtos, fornecedores e movimentações.

**Justificativa:** A separação permite estabelecer limites de responsabilidade, facilitando a manutenção, organização do código e evolução das funcionalidades.

### 3. Implementação de API Gateway

**Decisão:** Utilizar um API Gateway como ponto central de entrada das requisições externas.

**Justificativa:** Centralizar o acesso aos microsserviços permite abstrair seus endereços internos, organizar o roteamento das requisições e estabelecer um ponto adequado para implementar políticas transversais.

### 4. Implementação de Service Discovery

**Decisão:** Utilizar um servidor de descoberta de serviços para registrar e localizar os microsserviços.

**Justificativa:** Em uma arquitetura distribuída, os endereços dos serviços podem variar conforme o ambiente. O Service Discovery facilita a localização dinâmica dos componentes e reduz a dependência de configurações estáticas.

### 5. Conteinerização com Docker

**Decisão:** Utilizar Docker e Docker Compose para estruturar e executar o ambiente da aplicação.

**Justificativa:** A conteinerização proporciona maior padronização entre ambientes, simplifica a inicialização dos componentes e facilita a configuração da infraestrutura necessária para execução do sistema.

### 6. Separação entre Frontend e Backend

**Decisão:** Manter a interface web independente dos serviços responsáveis pelas regras de negócio.

**Justificativa:** Essa separação permite evoluir o frontend e o backend de maneira independente, estabelecendo a comunicação entre eles por meio de requisições HTTP.

## 📂 Responsabilidade dos Microsserviços

| Microsserviço | Descrição |
|---|---|
| `usuario-service` | Gerenciamento de usuários. |
| `produto-service` | Gerenciamento de produtos. |
| `fornecedor-service` | Gerenciamento de fornecedores. |
| `movimentacao-service` | Gerenciamento de movimentações de estoque. |
| `api-gateway` | Roteamento das requisições. |
| `discovery-server` | Registro e descoberta dos serviços. |

## 🚀 Como executar o projeto

### Pré-requisitos

- Java JDK
- Docker
- Docker Compose
- Git

### 1. Clonar o repositório

```bash
git clone https://github.com/DevJaa1/GerenciadorEstoque.git
```

### 2. Acessar o diretório

```bash
cd GerenciadorEstoque
```

### 3. Configurar variáveis de ambiente

Verifique o arquivo `.env.example` e configure as variáveis necessárias para execução do ambiente.

### 4. Executar a aplicação

```bash
docker compose up --build
```

Para executar os containers em segundo plano:

```bash
docker compose up -d --build
```

> Consulte o arquivo `docker-compose.yml` para verificar as portas, dependências e configurações de cada serviço.

## 📌 Status do Projeto

Em desenvolvimento.

## 👨‍💻 Autor

Projeto individual desenvolvido com foco em Java, Spring Boot, arquitetura de microsserviços e engenharia de software.
