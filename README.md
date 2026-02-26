# Conversor de Moedas (Java + ExchangeRate-API)

Aplicacao de linha de comando (CLI) em Java para conversao de moedas em tempo real, consumindo cotacoes da [ExchangeRate-API](https://www.exchangerate-api.com/).

O projeto foi desenvolvido com foco em simplicidade, organizacao e boas praticas basicas de integracao HTTP em Java 17.

## Objetivo do projeto

Permitir que o usuario converta valores entre moedas especificas usando uma API externa de cotacao, com um menu interativo no terminal.

## Funcionalidades atuais

- Menu interativo no terminal.
- Conversao em tempo real para os pares:
1. USD -> ARS
2. ARS -> USD
3. USD -> BRL
4. BRL -> USD
5. USD -> COP
6. COP -> USD
- Leitura da chave da API por variavel de ambiente (`EXCHANGERATE_API_KEY`).
- Consumo HTTP com `java.net.http.HttpClient`.
- Parse de JSON com `Gson`.
- Validacoes de erro para:
- chave ausente
- falha HTTP
- resposta invalida da API
- moeda ausente no payload

## Tecnologias utilizadas

- Java 17
- Maven
- Gson (`com.google.code.gson:gson:2.13.2`)
- ExchangeRate-API (servico externo de cotacoes)

## Estrutura do projeto

```text
conversor-moedas/
|- src/
|  \- main/
|     \- java/
|        \- br/com/ryan/conversor/
|           \- Main.java
|- pom.xml
\- README.md
```

## Como a aplicacao funciona

1. Ao iniciar, o programa define `Locale.US` para padronizar formatacao numerica.
2. Valida se a variavel `EXCHANGERATE_API_KEY` foi configurada.
3. Exibe um menu com opcoes de conversao.
4. O usuario escolhe uma opcao e informa o valor.
5. A aplicacao consulta a ExchangeRate-API usando a moeda base.
6. Extrai a taxa da moeda destino no JSON (`conversion_rates`).
7. Calcula: `valor_convertido = valor_informado * taxa`.
8. Exibe resultado e taxa atual.

## Requisitos

- Java 17 instalado
- Maven instalado
- Chave valida da ExchangeRate-API
- Conexao com internet no momento da conversao

## Configuracao da chave da API

Crie sua chave em: [https://www.exchangerate-api.com/](https://www.exchangerate-api.com/)

Depois, defina a variavel de ambiente:

### Windows (PowerShell)

```powershell
$env:EXCHANGERATE_API_KEY="SUA_CHAVE_AQUI"
```

Para persistir no usuario (novos terminais):

```powershell
[System.Environment]::SetEnvironmentVariable("EXCHANGERATE_API_KEY","SUA_CHAVE_AQUI","User")
```

### Linux/macOS (bash/zsh)

```bash
export EXCHANGERATE_API_KEY="SUA_CHAVE_AQUI"
```

## Exemplo de uso

```text
=== Conversor de Moedas ===
1) Dolar => Peso Argentino
2) Peso Argentino => Dolar
3) Dolar => Real Brasileiro
4) Real Brasileiro => Dolar
5) Dolar => Peso Colombiano
6) Peso Colombiano => Dolar
0) Sair
Escolha: 3
Valor em USD: 10
10.00 USD = 57.30 BRL
Taxa atual: 1 USD = 5.7300 BRL
```

## Tratamento de erros implementado

- Se a chave nao estiver definida, o programa encerra com mensagem orientativa.
- Se a API responder com status diferente de `200`, gera erro de falha HTTP.
- Se o campo `result` nao vier como `success`, a resposta e tratada como invalida.
- Se `conversion_rates` nao existir ou nao tiver a moeda desejada, o programa informa erro especifico.

## Autor

Ryan
