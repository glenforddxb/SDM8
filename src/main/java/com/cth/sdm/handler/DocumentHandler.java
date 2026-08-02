package com.cth.sdm.handler;

import java.io.InputStream;

public interface DocumentHandler {
    boolean supports(String fileExtension);
    String extractMetadataAndText(InputStream inputStream) throws Exception;
    String getFileTypeDescription();
}
