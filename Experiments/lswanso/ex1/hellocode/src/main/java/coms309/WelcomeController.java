package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.*;

@RestController
class WelcomeController {

    private Map<String, List<String>> quotes = new HashMap<String, List<String>>() {{
        put("motivation", Arrays.asList(
                "Code hard!",
                "Debug like a detective.",
                "Good code speaks."
        ));
        put("programming", Arrays.asList(
                "There are 10 types: binary and not.",
                "Code 10%, debug 90%.",
                "Code never lies."
        ));
        put("student", Arrays.asList(
                "Cyclones never quit!",
                "Coffee fuels students.",
                "Sleep is optional."
        ));
    }};

    @GetMapping("/")
    public String welcome() {
        return "<h1 style='color: blue;'>Welcome to COMS 309 - Where Sleep Goes to Die!</h1>";
    }

    @GetMapping("/{Lukas}")
    public String welcome(@PathVariable("Lukas") String name) {
        return "<h1 style='color: green;'>Hey " + name + "! Ready to debug your life choices?</h1>";
    }

    @GetMapping("/info")
    public String info() {
        return "COMS 309 - Also known as 'How to Google Stack Overflow Like a Pro'";
    }

    @GetMapping("/status")
    public String status(){
        return "Server Status: Running on caffeine and prayer";
    }

    @GetMapping("/quote/{category}")
    public String getRandomQuote(@PathVariable String category) {
        List<String> categoryQuotes = quotes.get(category.toLowerCase());
        if (categoryQuotes == null) {
            return "<h3 style='color: red;'>Category '" + category + "' not found. Try: " +
                    String.join(", ", quotes.keySet()) + "</h3>";
        }
        String quote = categoryQuotes.get(new Random().nextInt(categoryQuotes.size()));
        return "<h3>Random " + category + " Quote:</h3><p>\"" + quote + "\"</p>";
    }

    @GetMapping("/quote/categories")
    public String getCategories() {
        StringBuilder html = new StringBuilder("<h3>Quote categories:</h3><ul>");
        for (String cat : quotes.keySet()) {
            html.append("<li><a href='/quote/").append(cat).append("'>").append(cat).append("</a></li>");
        }
        return html.append("</ul>").toString();
    }

}
