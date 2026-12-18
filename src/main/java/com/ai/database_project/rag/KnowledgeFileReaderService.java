package com.ai.database_project.rag;

import org.springframework.ai.document.Document;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;



@Service
public class KnowledgeFileReaderService {

    public List<Document> readKnowledgeFiles() throws IOException {

        PathMatchingResourcePatternResolver resolver =
                new PathMatchingResourcePatternResolver();

        Resource[] resources = resolver.getResources(
                "classpath:knowledge/**/*.txt"
        );

        List<Document> documents = new ArrayList<>();

        for (Resource resource : resources) {

            String content = new String(
                    resource.getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8
            );

            String path = resource.getURL().getPath();

            String[] parts = path.split("/");

            String databaseType =
                    parts[parts.length - 2].toUpperCase();

            String fileName =
                    parts[parts.length - 1];

            String topic = fileName
                    .replace(".txt", "")
                    .replace("-", "_")
                    .toUpperCase();

            Document document = new Document(
                    content,
                    Map.of(
                            "databaseType", databaseType,
                            "topic", topic,
                            "source", fileName
                    )
            );

            documents.add(document);
        }

        return documents;
    }
}
