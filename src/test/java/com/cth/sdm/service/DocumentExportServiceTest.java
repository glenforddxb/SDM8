package com.cth.sdm.service;

import com.cth.sdm.model.AuditLog;
import com.cth.sdm.model.Deliverable;
import com.cth.sdm.repository.AuditLogRepository;
import com.cth.sdm.repository.DeliverableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

public class DocumentExportServiceTest {

    @Mock
    private DeliverableRepository deliverableRepository;
    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private DocumentExportService exportService;

    @BeforeEach
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testExportWord_Success() throws Exception {
        when(deliverableRepository.findAll()).thenReturn(Collections.singletonList(
                Deliverable.builder().docId("P001").phase("Prioritisation").docTitle("Title").docDescription("Desc").build()
        ));

        byte[] result = exportService.exportFunctionalSpecWord();
        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    public void testExportExcel_Success() throws Exception {
        when(deliverableRepository.findAll()).thenReturn(Collections.singletonList(
                Deliverable.builder().docId("P001").phase("Prioritisation").docTitle("Title").docDescription("Desc").build()
        ));
        when(auditLogRepository.findAll()).thenReturn(Collections.singletonList(
                AuditLog.builder().id(1L).username("admin").actionType("LOGIN").ipAddress("127.0.0.1").description("Desc").build()
        ));

        byte[] result = exportService.exportFunctionalSpecExcel();
        assertNotNull(result);
        assertTrue(result.length > 0);
    }

    @Test
    public void testExportPowerPoint_Success() throws Exception {
        byte[] result = exportService.exportFunctionalSpecPowerPoint();
        assertNotNull(result);
        assertTrue(result.length > 0);
    }
}
