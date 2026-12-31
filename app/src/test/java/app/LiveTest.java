package app;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.skiptherest.quarkus.SkipTheRest;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.inject.Inject;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Asks the live API. */
@QuarkusTest
class LiveTest {
    @Inject
    SoftwareHelper helper;

    @Inject
    SkipTheRest software;

    @Test
    @ActivateRequestContext
    void aModelCanAskWhatAToolCosts() {
        String answer = helper.answer("What does Acuity Scheduling cost for 20 people?");
        assertTrue(answer.contains("a_month") && answer.contains("seen_at"), answer);
    }

    @Test
    void codeCanAskToo() {
        assertTrue(software.find("booking appointments", 6).contains("skiptherest.com/tools/"));
        assertTrue(software.compare(List.of("Acuity Scheduling", "Booksy"), 5).contains("Booksy"));
        assertTrue(software.cost("no-such-tool-here", 5).contains("error"));
    }
}
