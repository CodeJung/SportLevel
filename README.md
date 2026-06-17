<img src="https://img.shields.io/badge/STATUS-Em%20Desenvolvimento-yellow"/> <img src="https://img.shields.io/badge/Java-17-orange"/> <img src="https://img.shields.io/badge/Spring%20Boot-2.6.7-green"/> <img src="https://img.shields.io/badge/MySQL-Database-blue"/>

# SportLevel - Plataforma de Eventos Esportivos

O **SportLevel** é uma plataforma web voltada para o gerenciamento e participação em eventos esportivos. O sistema conecta organizadores e atletas em um único ambiente, onde administradores podem criar e gerenciar eventos com imagens, datas e preços, enquanto usuários se inscrevem e realizam pagamentos de forma integrada via Mercado Pago. Além da gestão de eventos, a plataforma oferece elementos de gamificação como ranking entre participantes e sistema de conquistas.

---

## Tecnologias Utilizadas

| Camada | Tecnologia |
|---|---|
| **Backend** | Java 17, Spring Boot 2.6.7 (Web, JPA, Validation) |
| **Frontend** | Thymeleaf, Bootstrap 5.1.3, jQuery 3.6 |
| **Banco de Dados** | MySQL |
| **Pagamento** | Mercado Pago SDK 2.1.2 |
| **Build** | Maven (wrapper incluso) |

---

## Funcionalidades

### Autenticacao e Usuarios
- Cadastro de usuarios com papel padrao "USER"
- Login com autenticacao por hash MD5
- Controle de sessao via HttpSession
- Logout com invalidacao de sessao

### Gestao de Eventos (ADMIN)
- Criar, editar e excluir eventos
- Upload e troca de imagens dos eventos
- Visualizar lista de participantes inscritos por evento

### Inscricao e Pagamento (USER)
- Inscricao em eventos com controle de duplicatas
- Integracao com Mercado Pago (checkout em BRL)
- Fallback automatico caso a API de pagamento esteja indisponivel
- Callback de retorno com external_reference

### Gamificacao
- Sistema de ranking entre participantes
- Conquistas e recompensas desbloqueáveis

### Landing Page Publica
- Video hero em autoplay
- Categorias de produtos (Corrida, Treino, Eventos)
- Secao de noticias e novidades
- Call to Action para cadastro

---

## Estrutura do Projeto

```
src/main/java/br/com/gerenciamento/
├── controller/       → UsuarioController, EventoController, PagamentoController
├── model/            → Usuario, Evento, Inscricao
├── repository/       → UsuarioRepository, EventoRepository, InscricaoRepository
├── service/          → ServiceUsuario
├── config/           → WebConfig
├── exception/        → ServiceExc, EmailExistsException, CriptoExistsException
└── util/             → Util (hash MD5)

src/main/resources/
├── templates/
│   ├── home/         → index, landing, eventos, formEvento, participantes, ranking, conquistas
│   ├── login/        → login, cadastro
│   ├── colecao/      → corrida, treino, eventos
│   └── fragmentos/   → fragmentos reutilizaveis
├── static/
│   ├── css/          → style.css
│   └── vid/          → videos da landing page
└── application.properties
```

---

## Modelo de Dados

| Entidade | Campos Principais |
|---|---|
| **Usuario** | id, email, user, senha (MD5), role (ADMIN/USER) |
| **Evento** | id, nome, local, data, descricao, preco, imagem |
| **Inscricao** | id, usuario (FK), evento (FK), statusPagamento, dataInscricao |

---

## Pre-requisitos

- **Java 17** instalado
- **MySQL** rodando localmente
- Banco de dados `academyspring` criado

---

## Configuracao

1. Crie o banco de dados no MySQL:
```sql
CREATE DATABASE academyspring;
```

2. Configure as credenciais em `src/main/resources/application.properties`:
```properties
spring.datasource.url = jdbc:mysql://localhost:3306/academyspring?useTimezone=true&serverTimezone=UTC
spring.datasource.username = root
spring.datasource.password = 
```

3. (Opcional) Configure seu token do Mercado Pago no mesmo arquivo:
```properties
mercadopago.access-token=SEU_TOKEN_AQUI
```

---

## Execucao

### Via Maven Wrapper
```bash
# Linux/Mac
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

### Via script
```bash
# Windows
run_project.bat
```

Acesse no navegador: **http://localhost:8080**

---

## Niveis de Acesso

| Papel | Permissoes |
|---|---|
| **Visitante** | Acessar landing page, cadastrar-se, fazer login |
| **USER** | Visualizar eventos, inscrever-se, pagar, ver ranking e conquistas |
| **ADMIN** | Tudo do USER + criar, editar, excluir eventos e ver participantes |

---

## Autor

Desenvolvido como projeto academico de gerenciamento de eventos esportivos.

---

<p align="center">
  <strong>SPORT</strong>LEVEL &copy; 2026 - Todos os direitos reservados.
</p>
