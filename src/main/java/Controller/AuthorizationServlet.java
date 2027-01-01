package Controller;

import com.google.api.client.extensions.servlet.auth.oauth2.AbstractAuthorizationCodeServlet;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.http.GenericUrl;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.DataStoreFactory;
import com.google.api.client.util.store.FileDataStoreFactory;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.util.Collections;

@SuppressWarnings("deprecation")
@WebServlet("/oauthcallback")
public class AuthorizationServlet extends AbstractAuthorizationCodeServlet {

    private static final String CLIENT_ID = System.getenv().getOrDefault("GOOGLE_CLIENT_ID", "");
    private static final String CLIENT_SECRET = System.getenv().getOrDefault("GOOGLE_CLIENT_SECRET", "");
    private static final String DATA_STORE_DIR = System.getenv().getOrDefault("GOOGLE_DATASTORE_DIR", "/tmp/umts-datastore");
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();

    private static final GoogleAuthorizationCodeFlow FLOW;

    static {
        try {
            FLOW = new GoogleAuthorizationCodeFlow.Builder(
                    new com.google.api.client.http.javanet.NetHttpTransport(),
                    JSON_FACTORY,
                    CLIENT_ID,
                    CLIENT_SECRET,
                    Collections.singleton("https://www.googleapis.com/auth/photoslibrary"))
                    .setDataStoreFactory(dataStoreFactory())
                    .setAccessType("offline")
                    .build();
        } catch (IOException e) {
            throw new RuntimeException("Error initializing Google Authorization Code Flow", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException, ServletException {
        String authorizationCode = request.getParameter("code");
        if (authorizationCode != null) {
            try {
                // Intercambiar el código de autorización por un token de acceso
                GoogleTokenResponse tokenResponse = FLOW.newTokenRequest(authorizationCode)
                        .setRedirectUri(getRedirectUri(request))
                        .execute();

                // Almacenar o utilizar el token de acceso según sea necesario
                // Por ejemplo, puedes almacenar el token en la sesión del usuario o en la base de datos
            } catch (IOException e) {
                // Manejar la excepción según sea necesario
                throw new ServletException("Error al intercambiar el código de autorización por un token de acceso", e);
            }
        }

        response.sendRedirect("/upload");
    }

    @Override
    protected String getRedirectUri(HttpServletRequest req) throws ServletException, IOException {
        GenericUrl url = new GenericUrl(req.getRequestURL().toString());
        url.setRawPath("/WebServices/oauthcallback");
        return url.build();
    }

    @Override
    protected String getUserId(HttpServletRequest req) throws ServletException, IOException {
        // Devuelve el ID del usuario
        return "user-id";
    }

    @Override
    protected GoogleAuthorizationCodeFlow initializeFlow() throws IOException {
        return FLOW;
    }

    private static DataStoreFactory dataStoreFactory() throws IOException {
        return new FileDataStoreFactory(new File(DATA_STORE_DIR));
    }
}