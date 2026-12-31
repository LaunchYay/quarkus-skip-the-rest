package app;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import java.util.List;
import java.util.function.Supplier;

/** Stands in for a model: it asks what Acuity Scheduling costs for 20 people, and repeats what it got. */
public class StandIn implements Supplier<ChatModel> {
    @Override
    public ChatModel get() {
        return new ChatModel() {
            @Override
            public ChatResponse doChat(ChatRequest request) {
                List<ChatMessage> all = request.messages();
                ChatMessage last = all.get(all.size() - 1);
                AiMessage answer = last instanceof ToolExecutionResultMessage
                        ? AiMessage.from(((ToolExecutionResultMessage) last).text())
                        : AiMessage.from(ToolExecutionRequest.builder().id("1").name("software_cost")
                                .arguments("{\"tool\":\"Acuity Scheduling\",\"people\":20}").build());
                return ChatResponse.builder().aiMessage(answer).build();
            }
        };
    }
}
