import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;

/**
 * Lesson 02 — a mini version of LangChain4j's AiServices in ~40 lines.
 *
 * Run it from this folder (no Maven needed):
 *     java ProxyDemo.java
 *
 * Then experiment:
 *   1. Add a second method to ShopAssistant with a different @SystemPrompt and call it.
 *   2. Remove @Retention(RUNTIME) from SystemPrompt. What happens and why?
 *   3. Call assistant.toString(). Why does it crash? (Hint: the proxy intercepts EVERY method.)
 */
public class ProxyDemo {

    public static void main(String[] args) {
        // A fake "LLM": a lambda that implements the LlmClient interface.
        LlmClient fakeLlm = (system, user) -> "[system prompt: " + system + "] You asked: " + user;

        // We never wrote a class that implements ShopAssistant...
        ShopAssistant assistant = MiniAiServices.create(ShopAssistant.class, fakeLlm);

        // ...but we can call it.
        System.out.println(assistant.ask("Which tent do you have?"));
        System.out.println("Real class of 'assistant': " + assistant.getClass().getName());
    }
}

/** 1. An annotation is only a label. RUNTIME retention keeps it readable via reflection while the program runs. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
@interface SystemPrompt {
    String value();
}

/** The thing that actually talks to the model. In the real project: LangChain4j's ChatModel. */
interface LlmClient {
    String chat(String systemPrompt, String userMessage);
}

/** 2. We only write the interface, like with LangChain4j's AiServices. */
interface ShopAssistant {
    @SystemPrompt("You are a helpful e-commerce assistant. Answer briefly.")
    String ask(String question);
}

/** 3. The "magic": a dynamic proxy that implements any interface at runtime. */
final class MiniAiServices {

    @SuppressWarnings("unchecked")
    static <T> T create(Class<T> type, LlmClient llm) {
        // Every method call on the proxy ends up here.
        InvocationHandler handler = (proxy, method, args) -> {
            SystemPrompt annotation = method.getAnnotation(SystemPrompt.class);   // reflection: read the label
            String systemPrompt = annotation != null ? annotation.value() : "";
            String userMessage = (String) args[0];
            return llm.chat(systemPrompt, userMessage);                            // do the real work
        };
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler);
    }
}
