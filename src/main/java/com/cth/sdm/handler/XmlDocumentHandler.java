package com.cth.sdm.handler;

import org.springframework.stereotype.Component;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Component
public class XmlDocumentHandler implements DocumentHandler {

    @Override
    public boolean supports(String fileExtension) {
        return "xml".equalsIgnoreCase(fileExtension);
    }

    @Override
    public String extractMetadataAndText(InputStream inputStream) throws Exception {
        byte[] bytes = inputStream.readAllBytes();
        String content = new String(bytes, StandardCharsets.UTF_8);
        return "XML Document:\n" + content;
    }

    @Override
    public String getFileTypeDescription() {
        return "XML Document";
    }
}
