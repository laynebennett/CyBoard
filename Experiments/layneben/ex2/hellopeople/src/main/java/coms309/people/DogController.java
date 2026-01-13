package coms309.people;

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
public class DogController {

    // Note that there is only ONE instance of PeopleController in
    // Springboot system.
    HashMap<String, DogBreed> breedList = new  HashMap<>();


    //add dog
    @GetMapping("/dogbreed")
    public  HashMap<String, DogBreed> getAllPersons() {
        return breedList;
    }

    // THIS IS THE CREATE OPERATION
    // springboot automatically converts JSON input into a person object and 
    // the method below enters it into the list.
    // It returns a string message in THIS example.
    // Note: To CREATE we use POST method
    @PostMapping("/dogbreed")
    public  String createPerson(@RequestBody DogBreed breed) {
        System.out.println(breed);
        breedList.put(breed.getBreedName(), breed);
        String s = "New breed "+ breed.getBreedName() + " saved";
        return s;
        //public  ResponseEntity<Map<String, String>>  //unused
        // createPerson(@RequestBody Person person) { // unused
        //Map <String, String> body = new HashMap<>();// unused
        //body.put("message", s); // unused
        //ResponseEntity<>(body, HttpStatus.OK); // unused

        //EXAMPLE:
        //{
        //    "breedname": "Border Collie",
        //        "color": "Black and White",
        //        "skills": "Herding, Intelligent, Agility",
        //        "size": "Medium"
        //}
    }

    // THIS IS THE READ OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We extract the person from the HashMap.
    // springboot automatically converts Person to JSON format when we return it
    // Note: To READ we use GET method
    @GetMapping("/dogbreed/{breedName}")
    public DogBreed getBreedName(@PathVariable String breedName) {
        DogBreed p = breedList.get(breedName);
        return p;
    }

    // THIS IS A GET METHOD
    // RequestParam is expected from the request under the key "name"
    // returns all names that contains value passed to the key "name"
    @GetMapping("/dogbreed/contains")
    public List<DogBreed> getPersonByParam(@RequestParam("name") String name) {
        List<DogBreed> res = new ArrayList<>();
        for (DogBreed p : breedList.values()) {
            if (p.getBreedName().contains(name) || p.getColor().contains(name))
                res.add(p);
        }
        return res;
    }

    // THIS IS THE UPDATE OPERATION
    // We extract the person from the HashMap and modify it.
    // Springboot automatically converts the Person to JSON format
    // Springboot gets the PATHVARIABLE from the URL
    // Here we are returning what we sent to the method
    // Note: To UPDATE we use PUT method
    @PutMapping("/dogbreed/{breedName}")
    public DogBreed updateBreed(@PathVariable String breedName, @RequestBody DogBreed p) {
        breedList.replace(breedName, p);
        return breedList.get(breedName);
    }


    // THIS IS THE DELETE OPERATION
    // Springboot gets the PATHVARIABLE from the URL
    // We return the entire list -- converted to JSON
    // Note: To DELETE we use delete method

    @DeleteMapping("/dogbreed/{breedName}")
    public HashMap<String, DogBreed> deletePerson(@PathVariable String breedName) {
        breedList.remove(breedName);
        return breedList;
    }
} // end of people controller

