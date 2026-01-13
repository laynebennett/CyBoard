package coms309.cyboard.app;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
@ConditionalOnProperty(
        name = "spring.security.oauth2.client.registration.google.client-id",
        matchIfMissing = false
)
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    @Autowired
    private CyUserRepo userRepo;

    @Autowired
    private AdminRepo adminRepo;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        CustomOAuth2User oauthUser = (CustomOAuth2User) authentication.getPrincipal();

        String email = oauthUser.getEmail();
        String name = oauthUser.getName();
        String googleId = oauthUser.getGoogleId();

        // Check if user exists by Google ID first
        Optional<CyUser> userByGoogleId = userRepo.findByGoogleId(googleId);
        CyUser user;

        if (userByGoogleId.isPresent()) {
            user = userByGoogleId.get();
        } else {
            // Check if email already exists
            Optional<CyUser> userByEmail = userRepo.findByEmail(email);

            if (userByEmail.isPresent()) {
                // Link Google account to existing user
                user = userByEmail.get();
                user.setGoogleId(googleId);
                user.setAuthProvider("GOOGLE");
                userRepo.save(user);
            } else {
                // Create new user
                user = new CyUser();
                user.setEmail(email);
                user.setUsername(generateUniqueUsername(email));
                user.setGoogleId(googleId);
                user.setAuthProvider("GOOGLE");
                user.setIsPrivate(false);
                user.setPassword(null); // OAuth users don't have passwords
                userRepo.save(user);
            }
        }

        // Redirect to user profile
        response.sendRedirect("/users/" + user.getId());
    }

    private String generateUniqueUsername(String email) {
        String baseUsername = email.split("@")[0];
        String username = baseUsername;
        int counter = 1;

        while (userRepo.existsByUsername(username)) {
            username = baseUsername + counter;
            counter++;
        }

        return username;
    }
}