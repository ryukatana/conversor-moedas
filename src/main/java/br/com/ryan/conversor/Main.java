package br.com.ryan.conversor;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();
    private static final String API_KEY = System.getenv("EXCHANGERATE_API_KEY");
    private static final String API_URL = "https://v6.exchangerate-api.com/v6/%s/latest/%s";

    public static void main(String[] args) {
        Locale.setDefault(Locale.US);

        if (API_KEY == null || API_KEY.isBlank()) {
            System.out.println("Defina a variavel EXCHANGERATE_API_KEY com sua chave da ExchangeRate-API.");
            return;
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            String option = scanner.nextLine().trim();

            try {
                switch (option) {
                    case "1":
                        convert(scanner, "USD", "ARS");
                        break;
                    case "2":
                        convert(scanner, "ARS", "USD");
                        break;
                    case "3":
                        convert(scanner, "USD", "BRL");
                        break;
                    case "4":
                        convert(scanner, "BRL", "USD");
                        break;
                    case "5":
                        convert(scanner, "USD", "COP");
                        break;
                    case "6":
                        convert(scanner, "COP", "USD");
                        break;
                    case "0":
                        running = false;
                        System.out.println("Encerrado.");
                        break;
                    default:
                        System.out.println("Opcao invalida.");
                }
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
            }

            System.out.println();
        }
    }

    private static void printMenu() {
        System.out.println("=== Conversor de Moedas ===");
        System.out.println("1) Dolar => Peso Argentino");
        System.out.println("2) Peso Argentino => Dolar");
        System.out.println("3) Dolar => Real Brasileiro");
        System.out.println("4) Real Brasileiro => Dolar");
        System.out.println("5) Dolar => Peso Colombiano");
        System.out.println("6) Peso Colombiano => Dolar");
        System.out.println("0) Sair");
        System.out.print("Escolha: ");
    }

    private static void convert(Scanner scanner, String from, String to) throws IOException, InterruptedException {
        System.out.print("Valor em " + from + ": ");
        String input = scanner.nextLine().trim().replace(",", ".");
        double amount = Double.parseDouble(input);

        double rate = getRate(from, to);
        double result = amount * rate;

        System.out.printf(Locale.US, "%.2f %s = %.2f %s%n", amount, from, result, to);
        System.out.printf(Locale.US, "Taxa atual: 1 %s = %.4f %s%n", from, rate, to);
    }

    private static double getRate(String base, String target) throws IOException, InterruptedException {
        String url = String.format(API_URL, API_KEY, base);
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = HTTP_CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Falha HTTP: " + response.statusCode());
        }

        JsonObject data = JsonParser.parseString(response.body()).getAsJsonObject();
        if (data == null || !data.has("result") || !"success".equalsIgnoreCase(data.get("result").getAsString())) {
            throw new IllegalStateException("Resposta invalida da API.");
        }

        if (!data.has("conversion_rates")) {
            throw new IllegalStateException("Campo conversion_rates nao encontrado.");
        }
        JsonObject rates = data.getAsJsonObject("conversion_rates");
        if (rates == null || !rates.has(target)) {
            throw new IllegalStateException("Moeda nao encontrada na resposta: " + target);
        }

        return rates.get(target).getAsDouble();
    }
}
