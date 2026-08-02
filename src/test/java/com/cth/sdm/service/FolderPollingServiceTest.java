package com.cth.sdm.service;

import com.cth.sdm.handler.DocumentHandlerFactory;
import com.cth.sdm.model.Deliverable;
import com.cth.sdm.model.Submission;
import com.cth.sdm.repository.AuditLogRepository;
import com.cth.sdm.repository.DeliverableRepository;
import com.cth.sdm.repository.SubmissionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.File;
import java.io.FileWriter;
import java.io.InputStream;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class FolderPollingServiceTest {

    @Mock
    private SettingService settingService;
    @Mock
    private DocumentHandlerFactory handlerFactory;
    @Mock
    private SubmissionRepository submissionRepository;
    @Mock
    private DeliverableRepository deliverableRepository;
    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private FolderPollingService folderPollingService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testPollFolder_Success() throws Exception {
        // Arrange
        String pollDir = "./test_polls";
        File dir = new File(pollDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File testFile = new File(dir, "TST_v1.0.0_BRD_P005.txt");
        try (FileWriter writer = new FileWriter(testFile)) {
            writer.write("Hello polling world");
        }

        when(settingService.getPollingFolderPath()).thenReturn(pollDir);
        when(deliverableRepository.findByDocId("P005")).thenReturn(Optional.of(new Deliverable()));
        when(handlerFactory.processDocument(anyString(), any(InputStream.class))).thenReturn("Hello polling world text extraction");

        // Act
        folderPollingService.pollFolder();

        // Assert
        verify(submissionRepository, times(1)).save(any(Submission.class));
        verify(auditLogRepository, times(1)).save(any());

        // Cleanup
        if (testFile.exists()) {
            testFile.delete();
        }
        if (dir.exists()) {
            dir.delete();
        }
    }
}
