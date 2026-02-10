import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Stack;

public class HtmlAnalyzer {
    
    /* Processamento do URL */
    public static void main(String[] args) {
        if (args.length != 1) {     // Verificacao de argumento, se vazio encerra, conforme requisito 5.a
            System.out.println("malformed HTML");
            return;
        }
        
        try {   // processamento propriamente dito
            String htmlContent = fetchHtmlContent(args[0]);
            String result = analyzeHtml(htmlContent);
            System.out.println(result);
        } catch (IOException e) {
            System.out.println("URL connection error"); // Argumento nao vazio, mas invalido conforme requisito 5.b
        }
    }
    
    /* Conexao com HTML */
    private static String fetchHtmlContent(String urlString) throws IOException {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection(); // Conexao propriamente dita, seguida de GET para validacao
        connection.setRequestMethod("GET");
        
        // Boa pratica de HTTP, necessario para o programa nao travar ou entrar em looping na requisicao
        connection.setConnectTimeout(5000);
        connection.setReadTimeout(5000);
        
        // Checagem da conexao
        if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {    // OK = codigo 200
            throw new IOException("URL connection error");  // Argumento valido, mas com falha de conexao, conforme requisito 5.b
        }
        
        // Leitura do HTML via buffer
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(connection.getInputStream()))) {
            
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            
            return content.toString();
        } finally {
            connection.disconnect(); // Boa pratica de desconexao
        }
    }
    
    /* Analise do HTML propriamente dita */
    private static String analyzeHtml(String htmlContent) {
        String[] lines = htmlContent.split("\n");
        Stack<String> tagStack = new Stack<>(); // Pilha de tags para facilitar o mapeamento conforme a profundidade aumentar, logica dos paes de Joao e Maria
        String deepestText = null;  // Saida final
        int maxDepth = -1;          // Maior profundidade encontrada
        int currentDepth = 0;       // Pivo para caminhar pelas profundidades, sera o tamanho da pilha
        
        // A ideia eh percorrer por todas as linhas, verificando as condicoes de cada uma e retornando a pilha mais funda
        for (String line : lines) {           
            String trimmedLine = line.trim(); // Remocao de espaco em branco para facilitacao de analise
            
            if (trimmedLine.isEmpty()) {    // Linhas em branco nao devem ser levadas em consideracao
                continue;
            }
            
            /* Caso 1. Eh tag de abertura, adiciona a pilha */
            if (isOpeningTag(trimmedLine)) {
                String tagName = extractTagName(trimmedLine);
                if (tagName == null) {
                    return "malformed HTML";  // TAG vazia, requisito 5.b
                }
                tagStack.push(tagName);
                currentDepth = tagStack.size();
            /* Caso 2. Eh tag de fechamento, retira da pilha */    
            } else if (isClosingTag(trimmedLine)) {
                if (tagStack.isEmpty()) {
                    return "malformed HTML"; // TAG de fechmaneto nao coerente, requisito 5.b
                }
                
                String tagName = extractTagName(trimmedLine);
                if (tagName == null) {
                    return "malformed HTML";    // TAG de fechmaneto nao coerente, requisito 5.b
                }
                               
                String lastOpeningTag = tagStack.peek(); // a TAG de fechamento deve bater com a ultima TAG coletada
                if (!lastOpeningTag.equals(tagName)) {
                    return "malformed HTML";
                }
                
                tagStack.pop(); // Desempilha e atualiza tamanho
                currentDepth = tagStack.size();
             /* Caso 3. Linha de texto, verifica se eh a mais funda e substitui */
            } else {
                currentDepth = tagStack.size();
                
                if (currentDepth > maxDepth) {
                    maxDepth = currentDepth;
                    deepestText = line.trim();
                }
            }
        }
        
        // Checagem final do fechamento das TAGS
        if (!tagStack.isEmpty()) {
            return "malformed HTML";
        }
        
        // Checagem se algum texto foi encontrado
        if (deepestText == null) {
            return "malformed HTML";
        }
        
        return deepestText;
    }
    
    /* Verifca se eh TAG de abertura */
    private static boolean isOpeningTag(String line) {
        return line.startsWith("<") && line.endsWith(">") && 
               !line.startsWith("</") && !line.contains("/>");
    }
    
    /* Verifca se eh TAG de fechamento */
    private static boolean isClosingTag(String line) {
        return line.startsWith("</") && line.endsWith(">");
    }
    
    /* Extrai as TAGs utilizadas para empilhamento */
    private static String extractTagName(String tagLine) {
        // Remove marcacoes de TAG
        String tagContent = tagLine.substring(1, tagLine.length() - 1);
        
        // Remove marcacao de TAG sobre fechamento
        if (tagContent.startsWith("/")) {
            tagContent = tagContent.substring(1);
        }
        
        // Remocao de espaco em branco, boa pratica
        tagContent = tagContent.trim();
        
        // TAGS com atributos devem ser desconsideradas conforme requitiso 4
        if (tagContent.isEmpty() || tagContent.contains(" ") || 
            tagContent.contains("/") || tagContent.contains("<") || 
            tagContent.contains(">")) {
            return null;
        }
        
        return tagContent;
    }
}