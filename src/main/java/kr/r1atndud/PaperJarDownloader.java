package kr.r1atndud;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.net.ssl.HttpsURLConnection;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Scanner;

public class PaperJarDownloader {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter Bukkit version: ");
        String input_Version = scanner.nextLine();

        try {
            InputStream inputStream = PaperJarDownloader.class.getClassLoader().getResourceAsStream("paper-version.json");

            if (inputStream == null) {
                System.out.println("No json file found");
                return;
            }

            JsonObject json = JsonParser.parseReader(new InputStreamReader(inputStream)).getAsJsonObject();
            String version = input_Version.equals("latest") ? json.get("latest").getAsString() : input_Version;
            JsonObject versions = json.getAsJsonObject("versions");

            if (!versions.has(version)) {
                System.out.println("Paper Version not found");
            }

            String downloadUrl = versions.get(version).getAsString();
            String fileName = "bukkit-" + version + ".jar";

            String userHome = System.getProperty("user.home");
            File desktopDir = new File(userHome, "Desktop");
            File serverDir = new File(desktopDir, "server");

            if (!serverDir.exists()) {
                if (serverDir.mkdirs()) {
                    System.out.println("Minecraft server folder created!");
                } else {
                    System.out.println("Folder creation failed");
                }
            }

            File outputFile = new File(serverDir, fileName);

            System.out.println("Bukkit File URL: " + downloadUrl);
            System.out.println("Download Folder: " + outputFile.getAbsolutePath());

            HttpsURLConnection connection = (HttpsURLConnection) new URL(downloadUrl).openConnection();
            connection.setRequestMethod("GET");

            try (InputStream fileStream = connection.getInputStream()) {
                Files.copy(fileStream, outputFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                System.out.println("Download completed");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error occurred :" + e.getMessage());
        }
    }
}
