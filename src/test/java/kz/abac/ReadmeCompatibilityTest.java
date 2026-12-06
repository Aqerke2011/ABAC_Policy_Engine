package kz.abac;

import java.nio.file.Path;
import kz.abac.engine.DefaultPolicyEngine;
import kz.abac.loader.PolicyLoader;
import kz.abac.model.AccessRequest;
import kz.abac.model.Effect;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ReadmeCompatibilityTest {
    @Test
    void readmeTeacherDocumentExampleIsSupported() throws Exception {
        var path = Path.of(ReadmeCompatibilityTest.class.getResource("/policies.json").toURI());
        var engine = new DefaultPolicyEngine(new PolicyLoader().load(path));
        var request = new AccessRequest(AccessRequest.fields(
                "teacher", "corporate", "office", "10:00", "document", "read"));
        assertEquals(Effect.PERMIT, engine.evaluate(request).effect());
    }
}
