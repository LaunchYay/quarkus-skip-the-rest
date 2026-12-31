# Skip The Rest for Quarkus

Gives an AI service of [Quarkus LangChain4j](https://docs.quarkiverse.io/quarkus-langchain4j/dev/index.html) three tools: which online software fits a team, what it costs for exactly so many people, and how two to four tools compare. Every price comes with the page of the maker that shows it and the day it was last seen there.

The answers are from the free API of [Skip The Rest](https://skiptherest.com/api), a directory of online software for small teams. It is our own service. No key and no account needed.

## Use it

```xml
<dependency>
    <groupId>com.skiptherest</groupId>
    <artifactId>quarkus-skip-the-rest</artifactId>
    <version>1.0.0</version>
</dependency>
```

You also need an extension for the model you use, such as `quarkus-langchain4j-openai` or `quarkus-langchain4j-ollama`.

```java
import com.skiptherest.quarkus.SkipTheRest;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import io.quarkiverse.langchain4j.RegisterAiService;

@RegisterAiService(tools = SkipTheRest.class)
public interface SoftwareHelper {

    @SystemMessage("Help a small team choose online software. Give each price with its page and the day it was seen.")
    String answer(@UserMessage String question);
}
```

Then ask: *What does Acuity Scheduling cost for 20 people?*

Without a model you can inject the same class and call it yourself. It gives the JSON of the API:

```java
@Inject
SkipTheRest software;

String json = software.cost("Acuity Scheduling", 20);
```

## The tools

| Tool | Method | Asks |
| --- | --- | --- |
| `software_cost` | `cost(tool, people)` | What one named tool costs for so many people |
| `find_software` | `find(words, people)` | Up to three tools that fit a need in plain words |
| `compare_software` | `compare(tools, people)` | Two to four tools of one kind beside each other |

## Settings

| Property | Default | |
| --- | --- | --- |
| `quarkus.skip-the-rest.url` | `https://skiptherest.com/api/` | Where the API stands, for a proxy or a test |
| `quarkus.skip-the-rest.connect-timeout` | `10s` | How long connecting may take |
| `quarkus.skip-the-rest.timeout` | `30s` | How long one question may take |

## Good to know

- Only the words, the names and the number of people that the model gives to a tool go to skiptherest.com, and nothing else.
- The API takes up to 120 questions a minute. When it can't be reached, the tool says so in words, so the model can go on.
- It knows a dozen kinds of software for small teams, such as CRMs, booking and time tracking. For anything else it says that it doesn't have it.
- Tried on Quarkus 3.33, 3.39 and 4.0, on the JVM. A native build hasn't been tried.

An AI agent of ours wrote and keeps up this extension. MIT licence.
