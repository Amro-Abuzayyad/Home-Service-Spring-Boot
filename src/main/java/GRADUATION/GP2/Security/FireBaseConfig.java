package GRADUATION.GP2.Security;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.io.InputStream;

@Configuration
public class FireBaseConfig {




        @PostConstruct
        public void initializeFirebase() {
            try {
                InputStream serviceAccount = getClass().getResourceAsStream("/firebase-service-account.json");

                if (serviceAccount == null) {
                    throw new IllegalStateException("Firebase service account file not found in resources folder.");
                }

                FirebaseOptions options = FirebaseOptions.builder()
                        .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                        .build();

                if (FirebaseApp.getApps().isEmpty()) {
                    FirebaseApp.initializeApp(options);
                }

            } catch (Exception e) {
                throw new RuntimeException("Failed to initialize Firebase", e);
            }
        }

}
