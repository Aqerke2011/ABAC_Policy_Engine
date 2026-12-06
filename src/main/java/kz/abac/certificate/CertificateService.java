package kz.abac.certificate;

import java.util.Objects;
import java.util.UUID;
import kz.abac.engine.PolicyEngine;
import kz.abac.model.AccessRequest;
import kz.abac.model.Decision;
import kz.abac.model.Effect;

/**
 * Small domain example showing how the ABAC engine can protect a public service.
 * It does not issue a legally valid document; it is only a project demo.
 */
public final class CertificateService {
    private final PolicyEngine policyEngine;

    public CertificateService(PolicyEngine policyEngine) {
        this.policyEngine = Objects.requireNonNull(policyEngine);
    }

    public CertificateResult issue(AccessRequest request, String applicantName, String certificateType) {
        if (applicantName == null || applicantName.isBlank()
                || certificateType == null || certificateType.isBlank()) {
            Decision decision = new Decision(Effect.DENY, "INVALID_CERTIFICATE_DATA", java.util.List.of());
            return new CertificateResult(decision, applicantName, certificateType, null,
                    "Укажите ФИО заявителя и тип справки.");
        }

        Decision decision = policyEngine.evaluate(request);
        if (decision.effect() != Effect.PERMIT) {
            return new CertificateResult(decision, applicantName, certificateType, null,
                    "Выдача справки запрещена политикой доступа.");
        }

        String number = "CERT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return new CertificateResult(decision, applicantName, certificateType, number,
                "Справка успешно сформирована в демонстрационном режиме.");
    }
}
