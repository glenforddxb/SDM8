package com.cth.sdm.handler;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.InputStream;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DocumentHandlerFactory {

    private final List<DocumentHandler> handlers;
    private final DefaultDocumentHandler defaultHandler;

    public DocumentHandler getHandler(String filename) {
        if (filename == null || !filename.contains(".")) {
            return defaultHandler;
        }
        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        return handlers.stream()
                .filter(h -> !(h instanceof DefaultDocumentHandler))
                .filter(h -> h.supports(extension))
                .findFirst()
                .orElse(defaultHandler);
    }

    public String processDocument(String filename, InputStream inputStream) {
        try {
            DocumentHandler handler = getHandler(filename);
            return handler.extractMetadataAndText(inputStream);
        } catch (Exception e) {
            return "Error parsing document content: " + e.getMessage();
        }
    }
}
