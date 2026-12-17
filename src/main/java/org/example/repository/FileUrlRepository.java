package org.example.repository;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;


import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.List;
import java.util.stream.Collectors;

public class FileUrlRepository implements Repository {

    private static final Logger logger = LogManager.getLogger(FileUrlRepository.class);

    @Override
    public List<String> load() {
        Path path = Path.of("links.txt");

        try {
            logger.debug("Чтение файла: {} ",path);
            List<String> files = Files.readAllLines(
                    path
            );
             logger.info("Файл прочитан, всего элементов: {} ",files.size());
            return files.stream()
                    .filter(line->line!=null&&!line.isBlank())
                    .toList();

        } catch (IOException e) {
            logger.warn("Ошибка чтения файла: {}",path.toAbsolutePath(), e);
            return List.of();
        }

    }
}
