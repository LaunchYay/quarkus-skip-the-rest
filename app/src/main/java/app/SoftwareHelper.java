package app;

import com.skiptherest.quarkus.SkipTheRest;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

@RegisterAiService(tools = SkipTheRest.class, chatLanguageModelSupplier = StandIn.class)
public interface SoftwareHelper {
    String answer(@UserMessage String question);
}
