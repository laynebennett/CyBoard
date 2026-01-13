package onetoone.Persons;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import onetoone.Laptops.Laptop;
import onetoone.Laptops.LaptopRepository;

/**
 * 
 * @author Vivek Bengre
 * 
 */ 

@RestController
public class PersonController {

    @Autowired
    PersonRepository PersonRepository;

    @Autowired
    LaptopRepository laptopRepository;

    private String success = "{\"message\":\"success\"}";
    private String failure = "{\"message\":\"failure\"}";
    private Person personOpt;

    @GetMapping(path = "/Persons")
    List<Person> getAllPersons(){
        return PersonRepository.findAll();
    }

    @GetMapping(path = "/Persons/{id}")
    Optional<Person> getPersonById(@PathVariable Long id){
        return PersonRepository.findById(id);
    }

    @PostMapping(path = "/Persons")
    String createPerson(@RequestBody Person Person){
        if (Person == null)
            return failure;
        PersonRepository.save(Person);
        return success;
    }

    /* not safe to update */
//    @PutMapping("/Persons/{id}")
//    Person updatePerson(@PathVariable int id, @RequestBody Person request){
//        Person Person = PersonRepository.findById(id);
//        if(Person == null)
//            return null;
//        PersonRepository.save(request);
//        return PersonRepository.findById(id);
//    }

    @PutMapping("/Persons/{PersonId}/laptops/{laptopId}")
    Optional<Person> updatePerson(@PathVariable Long id, @RequestBody Person request) {

        Optional<Person> personOpt = PersonRepository.findById(id);
        Person person = null;
        Long p = person.getId();
        if (!personOpt.isPresent()) {

        }

        person = personOpt.get();

        if (!person.getId().equals(id)) {

        }


        person.setEmailId(request.getEmailId());
        person.setName(request.getName());
        PersonRepository.save(person);
        return PersonRepository.findById(id);
    }



    @DeleteMapping(path = "/Persons/{id}")
    String deletePerson(@PathVariable Long id){
        PersonRepository.deleteById(id);
        return success;
    }
}
