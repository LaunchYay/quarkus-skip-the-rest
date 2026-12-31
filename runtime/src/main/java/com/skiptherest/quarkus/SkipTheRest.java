package com.skiptherest.quarkus;

import com.skiptherest.langchain4j.SkipTheRestTools;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import java.net.http.HttpClient;
import java.util.List;

/**
 * What online software costs for a team of a given size, as tools for an AI service.
 *
 * <pre>{@code
 * @RegisterAiService(tools = SkipTheRest.class)
 * public interface SoftwareHelper {
 *     String answer(@UserMessage String question);
 * }
 * }</pre>
 *
 * <p>The three methods ask the public API of <a href="https://skiptherest.com/api">Skip The Rest</a>, without a key. They
 * send the words, the names and the number of people that they are given, and nothing else. Each answer is the JSON of the
 * API, with the page of the maker behind each price and the day on which the price was last seen there. You can also
 * inject this class and call it yourself.
 */
@Singleton
public class SkipTheRest {

    private final SkipTheRestTools tools;

    /**
     * Made by Quarkus.
     *
     * @param config where to ask, and how long to wait
     */
    @Inject
    public SkipTheRest(SkipTheRestConfig config) {
        HttpClient http = HttpClient.newBuilder()
                .connectTimeout(config.connectTimeout())
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        tools = new SkipTheRestTools(http, config.url(), config.timeout());
    }

    /**
     * What one tool costs for exactly so many people.
     *
     * @param tool   name or site of one tool
     * @param people how many people will use it
     * @return the answer as JSON
     */
    @Tool(name = "software_cost", value = "What one named online tool costs for so many people: the plan, the sum, "
            + "the maker's page and the day the price was seen there. Pass the page and the day on with the price.")
    public String cost(
            @P("name or site of one tool, such as Acuity Scheduling") String tool,
            @P("how many people will use it") int people) {
        return tools.cost(tool, people);
    }

    /**
     * Up to three tools that fit a need.
     *
     * @param words  what the team needs, as they would say it
     * @param people how many people will use it, or null when nobody said so
     * @return the answer as JSON
     */
    @Tool(name = "find_software", value = "Up to three online tools that fit a need and a number of people, "
            + "with what each costs, why it fits and what it lacks.")
    public String find(
            @P("what the team needs, as they would say it, with a budget if there is one") String words,
            @P(value = "how many people will use it", required = false) Integer people) {
        return tools.find(words, people);
    }

    /**
     * Two to four tools of one kind beside each other.
     *
     * @param tools  their names
     * @param people how many people will use it, or null when nobody said so
     * @return the answer as JSON
     */
    @Tool(name = "compare_software", value = "Two to four named online tools of one kind beside each other, "
            + "for so many people.")
    public String compare(
            @P("two to four tools of one kind, by name") List<String> tools,
            @P(value = "how many people will use it", required = false) Integer people) {
        return this.tools.compare(tools, people);
    }
}
