package coms309.cyboard.app;

import jakarta.persistence.*;

@Entity
@Table(name = "followers")
public class CyFollower {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String follower;//USERNAME OF THE PERSON SENDING THE FOLLOW REQUEST

    private String following;//USERNAME OF THE PERSON THEY ARE REQUESTING TO FOLLOW

    private Boolean accepted; //true if follow accepted

    @ManyToOne
    @JoinColumn(name = "user1")
    private CyUser user1;

    @ManyToOne
    @JoinColumn(name = "user2")
    private CyUser user2;

    public CyFollower(){

    }

    public CyFollower(Long id, String follower, String following,  Boolean accepted) {

        this.id = id;
        this.follower = follower;
        this.following = following;
        this.accepted = accepted;

    }

    public Long getId() { return id;}
    public void setId(Long id) { this.id = id;}

    public  String getFollower() { return follower;}
    public void setFollower(String follower) { this.follower = follower;}

    public String getFollowing() { return following;}
    public void setFollowing(String following) { this.following = following;}

    public Boolean getAccepted() { return accepted;}
    public void setAccepted(Boolean accepted) { this.accepted = accepted;}

    public CyUser getUser1() { return user1;}
    public void setUser1(CyUser user1) { this.user1 = user1;}

    public CyUser getUser2() { return user2;}
    public void setUser2(CyUser user2) { this.user2 = user2;}
}


