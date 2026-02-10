# Java_HtmlAnalyzer
Programa simples para encontrar trecho mais profundo em um HTML
A main faz uma verificacao inicial do argumento e checa a conexão com a URL, se positivo repassa para as funções de analizes dedicadas.
Então, é criada uma pilha de TAGs e as linhas do HTML são simplificadas. 
Utilizando a lógica de backtracking (miolo de pão de João e Maria), atualiza-se a profundidade atual com base na altura da pilha,
ao encontrar o fechamento, desempihla e atualiza a profundidade. 
Foram necessários tratamentos de strings mais refinados nas TAGs devido a alguns bugs encontrados.
Para mais dúvidas, acione Mihael-Scofield em Github.

## Requisitos Necessários
Ubuntu ou Windows com suporte a terminal bash pré-configurado.
Java 17 JDK. 

## Compilação
Em um terminal, na mesma pasta onde se encontra o HtmlAnalyzer.java, digite:
$ javac HtmlAnalyzer.java

## Execução
Em um terminal, na mesma pasta onde se encontra o HtmlAnalyzer.java, digite:
$ java HtmlAnalyzer <inserir-url>