package coms309;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

@RestController
class WelcomeController {

    //initial screen user is greeted with
    @GetMapping("/")
    public String welcome() {
        return "Hello and welcome to my wonderfulwebpage. Try typing your name as the end of the url";
    }

    //when name is entered, display name
    @GetMapping("/{layne}")
    public String welcome(@PathVariable String layne) {

        return "<h1 style='color: blue;'> Greetings, " + layne + ". This is the first experiment.</h1>";
    }

    //rocco becht stats are displayed when he is searched
    @GetMapping("/roccobecht")
    public String roccobecht() {
        return "<h2 style='color:red;'>Rocco Becht, QB, Iowa State</h2><p>Height: 6'1 | Weight: 205 lbs | Year: Junior</p><p>2024 Stats — Yards: 3,120 | TDs: 27 | INTs: 9 | Completion: 66.3%</p>";


    }

    //FLips a coin with 50/50 odds
    @GetMapping("/coinflip")
    public String coinflip() {
        String flip = Math.random() < 0.5 ? "Heads" : "Tails";//using random, chooses between arguments Heads and Tails, assigns it to flip

        return "<h1 style'color: green;'>Coin landed on:</h1>" + "<p style='font-size: 24px;'>" + flip + "</p>"; //prints output
    }
}
