package kz.abac.certificate;

import kz.abac.model.Decision;

/** Result of the demonstration government certificate service. */
public record CertificateResult(
        Decision decision,
        String applicantName,
        String certificateType,
        String certificateNumber,
        String message) {

    public boolean issued() {
        return certificateNumber != null;
    }
}
