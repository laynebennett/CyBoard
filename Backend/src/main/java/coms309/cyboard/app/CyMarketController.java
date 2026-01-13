package coms309.cyboard.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/market")
public class CyMarketController {

    private final String success = "{\"message\":\"success\"}";
    private final String failure = "{\"message\":\"failure\"}";

    @Autowired
    private CyMarketRepo cyMarketRepo;

    @Autowired
    private CyPostRepo cyPostRepo;

    // Expects JSON like: { "postId": 1, "address": "123 Main", "itemCondition": "new", "sold": false, "price": 99.99 }
    @PostMapping
    public ResponseEntity<?> createCyMarket(@RequestBody MarketRequest request) {
        if (request == null || request.getPostId() == null) {
            return ResponseEntity.badRequest().body("{\"message\":\"postId is required\"}");
        }

        //find the post from the postId
        CyPost cyPost = cyPostRepo.findById(request.getPostId()).orElse(null);
        if (cyPost == null) {
            return ResponseEntity.badRequest().body("{\"message\":\"Post not found\"}");
        }

        //check if post already has market info
        if (cyPost.getMarketInfo() != null) {
            return ResponseEntity.badRequest().body("{\"message\":\"Post already has market info\"}");
        }

        //create the market info on the post
        CyMarket cyMarket = new CyMarket();
        cyMarket.setAddress(request.getAddress());
        cyMarket.setItemCondition(request.getItemCondition());
        cyMarket.setSold(request.isSold());
        cyMarket.setPrice(request.getPrice());

        //set the bidirectional relationship
        cyMarket.setCyPost(cyPost);
        cyPost.setMarketInfo(cyMarket);

        //save only the post
        cyPostRepo.save(cyPost);

        return ResponseEntity.ok(cyMarket);
    }

    //get all
    @GetMapping
    public List<CyMarket> getAllCyMarkets() {
        return cyMarketRepo.findAll();
    }

    //get by id
    @GetMapping("/{id}")
    public ResponseEntity<CyMarket> getCyMarketById(@PathVariable Long id) {
        CyMarket market = cyMarketRepo.findById(id).orElse(null);
        if (market == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(market);
    }

    //put by id
    @PutMapping("/{id}")
    public ResponseEntity<String> updateMarket(@PathVariable Long id, @RequestBody CyMarket cyMarket) {
        CyMarket tempMarket = cyMarketRepo.findById(id).orElse(null);

        if (tempMarket == null) {
            return ResponseEntity.notFound().build();
        }

        if (cyMarket.getAddress() != null) {
            tempMarket.setAddress(cyMarket.getAddress());
        }

        if (cyMarket.getItemCondition() != null) {
            tempMarket.setItemCondition(cyMarket.getItemCondition());
        }

        tempMarket.setSold(cyMarket.isSold());
        tempMarket.setPrice(cyMarket.getPrice());

        cyMarketRepo.save(tempMarket);

        return ResponseEntity.ok(success);
    }

    //delete by id
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCyMarketById(@PathVariable Long id) {
        CyMarket tempMarket = cyMarketRepo.findById(id).orElse(null);

        if (tempMarket == null) {
            return ResponseEntity.notFound().build();
        }

        CyPost tempPost = tempMarket.getCyPost();
        if (tempPost != null) {
            tempPost.setMarketInfo(null);
            cyPostRepo.save(tempPost);
        }

        cyMarketRepo.deleteById(id);

        return ResponseEntity.ok().build();
    }

    // Helper class for request body
    public static class MarketRequest {
        private Long postId;
        private String address;
        private String itemCondition;
        private boolean sold;
        private double price;

        // Getters and setters
        public Long getPostId() {
            return postId;
        }

        public void setPostId(Long postId) {
            this.postId = postId;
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
    }
}