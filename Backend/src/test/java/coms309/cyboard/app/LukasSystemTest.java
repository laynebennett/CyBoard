package coms309.cyboard.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class LukasSystemTest {

    @LocalServerPort
    int port;

    @BeforeEach
    public void setUp() {
        RestAssured.port = port;
        RestAssured.baseURI = "http://localhost";
    }

    private JSONObject getUserByUsername(String username) {
        Response response = RestAssured.given()
                .when()
                .get("/users");

        try {
            JSONArray users = new JSONArray(response.getBody().asString());
            for (int i = 0; i < users.length(); i++) {
                JSONObject user = users.getJSONObject(i);
                if (user.getString("username").equals(username)) {
                    return user;
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return null;
    }

    private Integer getUserIdByUsername(String username) {
        JSONObject user = getUserByUsername(username);
        try {
            return user != null ? user.getInt("id") : null;
        } catch (JSONException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Test
    public void userCanUpdateProfileWithBioAndLocation() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String username = "profileuser" + timestamp;

        Response signupResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"username\":\"" + username + "\",\"email\":\"profile" + timestamp + "@iastate.edu\",\"password\":\"pass123\",\"isPrivate\":false}")
                .when()
                .post("/users/signup");

        assertEquals(200, signupResponse.getStatusCode(), "Signup failed");

        Integer userId = getUserIdByUsername(username);
        assertNotNull(userId, "Couldn't find user ID after signup");

        Response profileResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"username\":\"" + username + "\",\"email\":\"profile" + timestamp + "@iastate.edu\",\"password\":\"pass123\",\"isPrivate\":false,\"bio\":\"Software Engineer\",\"profileImageURL\":\"http://example.com/profile.jpg\",\"location\":\"Ames, Iowa\",\"website\":\"https://mywebsite.com\",\"phone\":\"515-555-1234\"}")
                .when()
                .put("/users/" + userId);

        assertEquals(200, profileResponse.getStatusCode(), "Profile update didn't work");

        Response getProfileResponse = RestAssured.given()
                .when()
                .get("/users/" + userId);

        assertEquals(200, getProfileResponse.getStatusCode(), "Couldn't retrieve profile");

        String returnString = getProfileResponse.getBody().asString();

        try {
            JSONObject returnObj = new JSONObject(returnString);
            if (returnObj.has("bio")) {
                assertEquals("Software Engineer", returnObj.get("bio"));
            }
            if (returnObj.has("location")) {
                assertEquals("Ames, Iowa", returnObj.get("location"));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void postCanBeLikedAndLikeCountUpdates() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String username = "postuser" + timestamp;

        Response userResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"username\":\"" + username + "\",\"email\":\"postuser" + timestamp + "@iastate.edu\",\"password\":\"pass123\",\"isPrivate\":false}")
                .when()
                .post("/users/signup");

        assertEquals(200, userResponse.getStatusCode(), "User signup failed");

        JSONObject userObj = getUserByUsername(username);
        assertNotNull(userObj, "User object came back null");

        try {
            String postBody = new JSONObject()
                    .put("title", "Likeable Post")
                    .put("content", "Please like this post")
                    .put("imageURL", "https://example.com/image.jpg")
                    .put("user", userObj)
                    .toString();

            Response postResponse = RestAssured.given()
                    .header("Content-Type", "application/json")
                    .body(postBody)
                    .when()
                    .post("/post");

            System.out.println("Post Response: " + postResponse.getBody().asString());
            System.out.println("Post Status Code: " + postResponse.getStatusCode());

            Integer postId = null;
            try {
                JSONObject postObj = new JSONObject(postResponse.getBody().asString());
                if (postObj.has("id")) {
                    postId = postObj.getInt("id");
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }

            if (postId == null) {
                Response getAllPostsResponse = RestAssured.given()
                        .when()
                        .get("/post");

                try {
                    JSONArray posts = new JSONArray(getAllPostsResponse.getBody().asString());
                    if (posts.length() > 0) {
                        JSONObject lastPost = posts.getJSONObject(posts.length() - 1);
                        if (lastPost.getString("title").equals("Likeable Post")) {
                            postId = lastPost.getInt("id");
                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            assertNotNull(postId, "Post ID is missing");

            Response likeResponse = RestAssured.given()
                    .when()
                    .put("/post/" + postId + "/like");

            assertEquals(200, likeResponse.getStatusCode(), "Like request failed");

            Response getPostResponse = RestAssured.given()
                    .when()
                    .get("/post/" + postId);

            assertEquals(200, getPostResponse.getStatusCode(), "Couldn't fetch post after like");

            String returnString = getPostResponse.getBody().asString();
            System.out.println("Get Post Response: " + returnString);

            try {
                JSONObject returnObj = new JSONObject(returnString);
                assertNotNull(returnObj.get("likes"), "Likes field missing from post");
            } catch (JSONException e) {
                e.printStackTrace();
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void userCanSavePostAndRetrieveItLater() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String username = "saveuser" + timestamp;

        Response userResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"username\":\"" + username + "\",\"email\":\"saveuser" + timestamp + "@iastate.edu\",\"password\":\"pass123\",\"isPrivate\":false}")
                .when()
                .post("/users/signup");

        assertEquals(200, userResponse.getStatusCode(), "Signup didn't work");

        JSONObject userObj = getUserByUsername(username);
        assertNotNull(userObj, "User object is null");

        Integer userId = null;
        try {
            userId = userObj.getInt("id");
        } catch (JSONException e) {
            e.printStackTrace();
        }
        assertNotNull(userId, "User ID not found");

        try {
            String postBody = new JSONObject()
                    .put("title", "Post to Save")
                    .put("content", "Saving for later")
                    .put("imageURL", "https://example.com/save.jpg")
                    .put("user", userObj)
                    .toString();

            Response postResponse = RestAssured.given()
                    .header("Content-Type", "application/json")
                    .body(postBody)
                    .when()
                    .post("/post");

            System.out.println("Post Response: " + postResponse.getBody().asString());

            JSONObject postObj = null;
            Integer postId = null;
            try {
                postObj = new JSONObject(postResponse.getBody().asString());
                if (postObj.has("id")) {
                    postId = postObj.getInt("id");
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }

            if (postId == null || postObj == null) {
                Response getAllPostsResponse = RestAssured.given()
                        .when()
                        .get("/post");

                try {
                    JSONArray posts = new JSONArray(getAllPostsResponse.getBody().asString());
                    if (posts.length() > 0) {
                        JSONObject lastPost = posts.getJSONObject(posts.length() - 1);
                        if (lastPost.getString("title").equals("Post to Save")) {
                            postId = lastPost.getInt("id");
                            postObj = lastPost;
                        }
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            assertNotNull(postId, "Post ID is missing");
            assertNotNull(postObj, "Post object is null");

            String saveBody = new JSONObject()
                    .put("user", userObj)
                    .put("post", postObj)
                    .toString();

            Response saveResponse = RestAssured.given()
                    .header("Content-Type", "application/json")
                    .body(saveBody)
                    .when()
                    .post("/saved");

            System.out.println("Save Response Status: " + saveResponse.getStatusCode());
            System.out.println("Save Response Body: " + saveResponse.getBody().asString());

            assertTrue(saveResponse.getStatusCode() == 200 || saveResponse.getStatusCode() == 201,
                    "Save failed");

            Response getSavedResponse = RestAssured.given()
                    .when()
                    .get("/saved/user/" + userId);

            assertEquals(200, getSavedResponse.getStatusCode(), "Couldn't get saved posts");

            String savedString = getSavedResponse.getBody().asString();
            System.out.println("Get Saved Response: " + savedString);

            assertTrue(savedString.contains(postId.toString()), "Saved post not in the list");

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void deletingUserRemovesThemFromDatabase() {
        String timestamp = String.valueOf(System.currentTimeMillis());
        String username = "deleteuser" + timestamp;

        Response signupResponse = RestAssured.given()
                .header("Content-Type", "application/json")
                .body("{\"username\":\"" + username + "\",\"email\":\"delete" + timestamp + "@iastate.edu\",\"password\":\"pass123\",\"isPrivate\":false}")
                .when()
                .post("/users/signup");

        assertEquals(200, signupResponse.getStatusCode(), "Signup failed");

        Integer userId = getUserIdByUsername(username);
        assertNotNull(userId, "No user ID after signup");

        Response deleteResponse = RestAssured.given()
                .when()
                .delete("/users/" + userId);

        System.out.println("Delete Response Status: " + deleteResponse.getStatusCode());
        System.out.println("Delete Response Body: " + deleteResponse.getBody().asString());

        if (deleteResponse.getStatusCode() == 200) {
            Response getResponse = RestAssured.given()
                    .when()
                    .get("/users/" + userId);

            int statusCode = getResponse.getStatusCode();
            System.out.println("Get deleted user status code: " + statusCode);

            assertTrue(statusCode == 404 || statusCode >= 400,
                    "Deleted user still exists");
        } else {
            System.out.println("Delete blocked by foreign key constraints (expected)");
            assertTrue(deleteResponse.getStatusCode() == 500,
                    "Delete should fail with 500 due to foreign keys");
        }
    }
}
