package coms309.people;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.Arrays;
import java.util.List;

/**
 * Provides the Definition/Structure for the people row
 *
 * @author Vivek Bengre
 */
@Getter // Lombok Shortcut for generating getter methods (Matches variable names set ie firstName -> getFirstName)
@Setter // Similarly for setters as well
@NoArgsConstructor // Default constructor
public class Profile {

    private String firstName;

    private String lastName;

    private String address;

    private String telephone;

    private List<String> friends;

//    public Person(){
//
//    }

    public Profile(String firstName, String lastName, String address, String telephone, List<String> friends){
        this.firstName = firstName;
        this.lastName = lastName;
        this.address = address;
        this.telephone = telephone;
        this.friends = friends;
    }


    /**
     * Getter and Setters below are technically redundant and can be removed.
     * They will be generated from the @Getter and @Setter tags above class
     */

    public String getFirstName() {
        return this.firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return this.lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getAddress() {
        return this.address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getTelephone() {
        return this.telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public List<String> getFriends() {return this.friends = friends; }

    public void setFriends(String friends) {this.friends = Arrays.asList(friends.split("\\s*,\\s*")); }


    @Override
    public String toString() {
        return firstName + " " 
               + lastName + " \n"
               + address + " \n"
               + telephone + " \n"
                + "Friends:\n" + String.join("\n", friends);
    }
}
