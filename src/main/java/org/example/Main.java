package org.example;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {

    private static final HttpClient client = HttpClient.newHttpClient();
    private static final Gson gson = new Gson();
    public static void main(String[] args) {


            Scanner sc = new Scanner(System.in);
            String apiKey = "";

            int option;
            do {
                System.out.println("\n--- Menú de conversiones ---");
                System.out.println("1) USD -> MXN");
                System.out.println("2) EUR -> MXN");
                System.out.println("3) GBP -> MXN");
                System.out.println("4) JPY -> MXN");
                System.out.println("0) Salir");
                System.out.print("Selecciona una opción: ");
                String optLine = sc.nextLine().trim();
                try {
                    option = Integer.parseInt(optLine);
                } catch (NumberFormatException e) {
                    System.out.println("Opción no válida.");
                    option = -1;
                    continue;
                }

                if (option == 0) break;

                String from;
                switch (option) {
                    case 1 -> from = "USD";
                    case 2 -> from = "EUR";
                    case 3 -> from = "GBP";
                    case 4 -> from = "JPY";
                    default -> {
                        System.out.println("Opción no válida.");
                        continue;
                    }
                }

                System.out.print("Introduce la cantidad a convertir (" + from + "): ");
                String amtLine = sc.nextLine().trim();
                double amount;
                try {
                    amount = Double.parseDouble(amtLine);
                    if (amount < 0) throw new NumberFormatException();
                } catch (NumberFormatException e) {
                    System.out.println("Cantidad no válida.");
                    continue;
                }

                convertAndPrint(apiKey, from, "MXN", amount);

            } while (true);

            System.out.println("Saliendo...");
            sc.close();
        }

        private static void convertAndPrint(String apiKey, String from, String to, double amount) {
            String url = String.format("https://v6.exchangerate-api.com/v6/%s/pair/%s/%s/%.6f",
                    apiKey, from, to, amount);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();
            try {
                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                JsonObject json = JsonParser.parseString(response.body()).getAsJsonObject();
                String result = json.has("result") ? json.get("result").getAsString() : "";

                if ("success".equalsIgnoreCase(result)) {
                    double converted = json.get("conversion_result").getAsDouble();
                    double rate = json.get("conversion_rate").getAsDouble();
                    System.out.printf("%.4f %s = %.4f %s (tasa: %.6f)%n", amount, from, converted, to, rate);
                } else {
                    String err = json.has("error-type") ? json.get("error-type").getAsString() : response.body();
                    System.out.println("Error en la API: " + err);
                }
            } catch (IOException | InterruptedException ex) {
                System.out.println("Error en la solicitud: " + ex.getMessage());
                Thread.currentThread().interrupt();
            } catch (Exception ex) {
                System.out.println("Respuesta inesperada: " + ex.getMessage());
            }
        }
}