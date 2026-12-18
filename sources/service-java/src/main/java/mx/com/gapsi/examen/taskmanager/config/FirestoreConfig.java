package mx.com.gapsi.examen.taskmanager.config;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.FirestoreOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;

/**
 * Configuración del cliente de Firestore.
 * Usa Application Default Credentials: en Cloud Run, la service account del
 * servicio; en local, GOOGLE_APPLICATION_CREDENTIALS apuntando a un JSON.
 */
@Configuration
public class FirestoreConfig {

    @Value("${gapsi.firestore.project-id}")
    private String projectId;

    @Bean
    public Firestore firestore() throws IOException {
        FirestoreOptions options = FirestoreOptions.getDefaultInstance().toBuilder()
                .setProjectId(projectId)
                .setCredentials(GoogleCredentials.getApplicationDefault())
                .build();
        return options.getService();
    }
}
