package com.skiptherest.quarkus.test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.skiptherest.quarkus.SkipTheRest;
import com.sun.net.httpserver.HttpServer;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import io.quarkiverse.langchain4j.RegisterAiService;
import io.quarkus.test.QuarkusUnitTest;
import jakarta.enterprise.context.control.ActivateRequestContext;
import jakarta.inject.Inject;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

/** An AI service with the tools and a stand-in model that always calls the one it is told to. */
class ToolsInAnAiServiceTest {

    static final List<String> ASKED = new CopyOnWriteArrayList<>();
    static final HttpServer API = api();

    @RegisterExtension
    static final QuarkusUnitTest APP = new QuarkusUnitTest()
            .withApplicationRoot(jar -> jar.addClasses(Helper.class, StandIn.class, StandInSupplier.class))
            .overrideRuntimeConfigKey("quarkus.skip-the-rest.url", "http://localhost:" + API.getAddress().getPort() + "/api/");

    static HttpServer api() {
        try {
            HttpServer s = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
            s.createContext("/api/", x -> {
                ASKED.add(x.getRequestURI().toString());
                byte[] b = "{\"says\":\"$69 a month\"}".getBytes(StandardCharsets.UTF_8);
                x.sendResponseHeaders(200, b.length);
                x.getResponseBody().write(b);
                x.close();
            });
            s.start();
            return s;
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    @RegisterAiService(tools = SkipTheRest.class, chatLanguageModelSupplier = StandInSupplier.class)
    public interface Helper {
        String answer(@dev.langchain4j.service.UserMessage String question);
    }

    /** The question is 'name of a tool|its arguments'; the answer is what the tool gave, and the names of all tools. */
    static class StandIn implements ChatModel {
        @Override
        public ChatResponse doChat(ChatRequest request) {
            List<ChatMessage> all = request.messages();
            ChatMessage last = all.get(all.size() - 1);
            AiMessage answer;
            if (last instanceof ToolExecutionResultMessage) {
                Set<String> names = request.toolSpecifications().stream().map(ToolSpecification::name).collect(Collectors.toSet());
                answer = AiMessage.from(((ToolExecutionResultMessage) last).text() + new java.util.TreeSet<>(names));
            } else {
                String[] q = ((UserMessage) last).singleText().split("\\|");
                answer = AiMessage.from(ToolExecutionRequest.builder().id("1").name(q[0]).arguments(q[1]).build());
            }
            return ChatResponse.builder().aiMessage(answer).build();
        }
    }

    public static class StandInSupplier implements Supplier<ChatModel> {
        @Override
        public ChatModel get() {
            return new StandIn();
        }
    }

    @Inject
    Helper helper;

    @Inject
    SkipTheRest direct;

    @Test
    @ActivateRequestContext
    void eachToolAsksTheApi() {
        checkAnswer(helper.answer("software_cost|{\"tool\":\"Acuity Scheduling\",\"people\":20}"));
        checkAnswer(helper.answer("find_software|{\"words\":\"booking for a salon\"}"));
        checkAnswer(helper.answer("compare_software|{\"tools\":[\"Calendly\",\"Booksy\"],\"people\":5}"));
        assertTrue(ASKED.contains("/api/cost?tool=Acuity+Scheduling&people=20"), ASKED.toString());
        assertTrue(ASKED.contains("/api/find?words=booking+for+a+salon"), ASKED.toString());
        assertTrue(ASKED.contains("/api/compare?tools=Calendly%2CBooksy&people=5"), ASKED.toString());
    }

    /** Quarkus hands the JSON of the API to the model as a quoted text. */
    private static void checkAnswer(String answer) {
        assertTrue(answer.contains("$69 a month"), answer);
        assertTrue(answer.endsWith("[compare_software, find_software, software_cost]"), answer);
    }

    @Test
    void canBeInjectedToo() {
        assertEquals("{\"says\":\"$69 a month\"}", direct.cost("Booksy", 3));
    }
}
