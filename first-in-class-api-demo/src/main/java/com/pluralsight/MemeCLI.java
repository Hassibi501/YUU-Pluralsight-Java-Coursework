package com.pluralsight;

import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.regex.*;

public class MemeCLI {
    public static void main(String[] args) throws Exception {
        var in = new java.util.Scanner(System.in);
        var http = HttpClient.newHttpClient();

        System.out.print("First line of text: ");
        String top = in.nextLine();

        System.out.print("Second line of text: ");
        String bottom = in.nextLine();

        System.out.print("Imgflip API key: ");
        String key = in.nextLine();

        String form = "template_id=181913649"
                + "&username=" + enc("YOUR_USERNAME")
                + "&password=" + enc("YOUR_PASSWORD")
                + "&text0=" + enc(top)
                + "&text1=" + enc(bottom);

        var request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.imgflip.com/caption_image"))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .header("Authorization", "Bearer " + key)
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();

        String response = http.send(request,
                HttpResponse.BodyHandlers.ofString()).body();

        Matcher m = Pattern.compile("\"url\"\\s*:\\s*\"([^\"]+)\"")
                .matcher(response);

        if (response.contains("\"success\":true") && m.find()) {
            String url = m.group(1).replace("\\/", "/");
            System.out.println("\nYour meme is ready!");
            System.out.println(url);
            System.out.println("Click: " + url);
        } else {
            System.out.println("Error: " + response);
        }
    }

    static String enc(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}