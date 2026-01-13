package coms309.component;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Controller used to showcase Create and Read from a LIST
 *
 * @author Vivek Bengre
 */
@RestController
public class ComponentController {
    // Note that there is only ONE instance of ComponentController in
    // Springboot system.
    HashMap<String, Component> componentList = new HashMap<>();

    //CRUDL (create/read/update/delete/list)
    // use POST, GET, PUT, DELETE, GET methods for CRUDL

    // THIS IS THE LIST OPERATION
    // gets all the components in the list and returns it in JSON format
    // This controller takes no input.
    // Springboot automatically converts the list to JSON format
    // in this case because of @ResponseBody
    // Note: To LIST, we use the GET method
    @GetMapping("/components")
    public HashMap<String, Component> getAllComponents() {
        return componentList;
    }

    // THIS IS THE CREATE OPERATION
    // springboot automatically converts JSON input into a component object and
    // the method below enters it into the list.
    // It returns a string message in THIS example.
    // Note: To CREATE we use POST method
    @PostMapping("/components")
    public String createComponent(@RequestBody Component component) {
        System.out.println(component);
        componentList.put(component.getName(), component);
        String s = "New component " + component.getName() + " Saved";
        return s;
        //public  ResponseEntity<Map<String, String>>  //unused
        // createComponent(@RequestBody Component component) { // unused
        //Map <String, String> body = new HashMap<>();// unused
        //body.put("message", s); // unused
        //ResponseEntity<>(body, HttpStatus.OK); // unused
    }

    // THIS IS THE READ OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We extract the component from the HashMap.
    // springboot automatically converts Component to JSON format when we return it
    // Note: To READ we use GET method
    @GetMapping("/components/{name}")
    public Component getComponent(@PathVariable String name) {
        Component c = componentList.get(name);
        return c;
    }

    // THIS IS A GET METHOD
    // RequestParam is expected from the request under the key "search"
    // returns all components that contains value passed to the key "search"
    @GetMapping("/components/contains")
    public List<Component> getComponentByParam(@RequestParam("search") String search) {
        List<Component> res = new ArrayList<>();
        for (Component c : componentList.values()) {
            if (c.getName().contains(search) || c.getManufacturer().contains(search) || c.getCategory().contains(search))
                res.add(c);
        }
        return res;
    }

    // THIS IS THE UPDATE OPERATION
    // We extract the component from the HashMap and modify it.
    // Springboot automatically converts the Component to JSON format
    // Springboot gets the PATHVARIABLE from the URL
    // Here we are returning what we sent to the method
    // Note: To UPDATE we use PUT method
    @PutMapping("/components/{name}")
    public Component updateComponent(@PathVariable String name, @RequestBody Component c) {
        componentList.replace(name, c);
        return componentList.get(name);
    }

    // THIS IS THE DELETE OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We return the entire list -- converted to JSON
    // Note: To DELETE we use delete method
    @DeleteMapping("/components/{name}")
    public HashMap<String, Component> deleteComponent(@PathVariable String name) {
        componentList.remove(name);
        return componentList;
    }


    @GetMapping("/components/pricerange")
    public List<Component> getComponentsByPriceRange(
            @RequestParam("min") double minPrice,
            @RequestParam("max") double maxPrice) {
        List<Component> res = new ArrayList<>();
        for (Component c : componentList.values()) {
            if (c.getPrice() >= minPrice && c.getPrice() <= maxPrice) {
                res.add(c);
            }
        }
        return res;
    }
} // end of component controller
