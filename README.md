# 🚀 Desafio Técnico: Teste de API (Java)

**Candidato:** Mizael Silva Lemos  
**Tecnologias Core:** Java 21, Spring Boot 3.4+, PostgreSQL, Docker

Este repositório contém a solução para o desafio técnico de desenvolvimento de API. O projeto foi desenhado focando em boas práticas de arquitetura, segurança e documentação robusta.

---

## 🛠️ Decisões de Arquitetura e Escopo

Para garantir a melhor experiência de teste e cobrir possíveis interpretações do descritivo do desafio, foram implementadas duas abordagens para o gerenciamento de usuários:
1. **Massa de Dados Inicial (Seeds):** A aplicação conta com um script automático que popula o banco de dados com usuários de teste (incluindo perfis `MANAGER` e `EMPLOYEE`).
2. **Endpoint de Registro:** Foi disponibilizado um endpoint seguro (`/register`) para a criação dinâmica de novos membros no sistema.

---

## 📦 Como Executar o Projeto

A aplicação está totalmente containerizada, eliminando a necessidade de instalar o Java ou o PostgreSQL localmente.

**Pré-requisitos:**
* Docker e Docker Compose instalados.

**Passo a passo:**
1. Clone o repositório para a sua máquina.
2. Na raiz do projeto (onde está o arquivo `docker-compose.yml`), execute o comando abaixo:

```bash
docker compose up --build -d
```

💡 O parâmetro `--build` garante a compilação do código Java mais recente e o `-d` roda os containers em segundo plano.

## 📖 Documentação da API (Swagger)
Assim que o container estiver de pé, a documentação interativa com todos os endpoints, payloads e respostas esperadas estará disponível em:

🔗 http://localhost:8080/swagger-ui/index.html

## 🧪 Executando os Testes
Caso queira rodar a suíte de testes automatizados unitários e de integração da API localmente (requer JDK instalado):

```bash
./mvnw clean test
```

## ✉️ Contato e Feedback
Agradeço a oportunidade de participar deste processo seletivo e fico inteiramente à disposição para feedbacks, dúvidas técnicas ou apresentação do projeto!

- 📞 WhatsApp: +55 (11) 94540-2949

- 💼 LinkedIn: mizzzael606