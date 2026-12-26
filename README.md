# Employee API

Projeto de estudo com **Java 21**, **Spring Boot 4.2.1** e **Spring Cloud 2026.0.1**.
A API cadastra funcionários no PostgreSQL e consulta o endereço pelo CEP. Quando o serviço de endereços falha, o Resilience4j aciona a consulta ao Redis.

![Java 21](https://img.shields.io/badge/-Java%2021-007396?style=flat-square&logo=java&logoColor=white)
[![Spring Boot](https://img.shields.io/badge/-Spring%20Boot-6DB33F?style=flat-square&logo=spring&logoColor=white)](https://spring.io/projects/spring-boot)
[![Resilience4j](https://img.shields.io/badge/-Resilience4j-F55749?style=flat-square&logo=java&logoColor=white)](https://resilience4j.github.io/resilience4j/)
[![Grafana](https://img.shields.io/badge/-Grafana-F46800?style=flat-square&logo=grafana&logoColor=white)](https://grafana.com/)
[![Prometheus](https://img.shields.io/badge/-Prometheus-E6522C?style=flat-square&logo=prometheus&logoColor=white)](https://prometheus.io/)
[![Swagger](https://img.shields.io/badge/-Swagger-85EA2D?style=flat-square&logo=swagger&logoColor=black)](https://swagger.io/)
[![Redis](https://img.shields.io/badge/-Redis-DC382D?style=flat-square&logo=redis&logoColor=white)](https://redis.io/)

## Executar localmente

Use o JDK 21 e o Docker Compose. O Maven Wrapper baixa o Maven 3.9.16.

```sh
docker compose up -d postegre_db redis mongo api
./mvnw -DskipTests clean package
java -jar target/employee-api-0.0.1-SNAPSHOT.war
```

O serviço `api` do Compose é a API de **endereços**. A API de funcionários roda pelo WAR na porta 8082. A imagem de endereços é amd64 e pode precisar de emulação em máquinas ARM.

Em um volume PostgreSQL novo, o Compose cria o banco `employeedb`. Se o volume já existir e o banco estiver ausente, crie-o sem apagar o volume.

```sh
docker compose exec postegre_db createdb -U maia employeedb
```

| Configuração | Valor local |
| --- | --- |
| `PORT` | `8082` |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost/employeedb` |
| `SPRING_DATA_REDIS_HOST` | `localhost` |
| `SPRING_DATA_REDIS_PORT` | `6379` |
| `API_BASE_URL_ADDRESS` | `http://localhost:8088` |

Para usar outro banco, defina também `SPRING_DATASOURCE_USERNAME` e `SPRING_DATASOURCE_PASSWORD`. Para construir a imagem da aplicação, use `docker build -t employee-api:4.2.1-local .`. Dentro do contêiner, configure os hosts dos serviços pela rede Docker.

## Swagger UI

Com a aplicação em execução, abra o [Swagger UI](http://localhost:8082/swagger-ui.html).
A especificação também está disponível em [JSON](http://localhost:8082/v3/api-docs) e [YAML](http://localhost:8082/v3/api-docs.yaml).
Se alterar `PORT`, ajuste a porta dos links. A interface envia as chamadas para `/api/v1` na mesma instância.

1. Em **POST /employees**, escolha o exemplo de cadastro, clique em **Try it out** e depois em **Execute**. Essa operação grava um funcionário no banco configurado.
2. Na resposta **201**, copie a matrícula ao final do cabeçalho `Location`.
3. Em **GET /employees/{enroll}**, clique em **Try it out**, substitua o exemplo pela matrícula e execute a consulta.
4. Para observar uma resposta **422**, repita o cadastro ou selecione o exemplo de CPF inválido. Use uma matrícula inexistente para observar a resposta **404**.

O [contrato de funcionários](src/main/resources/swagger/API-MS-REGISTRATION-OF-EMPLOYEE.yml) alimenta o OpenAPI Generator e o Swagger UI via springdoc. Para atualizar a documentação, edite o contrato e reconstrua o WAR. O contrato de endereços descreve um serviço externo.

## Cadastrar e consultar

Use um CEP que exista na API de endereços. Confira a resposta antes do cadastro.

```sh
curl -i 'http://localhost:8088/api/v1/addresses/find-by-zipcode?zipCode=01001-000'

curl -i -X POST http://localhost:8082/api/v1/employees \
  -H 'Content-Type: application/json' \
  -d '{"name":"Pessoa Exemplo","cpf":"12345678909","email":"estudo@example.org","zipCode":"01001-000"}'
```

O cadastro retorna `201`. Consulte a URL do cabeçalho `Location` com `GET /api/v1/employees/{enroll}`. Matrícula inexistente retorna `404`. CPF inválido, CPF duplicado ou e-mail duplicado retornam `422`.

## Circuit breaker e cache

![Fluxo do circuit breaker](img/circuit_breake.png)

O `RestClient` aguarda até 2 segundos pela conexão e até 5 segundos pela leitura da resposta. O limite de 100 ms do circuito classifica chamadas lentas e não interrompe a requisição. Cada resposta válida alimenta o hash `address` do Redis, usando o CEP como campo. O serializador do Jackson 3 lê o JSON gravado pela versão anterior.

1. Com o circuito fechado, cada consulta tenta acessar a API de endereços.
2. O circuito abre quando, nas últimas seis chamadas, pelo menos 50% falham ou pelo menos 80% demoram mais de 100 ms.
3. Em caso de falha ou circuito aberto, a aplicação procura o endereço no Redis. Sem endereço disponível, responde `503` com o código `SERVICE_UNAVAILABLE`.
4. Após 60 segundos, o circuito passa para `HALF_OPEN` e permite três chamadas para reavaliar o serviço.

Para observar o fallback, consulte um funcionário, interrompa o serviço `api` com `docker compose stop api` e repita a consulta. Reinicie o serviço com `docker compose start api`.

- [Estado do circuito, PostgreSQL e Redis](http://localhost:8082/actuator/health)
- [Informações da aplicação](http://localhost:8082/actuator/info)
- [Métricas](http://localhost:8082/actuator/metrics)
- [Prometheus](http://localhost:8082/actuator/prometheus)

![Fluxo de consulta](img/fluxo.png)

## Contratos e dependências

O [pom.xml](pom.xml) usa o parent do Spring Boot e o BOM do Spring Cloud para gerenciar as versões. O OpenAPI Generator gera as interfaces e os modelos Jakarta durante o build. Edite os [contratos OpenAPI](src/main/resources/swagger), pois os arquivos em `target/generated-sources` são recriados pelo Maven. O contrato de funcionários gera o modelo compartilhado `AddressResponseVO` e o contrato de endereços gera apenas a interface.

A [configuração](src/main/resources/application.yaml) define a janela do circuito e os limites das métricas. O [cliente de endereços](src/main/java/com/dmaia/software/employeeapi/integrations/AddressApiIntegration.java) implementa o fallback.

## SonarQube opcional

Com o SonarQube em execução, defina a variável de ambiente `SONAR_TOKEN` no terminal e execute o comando sem incluir o token no repositório.

```sh
./mvnw -DskipTests clean verify sonar:sonar -Dsonar.projectKey=employee-service -Dsonar.host.url=http://localhost:9000
```

## Referências

- [Spring Boot](https://docs.spring.io/spring-boot/)
- [Resilience4j](https://resilience4j.readme.io/docs/circuitbreaker)
- [OpenAPI Generator](https://openapi-generator.tech/docs/generators/spring/)
- [SonarQube](https://www.sonarsource.com/)
- [Grafana Loki](https://grafana.com/docs/loki/latest/)
- [Grafana](https://grafana.com/oss/grafana/)
