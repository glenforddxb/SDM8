package com.cth.sdm.handler;

import org.apache.poi.sl.usermodel.Slide;
import org.apache.poi.sl.usermodel.SlideShow;
import org.apache.poi.xslf.usermodel.XMLSlideShow;
import org.springframework.stereotype.Component;

import java.io.InputStream;

@Component
public class PowerPointDocumentHandler implements DocumentHandler {

    @Override
    public boolean supports(String fileExtension) {
        return "pptx".equalsIgnoreCase(fileExtension) || "ppt".equalsIgnoreCase(fileExtension);
    }

    @Override
    public String extractMetadataAndText(InputStream inputStream) throws Exception {
        StringBuilder sb = new StringBuilder();
        try (SlideShow<?, ?> slideShow = new XMLSlideShow(inputStream)) {
            sb.append("PowerPoint Presentation (Slides: ").append(slideShow.getSlides().size()).append(")\n");
            int slideIndex = 1;
            for (Slide<?, ?> slide : slideShow.getSlides()) {
                sb.append("Slide ").append(slideIndex++).append(" Title: ").append(slide.getTitle()).append("\n");
            }
        }
        return sb.toString();
    }

    @Override
    public String getFileTypeDescription() {
        return "PowerPoint Presentation";
    }
}
