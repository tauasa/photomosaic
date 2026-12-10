package org.tauasa.apps.photomosaic.provider.google;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.auth.oauth2.TokenResponseException;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.java6.auth.oauth2.VerificationCodeReceiver;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.util.store.FileDataStoreFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.file.Files;
import java.util.List;

/**
 * Google sign-in via the OAuth 2.0 installed-application (loopback) flow.
 *
 * <p>The user supplies their own Desktop OAuth client ({@code client_secret.json}) and consents
 * in their browser. The app only ever holds a short-lived token for the read-only Picker scope;
 * no password is entered into the app.
 */
public final class GoogleAuth {

    public static final String PICKER_SCOPE =
            "https://www.googleapis.com/auth/photospicker.mediaitems.readonly";

    private static final String USER = "user"; // the key the sign-in is saved under

    private final GsonFactory json = GsonFactory.getDefaultInstance();
    private final HttpTransport transport;
    private final VerificationCodeReceiver receiver;
    private final AuthorizationCodeInstalledApp.Browser browser;

    public GoogleAuth() {
        this(new NetHttpTransport(),
                new LocalServerReceiver.Builder()
                        .setHost("localhost")
                        .setPort(-1) // pick a free loopback port
                        .build(),
                new AuthorizationCodeInstalledApp.DefaultBrowser());
    }

    /** For tests: stands in for Google, the loopback server and the user's browser. */
    GoogleAuth(HttpTransport transport, VerificationCodeReceiver receiver,
               AuthorizationCodeInstalledApp.Browser browser) {
        this.transport = transport;
        this.receiver = receiver;
        this.browser = browser;
    }

    /**
     * A working sign-in: the saved one, refreshed if it needs it, or a new one from the user's
     * browser when there's none saved or Google no longer accepts it.
     */
    public Credential authorize(File clientSecretJson, File tokensDir) throws IOException {
        if (!clientSecretJson.isFile()) {
            throw new IOException("client_secret.json not found at " + clientSecretJson);
        }
        Files.createDirectories(tokensDir.toPath());

        try (Reader reader = new InputStreamReader(Files.newInputStream(clientSecretJson.toPath()))) {
            GoogleClientSecrets secrets = GoogleClientSecrets.load(json, reader);

            GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(
                    transport, json, secrets, List.of(PICKER_SCOPE))
                    .setDataStoreFactory(new FileDataStoreFactory(tokensDir))
                    .setAccessType("offline")
                    .build();

            AuthorizationCodeInstalledApp app = new AuthorizationCodeInstalledApp(flow, receiver, browser);
            Credential credential = app.authorize(USER); // the saved sign-in, or a new one
            try {
                Long expires = credential.getExpiresInSeconds();
                if (credential.getAccessToken() == null || (expires != null && expires <= 60)) {
                    credential.refreshToken();
                }
                return credential;
            } catch (TokenResponseException e) {
                if (!signInIsDead(e)) {
                    throw e;
                }
                // Forget it, or every later attempt would fail the same way.
                flow.getCredentialDataStore().delete(USER);
                return app.authorize(USER);
            }
        }
    }

    /**
     * Whether Google refused the saved sign-in itself: it expired, the user withdrew it, or it
     * came from a different OAuth client. Only signing in again helps.
     */
    private static boolean signInIsDead(TokenResponseException e) {
        String error = e.getDetails() == null ? null : e.getDetails().getError();
        return "invalid_grant".equals(error) || "unauthorized_client".equals(error);
    }
}
