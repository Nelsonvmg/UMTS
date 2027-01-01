package Services;

import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.googleapis.auth.oauth2.GoogleTokenResponse;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.jackson2.JacksonFactory;
import com.google.photos.library.v1.PhotosLibraryClient;
import com.google.photos.library.v1.PhotosLibrarySettings;
import com.google.photos.library.v1.upload.UploadMediaItemRequest;
import com.google.photos.library.v1.upload.UploadMediaItemResponse;
import com.google.photos.library.v1.proto.NewMediaItem;
import com.google.photos.library.v1.util.NewMediaItemFactory;
import com.google.photos.library.v1.proto.BatchCreateMediaItemsResponse;
import com.google.photos.library.v1.proto.NewMediaItemResult;
import com.google.api.gax.core.FixedCredentialsProvider;
import com.google.auth.oauth2.AccessToken;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.rpc.Status;
import com.google.rpc.Code;
import com.google.photos.types.proto.MediaItem;
import com.google.api.gax.rpc.ApiException;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.primefaces.model.file.UploadedFile;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class GooglePhotosService {

    private static final JsonFactory JSON_FACTORY = JacksonFactory.getDefaultInstance();
    private static final List<String> SCOPES = Collections.singletonList("https://www.googleapis.com/auth/photoslibrary");
    private static final String CREDENTIALS_FILE_PATH = System.getenv().getOrDefault("GOOGLE_CREDENTIALS_RESOURCE", "/client_secret.json");
                                                        

    private PhotosLibraryClient photosLibraryClient;
    private GoogleAuthorizationCodeFlow flow;

    public GooglePhotosService() {
        initializeOAuthClient();
    }

    private void initializeOAuthClient() {
        try {
            InputStream in = GooglePhotosService.class.getResourceAsStream(CREDENTIALS_FILE_PATH);
            if (in == null) {
                throw new IllegalStateException("Resource not found: " + CREDENTIALS_FILE_PATH);
            }

            GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));
            flow = new GoogleAuthorizationCodeFlow.Builder(
                    new NetHttpTransport(), JSON_FACTORY, clientSecrets, SCOPES)
                    .setAccessType("offline")
                    .build();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void initializePhotosLibraryClient(GoogleCredentials credentials) {
        try {
            PhotosLibrarySettings settings = PhotosLibrarySettings.newBuilder()
                    .setCredentialsProvider(FixedCredentialsProvider.create(credentials))
                    .build();
            photosLibraryClient = PhotosLibraryClient.initialize(settings);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public GoogleCredentials exchangeAuthorizationCode(String authorizationCode, String redirectUri) {
        try {
            GoogleTokenResponse response = flow.newTokenRequest(authorizationCode)
                    .setRedirectUri(redirectUri)
                    .execute();
            AccessToken token = new AccessToken(response.getAccessToken(), null);
            return GoogleCredentials.create(token);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public PhotosLibraryClient getPhotosLibraryClient() {
        return photosLibraryClient;
    }

    public String uploadImage(UploadedFile uploadedFile) {
        try {
            // Verifica que el cliente de la biblioteca de fotos se haya inicializado correctamente
            if (photosLibraryClient != null) {
                System.out.println("Uploading media item...");

                Path tempFilePath = Files.createTempFile(null, null);
                File tempFile = tempFilePath.toFile();

                // Escribir los datos del UploadedFile al archivo temporal
                try (OutputStream outStream = new FileOutputStream(tempFile)) {
                    outStream.write(uploadedFile.getContent());
                }

                // Subir el archivo a Google Fotos
                try (RandomAccessFile randomAccessFile = new RandomAccessFile(tempFile, "r")) {
                    UploadMediaItemRequest uploadRequest = UploadMediaItemRequest.newBuilder()
                            .setMimeType(uploadedFile.getContentType())
                            .setDataFile(randomAccessFile)
                            .build();

                    UploadMediaItemResponse uploadResponse = photosLibraryClient.uploadMediaItem(uploadRequest);

                    if (uploadResponse != null && uploadResponse.getError() != null && uploadResponse.getError().isPresent()) {
                        System.out.println("Error during media upload: " + uploadResponse.getError().get());
                        return null;
                    } else if (uploadResponse != null && uploadResponse.getUploadToken() != null && uploadResponse.getUploadToken().isPresent()) {
                        String uploadToken = uploadResponse.getUploadToken().get();
                        System.out.println("Media item uploaded successfully. Upload token: " + uploadToken);
                        return createMediaItem(uploadToken, uploadedFile.getFileName(), "Descripción del elemento");
                    } else {
                        System.out.println("Upload response or token is null or not present in the response.");
                        return null;
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                    return null;
                } finally {
                    // Eliminar el archivo temporal
                    Files.deleteIfExists(tempFilePath);
                    System.out.println("Temp file deleted.");
                }
            } else {
                System.out.println("PhotosLibraryClient is null. Unable to upload media item.");
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private String createMediaItem(String uploadToken, String fileName, String itemDescription) {
        try {
            NewMediaItem newMediaItem = NewMediaItemFactory
                    .createNewMediaItem(uploadToken, fileName, itemDescription);
            List<NewMediaItem> newItems = Arrays.asList(newMediaItem);

            BatchCreateMediaItemsResponse response = photosLibraryClient.batchCreateMediaItems(newItems);
            for (NewMediaItemResult itemsResponse : response.getNewMediaItemResultsList()) {
                Status status = itemsResponse.getStatus();
                if (status.getCode() == Code.OK_VALUE) {
                    MediaItem createdItem = itemsResponse.getMediaItem();
                    return createdItem.getProductUrl();
                } else {
                    // Manejar error
                }
            }
        } catch (ApiException e) {
            e.printStackTrace();
        }
        return null;
    }
}
