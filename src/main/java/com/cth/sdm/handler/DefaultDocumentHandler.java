package com.cth.sdm.handler;

import org.springframework.stereotype.Component;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Component
public class DefaultDocumentHandler implements DocumentHandler {

    @Override
    public boolean supports(String fileExtension) {
        // Fallback for any other file extension
        return true;
    }

    @Override
    public String extractMetadataAndText(InputStream inputStream) throws Exception {
        byte[] bytes = inputStream.readAllBytes();
        String text = new String(bytes, StandardCharsets.UTF_8);
        // limit preview size for binary / heavy text files
        if (text.length() > 2000) {
            text = text.substring(0, 2000) + "... [truncated]";
        }
        return "Plain Text / Generic File Stream:\n" + text;
    }

    @Override
    public String getFileTypeDescription() {
        return "Generic/Text Document";
    }
}
