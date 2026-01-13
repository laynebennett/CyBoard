package coms309.cyboard.app;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

@Entity
@Table(name = "market_info")
public class CyMarket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String address; //location address

    private String itemCondition; //new, used, etc

    private boolean sold; //true if sold out

    private double price;

    // ONE-TO-ONE RELATIONSHIP
    @OneToOne(mappedBy = "marketInfo", fetch = FetchType.LAZY)
    @JsonBackReference
    private CyPost cyPost;

    // CONSTRUCTORS
    public CyMarket() {
    }

    public CyMarket(String address, String itemCondition, boolean sold, double price) {
        this.address = address;
        this.itemCondition = itemCondition;
        this.sold = sold;
        this.price = price;
    }

    // GETTERS & SETTERS
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getItemCondition() {
        return itemCondition;
    }

    public void setItemCondition(String itemCondition) {
        this.itemCondition = itemCondition;
    }

    public boolean isSold() {
        return sold;
    }

    public void setSold(boolean sold) {
        this.sold = sold;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public CyPost getCyPost() {
        return cyPost;
    }

    public void setCyPost(CyPost cyPost) {
        this.cyPost = cyPost;
    }
}