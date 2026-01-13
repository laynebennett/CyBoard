package coms309.people;


import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Provides the Definition/Structure for the people row
 *
 * @author Vivek Bengre
 */
@Getter // Lombok Shortcut for generating getter methods (Matches variable names set ie firstName -> getFirstName)
@Setter // Similarly for setters as well
@NoArgsConstructor // Default constructor
public class DogBreed {

    private String breedName;

    private String color;

    private String skills;

    private String size;

//    public Person(){
//
//    }

    public DogBreed(String breedname, String color, String skills, String size){
        this.breedName = breedname;
        this.color = color;
        this.skills = skills;
        this.size = size;
    }


    /**
     * Getter and Setters below are technically redundant and can be removed.
     * They will be generated from the @Getter and @Setter tags above class
     */

    public String getBreedName() {
        return this.breedName;
    }

    public void setBreedName(String breedname) {
        this.breedName = breedname;
    }

    public String getColor() {
        return this.color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getSkills() {
        return this.skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }

    public String getSize() {
        return this.size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    @Override
    public String toString() {
        return breedName + " "
               + color + " "
               + skills + " "
               + size;
    }
}
