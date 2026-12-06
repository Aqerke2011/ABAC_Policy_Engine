package kz.abac;

import java.nio.file.Path;
import kz.abac.certificate.CertificateService;
import kz.abac.loader.PolicyLoader;
import kz.abac.model.AccessRequest;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CertificateServiceTest {
    private static CertificateService service;

    @BeforeAll
    static void loadService() throws Exception {
        var path = Path.of(CertificateServiceTest.class.getResource("/policies.json").toURI());
        service = new CertificateService(new kz.abac.engine.DefaultPolicyEngine(new PolicyLoader().load(path)));
    }

    @Test
    void employeeCanReceiveCertificateDuringOfficeHours() {
        var request = new AccessRequest(AccessRequest.fields(
                "employee", "corporate", "office", "10:00", "certificate", "issue"));
        var result = service.issue(request, "Иванов Иван Иванович", "Справка о доходах");
        assertTrue(result.issued());
        assertTrue(result.certificateNumber().startsWith("CERT-"));
    }

    @Test
    void personalDeviceIsDenied() {
        var request = new AccessRequest(AccessRequest.fields(
                "employee", "personal", "office", "10:00", "certificate", "issue"));
        var result = service.issue(request, "Иванов Иван Иванович", "Справка о доходах");
        assertFalse(result.issued());
        assertEquals("EXPLICIT_DENY", result.decision().reason());
    }

    @Test
    void missingApplicantDataIsDenied() {
        var request = new AccessRequest(AccessRequest.fields(
                "employee", "corporate", "office", "10:00", "certificate", "issue"));
        var result = service.issue(request, "", "Справка о доходах");
        assertFalse(result.issued());
        assertEquals("INVALID_CERTIFICATE_DATA", result.decision().reason());
    }
}
