package coms309.people;

import org.springframework.web.bind.annotation.*;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Arrays;
import java.util.List;

/**
 * Controller used to showcase Create and Read from a LIST
 *
 * @author Vivek Bengre
 */

@RestController
public class ProfileCommands {

    //list of all profile
    HashMap<String, Profile> profileList = new  HashMap<>();

    //Show all profiles
    @GetMapping("/profile")
    public  HashMap<String, Profile> getAllPersons() {
        return profileList;
    }

    //post a profile
    @PostMapping("/profile")
    public  String createProfile(@RequestBody Profile profile) {
        System.out.println(profile);
        profileList.put(profile.getFirstName(), profile);

        //if the profile doesn't exist
        if (profile.getFriends() != null) {
            //for each friend in the list, make a new friend
            for (String friendFirstName : profile.getFriends()) {
                if (!profileList.containsKey(friendFirstName)) {
                    Profile friendProfile = new Profile();
                    friendProfile.setFirstName(friendFirstName);
                    friendProfile.setLastName("");
                    friendProfile.setAddress("");
                    friendProfile.setTelephone("");
                    profileList.put(friendFirstName, friendProfile);
                }
            }
        }

        String s = "New person "+ profile.getFirstName() + " Saved";
        return s;
        //public  ResponseEntity<Map<String, String>>  //unused
        // createProfile(@RequestBody Person person) { // unused
        //Map <String, String> body = new HashMap<>();// unused
        //body.put("message", s); // unused
        //ResponseEntity<>(body, HttpStatus.OK); // unused
    }

    //show profile with given name
    @GetMapping("/profile/{firstName}")
    public Profile getProfile(@PathVariable String firstName) {
        Profile p = profileList.get(firstName);
        return p;
    }

    //gets profile if you search part of first or last name
    @GetMapping("/profile/contains")
    public List<Profile> getProfileByParam(@RequestParam("name") String name) {
        List<Profile> res = new ArrayList<>();
        for (Profile p : profileList.values()) {
            if (p.getFirstName().contains(name) || p.getLastName().contains(name))
                res.add(p);
        }
        return res;
    }

    //replace name with a given input
    @PutMapping("/profile/{firstName}")
    public Profile updateProfile(@PathVariable String firstName, @RequestBody Profile p) {
        profileList.replace(firstName, p);
        return profileList.get(firstName);
    }

    //update lastName
    @PutMapping("/profile/{firstName}/lastname")
    public Profile updateLastName(@PathVariable String firstName, @RequestBody String newLastName) {
        Profile p = profileList.get(firstName);
        p.setLastName(newLastName);

        return p;
    }

    //update address
    @PutMapping("/profile/{firstName}/address")
    public Profile updateAddress(@PathVariable String firstName, @RequestBody String newAddress) {
        Profile p = profileList.get(firstName);
        p.setAddress(newAddress);

        return p;
    }

    //update telephone
    @PutMapping("/profile/{firstName}/telephone")
    public Profile updateTelephone(@PathVariable String firstName, @RequestBody String newTelephone) {
        Profile p = profileList.get(firstName);
        p.setTelephone(newTelephone);

        return p;
    }



    //delete a profile
    @DeleteMapping("/profile/{firstName}")
    public HashMap<String, Profile> deleteProfile(@PathVariable String firstName) {
        profileList.remove(firstName);
        return profileList;
    }
} // end of people controller

//        {
//            "firstName": "Tom",
//            "lastName": "Sawyer",
//            "address": "312 dirt road",
//            "telephone": "2901333323",
//            "friends" : "Bob,Alice,Graham"
//        }