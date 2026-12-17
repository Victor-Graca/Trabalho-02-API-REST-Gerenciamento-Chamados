# API REST para gerenciamento de chamados de suporte técnico (Trabalho 02)

O Trabalho 02 apresentado é uma evolução direta da API desenvolvida no Trabalho 01. Todas as funcionalidades e endpoints do trabalho anterior foram mantidos, mas o armazenamento em memória foi substituído por persistência em banco de dados PostgreSQL utilizando Spring Data JPA, Repository, além de operações completas de CRUD e DTOs.

# Análise técnica do Trabalho 02:

## Quais alterações foram realizadas em relação ao Trabalho 01:
No Trabalho 01, a API guardava os chamados em um ArrayList dentro do ChamadoController e só possuía operações de GET e POST. Com o Trabalho 02, o projeto foi adaptado para trabalhar com banco de dados relacional, além de contar com uma separação melhor entre as camadas.

Primeiro, foram adicionadas no pom.xml as dependências do Spring Data JPA (spring-boot-starter-data-jpa), validação (spring-boot-starter-validation) e o driver do PostgreSQL (postgresql), além das configurações de conexão com o banco no arquivo application.properties.

A classe Chamado passou a ser uma entidade JPA mapeada para a tabela chamados no banco, mantendo exatamente os mesmos atributos do Trabalho 01 (id, titulo, solicitante, setor, prioridade e status). Foi criada a interface ChamadoRepository estendendo JpaRepository para auxiliar na realização das consultas e operações no banco, e a classe DadosIniciais na pasta config para cadastrar os 10 chamados fictícios iniciais, idênticos aos do Trabalho 01, apenas quando a tabela ainda está vazia.

Também foi criada a pasta dto com ChamadoEntradaDTO, ChamadoSaidaDTO e ResumoDTO (que estava anteriormente dentro de ChamadoController), separando os dados recebidos e retornados pela API da entidade JPA. Por fim, o ChamadoController foi atualizado para utilizar o ChamadoRepository e os DTOs em todos os 8 endpoints que já existiam, além de ter a inclusão de um endpoint PUT /chamados/{id} para atualizar um chamado e um endpoint DELETE /chamados/{id} para excluir um chamado.

---

## Como o Spring Data JPA e o Repository substituíram o armazenamento em memória:
No Trabalho 01, o ChamadoController tinha uma lista ArrayList com os 10 chamados e uma variável contadorId para gerar os IDs manualmente, além de usar streams do Java para filtrar por setor, prioridade, título, chamados críticos e montar o resumo.

No Trabalho 02, o ArrayList e o contadorId foram removidos do controller, passando a receber o ChamadoRepository por injeção de dependência no construtor. Como ChamadoRepository estende JpaRepository<Chamado, Long>, o Spring Data JPA gera automaticamente em tempo de execução toda a implementação dos métodos básicos de acesso ao banco, como findAll, findById, save, delete e count.

Para os filtros que existiam no Trabalho 01, foram declarados os métodos derivados do repository, sendo esses métodos findBySetorIgnoreCase, findByPrioridade, findByTituloContainingIgnoreCase, findByPrioridadeAndStatusNot e countByStatus. O Spring Data JPA lê o nome de cada método e traduz automaticamente para comandos SQL executados diretamente no PostgreSQL, eliminando a necessidade de manter e filtrar listas na memória RAM e simplificando a implementação das operações CRUD.

---

## Como funciona a persistência dos chamados no PostgreSQL:
A persistência começa no mapeamento da classe Chamado com as annotations @Entity para mapear a classe Chamado para uma tabela e @Table(name = "chamados") para dar o nome chamados à tabela. O atributo id usa @Id e @GeneratedValue(strategy = GenerationType.IDENTITY) para que o próprio PostgreSQL gere os ids dos chamados automaticamente. Os atributos prioridade e status usam @Enumerated(EnumType.STRING) para serem gravados como texto na tabela, e as demais colunas usam @Column com tamanho definido e nullable = false, equivalente a NOT NULL no SQL.

No arquivo application.properties, a propriedade spring.jpa.hibernate.ddl-auto=update faz com que o Hibernate crie ou atualize a tabela chamados automaticamente ao iniciar a aplicação. Quando a API sobe pela primeira vez, a classe DadosIniciais executa um CommandLineRunner que verifica se chamados.count() > 0. Se o banco estiver vazio, os 10 chamados iniciais são inseridos no banco. Nas próximas vezes em que a aplicação for reiniciada, desde que exista pelo menos um chamado, DadosIniciais não faz nada para não duplicar registros.

Como o PostgreSQL roda no Docker usando o volume chamados_pgdata, cada cadastro, atualização ou exclusão feita pela API é gravada em disco no banco de dados. Assim, mesmo que a aplicação Spring Boot seja parada e iniciada novamente, todos os chamados cadastrados, alterados ou excluídos permanecem exatamente como estavam.

---

## Qual é a diferença entre entidade JPA e DTO:
A entidade JPA representa diretamente a estrutura da tabela no banco de dados. Ela carrega as annotations de mapeamento do Jakarta Persistence (@Entity, @Table, @Id, @Column, @Enumerated) e é usada pelo Hibernate e pelo ChamadoRepository para ler e gravar dados no banco.

Já o DTO representa o contrato de dados das requisições e respostas HTTP em JSON, evitando expor a entidade do banco diretamente para requisições de API. No projeto, foram criados os records ChamadoEntradaDTO, que é usado no POST e no PUT, contendo apenas os campos que o cliente pode enviar, sem o id, e com validações @NotBlank e @NotNull ativadas pelo @Valid no controller, ChamadoSaidaDTO, que converte a entidade Chamado para a resposta JSON a partir do método estático "de" e ResumoDTO, que é usado no endpoint /chamados/resumo. O uso de DTOs separa a API do banco de dados e garante um JSON sempre padronizado.

---

## Como funcionam as operações de atualização e exclusão:
Tanto a atualização quanto a exclusão começam chamando o método obter(Long id) no ChamadoController. Esse método consulta repository.findById(id) no banco de dados e, caso o registro não exista, lança uma ResponseStatusException com HttpStatus.NOT_FOUND, fazendo o Spring devolver automaticamente o erro HTTP 404 Not Found.

Na atualização, feita pelo endpoint PUT /chamados/{id}, o controller recebe o ChamadoEntradaDTO validado com @Valid, busca o chamado para verificar se existe com obter(id) e atualiza os atributos do objeto encontrado, mantendo o status atual caso não seja enviado. Depois, chama repository.save(chamado) para registrar no banco. Como esse objeto já possui o id existente no banco, o Hibernate executa um UPDATE modificando o registro sem criar outro, e o endpoint retorna HTTP 200 OK com o ChamadoSaidaDTO atualizado.

Na exclusão, feita pelo endpoint DELETE /chamados/{id}, o controller verifica se o chamado existe com obter(id) e chama repository.delete(chamado) caso o chamado seja encontrado, que executa um DELETE, removendo o registro da tabela chamados. Em seguida, retorna ResponseEntity.noContent().build(), respondendo com status HTTP 204 No Content sem corpo na resposta.

---

# Requisições HTTP da etapa de testes:

As 15 requisições da etapa de testes e demonstração foram organizadas no arquivo requisicoes.http, localizado na raiz do projeto.

Para realizar os testes, foi utilizada a extensão REST Client feita por Huachao Mao no VS Code, permitindo executar as requisições diretamente pelo editor sem a necessidade de ferramentas externas como Postman ou Insomnia.

---

# Como configurar e executar a aplicação e o banco de dados:

Para rodar o projeto localmente, é necessário ter o Java 17 ou superior e o Docker instalados. A aplicação já vem configurada no arquivo src/main/resources/application.properties para se conectar ao PostgreSQL em localhost:5433, usando o banco chamados, com usuário chamados e senha chamados.

Primeiro, crie e inicie o PostgreSQL no Docker pelo terminal:

```bash
docker run -d --name chamados-db \
  -e POSTGRES_DB=chamados -e POSTGRES_USER=chamados \
  -e POSTGRES_PASSWORD=chamados -p 5433:5432 \
  -v chamados_pgdata:/var/lib/postgresql/data postgres:17
```

Se o PostgreSQL já estiver criado no Docker, basta iniciar com:

```bash
docker start chamados-db
```

Para confirmar que o banco está pronto para aceitar conexões, execute:

```bash
docker exec chamados-db pg_isready -U chamados -d chamados
```

Com o banco rodando, acesse a raiz do projeto pelo terminal e execute a aplicação Spring Boot com o comando abaixo:

```bash
./mvnw spring-boot:run
```

A API poderá ser acessada na porta 8080 : http://localhost:8080
