import java.io.*;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class Main {

    private static final String IN_FILE_TXT = "src\\ru.demo.downloadmusic.music\\src.ru.demo\\downloadmusic\\inFile.txt";
    private static final String OUT_FILE_TXT = "src\\ru.demo.downloadmusic.music\\src.ru.demo\\downloadmusic\\outFile.txt";
    private static final String PATH_TO_MUSIC = "src\\ru.demo.downloadmusic.music\\src.ru.demo\\downloadmusic\\music\\";

    public static void main(String[] args) {
        new File(PATH_TO_MUSIC).mkdirs();

        String pageUrl;

        // ИСТОЧНИК inFile.txt (файл со списком URL страниц)
        // ПРИЕМНИК outFile.txt (файл для сохранения найденных MP3-ссылок)
        try (BufferedReader inFile = new BufferedReader(new FileReader(IN_FILE_TXT));
             BufferedWriter outFile = new BufferedWriter(new FileWriter(OUT_FILE_TXT))) {

            File inputFile = new File(IN_FILE_TXT);
            System.out.println("Проверяемый абсолютный путь inFile.txt: " + inputFile.getAbsolutePath());

            System.out.println("Начинаем извлечение ссылок из " + IN_FILE_TXT + "...");

            while ((pageUrl = inFile.readLine()) != null) {
                if (pageUrl.trim().isEmpty()) continue;
                System.out.println("Обрабатываем страницу: " + pageUrl);

                // ИСТОЧНИК веб-страница
                URL url = new URL(pageUrl);
                String pageContent;
                try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(url.openStream()))) {
                    pageContent = bufferedReader.lines().collect(Collectors.joining("\n"));
                }

                Pattern mp3UrlPattern = Pattern.compile("(?<='audio':\\s?\")[^\"]+\\.mp3(?=\")");
                Matcher matcher = mp3UrlPattern.matcher(pageContent);

                if (matcher.find()) {
                    String musicDownloadUrl = matcher.group();
                    outFile.write(musicDownloadUrl + "\r\n"); // ПРИЕМНИК: запись ссылки в outFile.txt
                    System.out.println(" Найдена ссылка: " + musicDownloadUrl);
                } else {
                    System.out.println(" Ссылка на MP3 не найдена на странице " + pageUrl);
                }
            }
            System.out.println("Извлечение ссылок завершено. Ссылки записаны в " + OUT_FILE_TXT);

        } catch (IOException e) {
            System.err.println("Ошибка при извлечении ссылок:");
            e.printStackTrace();
        }

        // ИСТОЧНИК outFile.txt (файл со списком MP3-ссылок для скачивания)
        try (BufferedReader musicFile = new BufferedReader(new FileReader(OUT_FILE_TXT))) {

            File outputFile = new File(OUT_FILE_TXT);
            System.out.println("Проверяемый абсолютный путь outFile.txt: " + outputFile.getAbsolutePath());

            String musicDownloadUrl;
            int count = 0;
            System.out.println("\nНачинаем скачивание музыки из " + OUT_FILE_TXT + "...");

            try {
                while ((musicDownloadUrl = musicFile.readLine()) != null) {
                    if (musicDownloadUrl.trim().isEmpty()) continue;

                    // ПРИЕМНИК: папка music/ (сохранение MP3-файлов)
                    String fileName = PATH_TO_MUSIC + "track_" + count + ".mp3";
                    System.out.println("Скачиваем: " + musicDownloadUrl + " -> " + fileName);
                    downloadUsingNIO(musicDownloadUrl, fileName);
                    System.out.println(" Скачано успешно!");
                    count++;
                }
            } catch (IOException e) {
                System.err.println("Ошибка при скачивании файла:");
                e.printStackTrace();
            }
            System.out.println("Скачивание музыки завершено.");
        } catch (IOException e) {
            System.err.println("Ошибка при чтении списка музыки для скачивания:");
            e.printStackTrace();
        }
    }

    private static void downloadUsingNIO(String strUrl, String file) throws IOException {
        // ИСТОЧНИК URL (прямая ссылка на MP3)
        URL url = new URL(strUrl);
        ReadableByteChannel byteChannel = Channels.newChannel(url.openStream());
        // ПРИЕМНИК локальный файл в папке music/
        FileOutputStream stream = new FileOutputStream(file);
        stream.getChannel().transferFrom(byteChannel, 0, Long.MAX_VALUE);
        stream.close();
        byteChannel.close();
    }
}