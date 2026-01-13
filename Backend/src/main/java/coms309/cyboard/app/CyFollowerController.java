package coms309.cyboard.app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/follower")

public class CyFollowerController {

    private final String success = "{\"message\":\"success\"}";
    private final String failure = "{\"message\":\"failure\"}";

    @Autowired
    private CyFollowerRepo followerRepo;

    @Autowired
    private CyUserRepo userRepo;

    // POST - CREATE A FOLLOW REQUEST
    @PostMapping
    public String addCyFollower(@RequestBody CyFollower cyFollower){
        if(cyFollower == null){
            return failure;
        }

        CyFollower newFollow = cyFollower;

        String isPrivateUsername = newFollow.getFollowing();//get the username of the person they are following

        Optional<CyUser> optionalIsPrivateUser = userRepo.findByUsername(isPrivateUsername);//get their user info from user repo

        if(optionalIsPrivateUser.isPresent()) {//see if they are present in the repo

            CyUser isPrivateUser = optionalIsPrivateUser.get();

            String user1 = cyFollower.getFollower();
            Optional<CyUser> optionalUser1 = userRepo.findByUsername(user1);
            CyUser cyUser1 = optionalUser1.get();

            cyFollower.setUser1(cyUser1);
            cyFollower.setUser2(isPrivateUser);

            if (!isPrivateUser.getIsPrivate()) {//If the person they are following is public, accept follow
                newFollow.setAccepted(true);
                followerRepo.save(newFollow);

                UserFollowingUpdate(newFollow);

            } else {
                newFollow.setAccepted(false);
                followerRepo.save(newFollow);
            }

        }else{
            return "Couldn't find user";
        }

        return success;
    }

    // GET ALL
    @GetMapping
    public List<CyFollower> getAllCyFollower(){
        return followerRepo.findAll();
    }

    // GET BY ID
    @GetMapping("/{id}")
    public List<CyFollower> getCyFollower(@PathVariable Long id){
        return followerRepo.findAllById(id);
    }

    // GET WHAT USERS FOLLOW SOMEONE
    @GetMapping("/follower/{follower}")
    public List<CyFollower> getCyFollowerByFollower(@PathVariable String follower){
        return followerRepo.findAllByFollowing(follower);
    }

    // GET WHAT USERS SOMEONE FOLLOWS
    @GetMapping("/following/{following}")
    public List<CyFollower> getCyFollowerByFollowing(@PathVariable String following){
        return followerRepo.findAllByFollower(following);
    }

    // PUT - all users
    @PutMapping()
    public String updateCyFollower(@RequestBody CyFollower cyFollower){
        if(cyFollower == null){
            return failure;
        }
        followerRepo.save(cyFollower);
        return success;
    }

    // PUT FOR ACCEPTED
    @PutMapping("/accepted/{id}")
    public String updateAccepted(@RequestBody CyFollower cyFollower, @PathVariable Long id){
        if(cyFollower == null){
            return failure;
        }

        Optional<CyFollower> optionalCyFollower = followerRepo.findById(id);

        if(optionalCyFollower.isPresent()) {
            CyFollower existingCyFollower = optionalCyFollower.get();

            existingCyFollower.setAccepted(cyFollower.getAccepted());//sets the accepted, use if the follow request is accepted

            followerRepo.save(existingCyFollower);

            UserFollowingUpdate(existingCyFollower);

            return success;

        } else { return "follow not found from id"; }

    }

    // DELETE BY ID
    @DeleteMapping("/{id}")
    public String deleteCyFollower(@PathVariable Long id){
        if(id == null){
            return failure;
        }

        CyFollower deleted = followerRepo.getCyFollowerById(id);

        followerRepo.deleteById(id);

        UserFollowingUpdate(deleted);

        return success;
    }

    // HELPER METHOD FOR ADJUSTING CYUSER FOLLOWER/FOLLOWING COUNTS
    private void UserFollowingUpdate(CyFollower cyFollower){

        CyUser newFollower = userRepo.getCyUserByUsername((cyFollower.getFollower()));
        newFollower.setFollowing(followerRepo.findAllByFollowerAndAccepted(newFollower.getUsername(), true).size());
        userRepo.save(newFollower);

        CyUser newFollowing = userRepo.getCyUserByUsername((cyFollower.getFollowing()));
        newFollowing.setFollowers(followerRepo.findAllByFollowingAndAccepted(newFollowing.getUsername(), true).size());
        userRepo.save(newFollowing);

    }


}

