package coms309.cyboard.app;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.List;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import javax.imageio.ImageIO;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LayneSystemTest {

    @LocalServerPort
    int port;

    @BeforeEach
    public void setUp() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
    }

    @Test
    public void testUserFollow() {

        String timestamp = String.valueOf(System.currentTimeMillis());

        // Create an example user to follow
        Response signupResponse1 = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"username\":\"follow1" + timestamp + "\",\"email\":\"follow1" + timestamp + "@iastate.edu\",\"password\":\"pass123\",\"isPrivate\":false}")
                .when()
                .post("/users/signup");

        Response getUser1Response = RestAssured.given()
                .when()
                .get("/users/username/follow1" + timestamp);

        String username1 = getUser1Response.jsonPath().getString("username");//save username
        System.out.println("Username1: " + username1);

        int statusCode1 = signupResponse1.getStatusCode();
        assertEquals(200, statusCode1);

        // Create an example user to be followed
        Response signupResponse2 = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"username\":\"follow2" + timestamp + "\",\"email\":\"follow2" + timestamp + "@iastate.edu\",\"password\":\"pass123\",\"isPrivate\":false}")
                .when()
                .post("/users/signup");

        Response getUser2Response = RestAssured.given()
                .when()
                .get("/users/username/follow2" + timestamp);

        String username2 = getUser2Response.jsonPath().getString("username");//save username
        System.out.println("Username2: " + username2);

        int statusCode2 = signupResponse2.getStatusCode();
        assertEquals(200, statusCode2);

        Response followResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"follower\":\""+ username1 +"\",\"following\":\"" + username2 +"\"}")
                .when()
                .post("/follower");

        Response getUser1Response1 = RestAssured.given()
                .when()
                .get("/users/username/" + username1);

        assertEquals(200, getUser1Response1.getStatusCode());

        // Check followers/following count
        String followingCount = getUser1Response1.jsonPath().getString("following"); // or "following.size()" if it's an array
        assertEquals("1", followingCount); // follow1 is following 1 person (follow2)
        System.out.println("Following Count: " + followingCount);

        // Get user2 and check their followers count
        Response getUser2Response2 = RestAssured.given()
                .when()
                .get("/users/username/" + username2);

        int followersCount = getUser2Response2.jsonPath().getInt("followers"); // or "followers.size()" if it's an array
        assertEquals(1, followersCount); // follow2 has 1 follower (follow1)

        Response getFollowerResponse = RestAssured.given()
                .when()
                .get("/follower/follower/" + username2);

        assertEquals(200, getFollowerResponse.getStatusCode());

        Response getFollowingResponse = RestAssured.given()
                .when()
                .get("/follower/following/" + username1);

        String followId = getFollowingResponse.jsonPath().getString("id");
        followId = followId.replace("[", "").replace("]", "");

        assertEquals(200, getFollowingResponse.getStatusCode());

        System.out.println("followId: " + followId);

        Response acceptFollowResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"accepted\":true}")
                .when()
                .put("/follower/accepted/" + followId);

        assertEquals(200, acceptFollowResponse.getStatusCode());

        Response deleteFollowResponse = RestAssured.given()
                .when()
                .delete("/follower/" + followId);

        assertEquals(200, deleteFollowResponse.getStatusCode());
    }

    @Test
    public void testPostCommentAndLikeFunctionality() {

        String timestamp = String.valueOf(System.currentTimeMillis());

        Response signupResponse1 = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"username\":\"exampleuser" + timestamp + "\",\"email\":\"exampleuser" + timestamp + "@iastate.edu\",\"password\":\"pass123\",\"isPrivate\":false}")
                .when()
                .post("/users/signup");

        Response getUser1Response = RestAssured.given()
                .when()
                .get("/users/username/exampleuser" + timestamp);

        String username = getUser1Response.jsonPath().getString("username");//save username
        System.out.println("Username: " + username);

        String userId = getUser1Response.jsonPath().getString("id");
        System.out.println("UserId: " + userId);

        Response postResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"title\":\"First Post\",\"content\":\"Comment on this post\",\"imageURL\":\"http://example.com/image.jpg\",\"classification\":\"public\",\"user\":{\"id\":" + userId + "}}") // Use actual userId
                .when()
                .post("/post");

        System.out.println("PostResponse: " + postResponse.getBody().asString());
        assertEquals(200, postResponse.getStatusCode()); // Check post creation succeeded
        String postId = postResponse.jsonPath().getString("id");
        assertNotNull(postId);

        Response commentResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"content\":\"HI\",\"author\":\"" + username + "\",\"postId\":" + postId + "}") // Fix: need quotes around username, no quotes around postId if it's an int
                .when()
                .post("/comments");

        assertEquals(200, commentResponse.getStatusCode());

        Response getAllCommentsResponse = RestAssured.given()
                .when()
                .get("/comments/post/" + postId);

        assertEquals(200, getAllCommentsResponse.getStatusCode());

        // Get list of comments
        int commentCount = getAllCommentsResponse.jsonPath().getList("$").size();
        assertEquals(1, commentCount); // Should have 1 comment

        String author = getAllCommentsResponse.jsonPath().getString("[0].author"); // Get first comment's author
        assertEquals(username, author);

        String content = getAllCommentsResponse.jsonPath().getString("[0].content");
        assertEquals("HI", content);

        Response likeResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"username\":\"" + username + "\",\"postId\":" + postId + ", \"shown\":true}") // Fix: need quotes around username, no quotes around postId if it's an int
                .when()
                .post("/comments");

        assertEquals(200, likeResponse.getStatusCode());

        Response getLikesResponse = RestAssured.given()
                .when()
                .get("/like/post/" + postId);

        assertEquals(200, getLikesResponse.getStatusCode());

        Response getAllLikesResponse = RestAssured.given()
                .when()
                .get("/like");

        assertEquals(200, getAllLikesResponse.getStatusCode());
    }


    @Test
    public void testSearchFunctionality() {

        // Create a user

        String timestamp = String.valueOf(System.currentTimeMillis());

        Response signupResponse1 = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"username\":\"searchtestuser" + timestamp + "\",\"email\":\"exampleuser" + timestamp + "@iastate.edu\",\"password\":\"pass123\",\"isPrivate\":false}")
                .when()
                .post("/users/signup");

        Response getUser1Response = RestAssured.given()
                .when()
                .get("/users/username/searchtestuser" + timestamp);

        String username = getUser1Response.jsonPath().getString("username");//save username
        System.out.println("Username: " + username);

        String userId = getUser1Response.jsonPath().getString("id");
        System.out.println("UserId: " + userId);

        Response postResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"title\":\"First Post\",\"content\":\"Search this post\",\"imageURL\":\"http://example.com/image.jpg\",\"classification\":\"public\",\"user\":{\"id\":" + userId + "}}") // Use actual userId
                .when()
                .post("/post");

        System.out.println("PostResponse: " + postResponse.getBody().asString());
        assertEquals(200, postResponse.getStatusCode()); // Check post creation succeeded
        String postId = postResponse.jsonPath().getString("id");
        assertNotNull(postId);

        // Create a tag to search for
        Response tagResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"name\":\"cats\"}")
                .when()
                .post("/api/tags");

        // Search for cats tag
        Response searchResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .queryParam("q", "cats")
                .when()
                .get("/search");

        assertEquals(200, searchResponse.getStatusCode());

        // Save search history
        Response searchHistoryResponse1 = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"username\": \"" + username + "\", \"query\":\"cats\" }")
                .when()
                .post("/searchhistory");

        assertEquals(200, searchHistoryResponse1.getStatusCode());

        // Verify search results contain tags
        List<String> tagNames = searchResponse.jsonPath().getList("tags.name");
        assertTrue(tagNames.contains("cats"));

        // Verify search for partial username search "search"
        Response userSearchResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .queryParam("q", "searchtest")
                .when()
                .get("/search");

        assertEquals(200, userSearchResponse.getStatusCode());

        // Save search history
        Response searchHistoryResponse2 = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"username\": \"" + username + "\", \"query\":\"searchtest\" }")
                .when()
                .post("/searchhistory");

        assertEquals(200, searchHistoryResponse2.getStatusCode());


        // Verify their username is in the search results
        List<String> usernames = userSearchResponse.jsonPath().getList("users.username");
        assertTrue(usernames.contains("searchtestuser"));

        //Check search history
        Response getSearchHistoryResponse = RestAssured.given()
                .when()
                .get("/searchhistory/username/" + username);

        List<String> historyNames = getSearchHistoryResponse.jsonPath().getList("username");//save username

        //make sure only the correct username is in the response
        for(String historyName : historyNames) {
            assertEquals(historyName, username);
        }

        //Delete search history
        Response delSearchHistoryResponse = RestAssured.given()
                .when()
                .delete("/searchhistory/username/" + username);

        assertEquals(200, delSearchHistoryResponse.getStatusCode());

        //Check search history
        Response getAllSearchHistoryResponse = RestAssured.given()
                .when()
                .get("/searchhistory");

        assertEquals(200, getAllSearchHistoryResponse.getStatusCode());

        List<String> allHistoryNames = getAllSearchHistoryResponse.jsonPath().getList("username");//save username

        for(String historyName : allHistoryNames) {
            assertNotEquals(historyName, username);
        }

    }

    @Test
    public void testDeletePostAndVerifyRemoval() {
// Create a user

        String timestamp = String.valueOf(System.currentTimeMillis());

        Response signupResponse1 = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"username\":\"deletetestuser" + timestamp + "\",\"email\":\"exampleuser" + timestamp + "@iastate.edu\",\"password\":\"pass123\",\"isPrivate\":false}")
                .when()
                .post("/users/signup");

        Response getUser1Response = RestAssured.given()
                .when()
                .get("/users/username/deletetestuser" + timestamp);

        String username = getUser1Response.jsonPath().getString("username");//save username
        System.out.println("Username: " + username);

        String userId = getUser1Response.jsonPath().getString("id");
        System.out.println("UserId: " + userId);

        Response postResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"title\":\"First Post\",\"content\":\"Delete this post\",\"imageURL\":\"http://example.com/image.jpg\",\"classification\":\"public\",\"user\":{\"id\":" + userId + "}}") // Use actual userId
                .when()
                .post("/post");

        System.out.println("PostResponse: " + postResponse.getBody().asString());
        assertEquals(200, postResponse.getStatusCode()); // Check post creation succeeded
        String postId = postResponse.jsonPath().getString("id");
        assertNotNull(postId);

        Response deleteResponse = RestAssured.given()
                .when()
                .delete("/post/" + postId);

        assertEquals(200, deleteResponse.getStatusCode());

        Response getResponse = RestAssured.given()
                .when()
                .get("/post/" + postId);

        int statusCode = getResponse.getStatusCode();
        assertTrue(statusCode == 404 || statusCode >= 400);
    }

    @Test
    public void testMarket() {

        String timestamp = String.valueOf(System.currentTimeMillis());

        Response signupResponse1 = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"username\":\"exampleuser" + timestamp + "\",\"email\":\"exampleuser" + timestamp + "@iastate.edu\",\"password\":\"pass123\",\"isPrivate\":false}")
                .when()
                .post("/users/signup");

        Response getUser1Response = RestAssured.given()
                .when()
                .get("/users/username/exampleuser" + timestamp);

        String username = getUser1Response.jsonPath().getString("username");//save username
        System.out.println("Username: " + username);

        String userId = getUser1Response.jsonPath().getString("id");
        System.out.println("UserId: " + userId);

        Response postResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"title\":\"Test for sale\",\"content\":\"Best price for test\",\"imageURL\":\"http://example.com/image.jpg\",\"classification\":\"public\",\"user\":{\"id\":" + userId + "}}") // Use actual userId
                .when()
                .post("/post");

        System.out.println("PostResponse: " + postResponse.getBody().asString());
        assertEquals(200, postResponse.getStatusCode()); // Check post creation succeeded
        String postId = postResponse.jsonPath().getString("id");
        assertNotNull(postId);

        Response marketResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"address\":\"Test Street\",\"itemCondition\":\"good\",\"postId\":" + postId + ", \"sold\":"+false+",\"price\":"+99.99+"}") // Fix: need quotes around username, no quotes around postId if it's an int
                .when()
                .post("/market");

        assertEquals(200, marketResponse.getStatusCode());

        Response getAllMarketResponse = RestAssured.given()
                .when()
                .get("/market");

        assertEquals(200, getAllMarketResponse.getStatusCode());


        Response getResponse = RestAssured.given()
                .when()
                .get("/post/" + postId);

        assertEquals(200, getResponse.getStatusCode());
        String marketId = getResponse.jsonPath().getString("marketInfo.id");

        Response getMarketResponse = RestAssured.given()
                .when()
                .get("/market/" + marketId);

        assertEquals(200, getMarketResponse.getStatusCode());

        Response marketPutResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"address\":\"Test Street\",\"itemCondition\":\"bad\", \"sold\":"+true+",\"price\":"+50.99+"}") // Fix: need quotes around username, no quotes around postId if it's an int
                .when()
                .put("/market/" + marketId);

        assertEquals(200, marketPutResponse.getStatusCode());

        Response deleteMarketResponse = RestAssured.given()
                .when()
                .delete("/market/" + marketId);

        assertEquals(200, deleteMarketResponse.getStatusCode());
    }

    @Test
    public void testImageUploadAndRetrieval() throws IOException {
        // Create a test image file
        File testImage = createTestImage();

        try {
            // Test POST - Upload image with default quality
            Response uploadResponse = RestAssured.given()
                    .multiPart("image", testImage, "image/jpeg")
                    .when()
                    .post("/image");

            assertEquals(200, uploadResponse.getStatusCode());
            String imageURL = uploadResponse.getBody().asString();
            assertNotNull(imageURL);
            assertTrue(imageURL.contains("compressed_"));
            System.out.println("Uploaded image URL: " + imageURL);

            // Extract image name from URL
            String imageName = imageURL.substring(imageURL.lastIndexOf("/") + 1);
            System.out.println("Image name: " + imageName);

            // Test GET - Retrieve the uploaded image
            Response getResponse = RestAssured.given()
                    .when()
                    .get("/image/" + imageName);

            assertEquals(200, getResponse.getStatusCode());
            assertEquals("image/jpeg", getResponse.getContentType());
            byte[] imageBytes = getResponse.getBody().asByteArray();
            assertTrue(imageBytes.length > 0);
            System.out.println("Retrieved image size: " + imageBytes.length + " bytes");

            // Test DELETE - Delete the uploaded image
            Response deleteResponse = RestAssured.given()
                    .when()
                    .delete("/image/" + imageName);

            assertEquals(200, deleteResponse.getStatusCode());
            String deleteMessage = deleteResponse.getBody().asString();
            assertEquals("File deleted successfully", deleteMessage);
            System.out.println("Delete response: " + deleteMessage);

            // Verify image is deleted by trying to retrieve it again
            Response getAfterDeleteResponse = RestAssured.given()
                    .when()
                    .get("/image/" + imageName);

            assertEquals(500, getAfterDeleteResponse.getStatusCode()); // Should fail with IOException

        } finally {
            // Clean up test file
            if (testImage.exists()) {
                testImage.delete();
            }
        }
    }

    //Helper method to create a test image file
    private File createTestImage() throws IOException {
        // Create a simple test image (100x100 red square)
        BufferedImage image = new BufferedImage(100, 100, BufferedImage.TYPE_INT_RGB);
        for (int x = 0; x < 100; x++) {
            for (int y = 0; y < 100; y++) {
                image.setRGB(x, y, 0xFF0000); // Red color
            }
        }

        // Save to temporary file
        File tempFile = File.createTempFile("test_image_", ".jpg");
        ImageIO.write(image, "jpg", tempFile);

        return tempFile;
    }

    @Test
    public void testAdmin() {

        String timestamp = String.valueOf(System.currentTimeMillis());

        Response signupResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"username\":\"exampleuser" + timestamp + "\",\"email\":\"exampleuser" + timestamp + "@iastate.edu\",\"password\":\"pass123\",\"isPrivate\":false}")
                .when()
                .post("/users/signup");

        Response getUserResponse = RestAssured.given()
                .when()
                .get("/users/username/exampleuser" + timestamp);

        String username = getUserResponse.jsonPath().getString("username");//save username
        System.out.println("Username: " + username);

        String userId = getUserResponse.jsonPath().getString("id");
        System.out.println("UserId: " + userId);



        Response adminCreateResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"username\": \""+ username +"\"}")
                .when()
                .post("/admins");

        // DEBUGGING
        System.out.println("Admin Create Status Code: " + adminCreateResponse.getStatusCode());
        System.out.println("Admin Create Response Body: " + adminCreateResponse.getBody().asString());
        System.out.println("Admin Create Content-Type: " + adminCreateResponse.getContentType());


        assertEquals(200, adminCreateResponse.getStatusCode());
        String adminId = adminCreateResponse.jsonPath().getString("id");


        Response getAllAdminsResponse = RestAssured.given()
                .when()
                .get("/admins");

        assertEquals(200, getAllAdminsResponse.getStatusCode());

        Response getAdminByIdResponse = RestAssured.given()
                .when()
                .get("/admins/" + adminId);

        assertEquals(200, getAdminByIdResponse.getStatusCode());

        Response getIsAdminResponse = RestAssured.given()
                .when()
                .get("/admins/isAdmin/" + username);

        assertEquals(200, getIsAdminResponse.getStatusCode());
        assertEquals("true", getIsAdminResponse.getBody().asString());


        Response adminPutResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"id\": "+adminId+",\"username\": \""+ username +"_updated\"}")
                .when()
                .put("/admins");

        assertEquals(200, adminPutResponse.getStatusCode());

        Response delAdminByIdResponse = RestAssured.given()
                .when()
                .delete("/admins/" + adminId);

        assertEquals(200, delAdminByIdResponse.getStatusCode());

    }



}
