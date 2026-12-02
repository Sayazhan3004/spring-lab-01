
package kz.iitu.springlab;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class BCryptGenerator {

    public static void main(String[] args) {

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder(10);

        String userHash = encoder.encode("user123");
        String adminHash = encoder.encode("admin123");

        System.out.println("========== PASSWORD CHECK ==========");

        System.out.println(
                "USER MATCHES: " +
                        encoder.matches("user123", userHash)
        );

        System.out.println(
                "ADMIN MATCHES: " +
                        encoder.matches("admin123", adminHash)
        );

        System.out.println("========== SQL FOR V7 ==========");

        System.out.println(
                "UPDATE app_user SET password_hash = '" +
                        userHash +
                        "' WHERE username = 'user';"
        );

        System.out.println(
                "UPDATE app_user SET password_hash = '" +
                        adminHash +
                        "' WHERE username = 'admin';"
        );

        System.out.println("========== FINISHED ==========");
    }
}
