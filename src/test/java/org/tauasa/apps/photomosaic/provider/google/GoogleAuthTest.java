package org.tauasa.apps.photomosaic.provider.google;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.auth.oauth2.StoredCredential;
import com.google.api.client.auth.oauth2.TokenResponseException;
import com.google.api.client.extensions.java6.auth.oauth2.VerificationCodeReceiver;
import com.google.api.client.http.LowLevelHttpRequest;
import com.google.api.client.http.LowLevelHttpResponse;
import com.google.api.client.testing.http.MockHttpTransport;
import com.google.api.client.testing.http.MockLowLevelHttpRequest;
import com.google.api.client.testing.http.MockLowLevelHttpResponse;
import com.google.api.client.util.store.DataStore;
import com.google.api.client.util.store.FileDataStoreFactory;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class GoogleAuthTest {

    private static final long HOUR = 3_600_000;

    @TempDir
    Path dir;

    private File client;
    private File tokens;
    private int browserOpened;
    private int refreshes;
    private int refreshStatus = 200;
    private String refreshReply = token("refreshed");

    @BeforeEach
    void setUp() throws IOException {
        tokens = dir.resolve("tokens").toFile();
        client = dir.resolve("client.json").toFile();
        Files.writeString(client.toPath(), """
                {"installed": {"client_id": "made-up", "client_secret": "made-up",
                 "auth_uri": "https://example.com/auth", "token_uri": "https://example.com/token"}}""");
    }

    @Test
    void theFirstSignInAsksInTheBrowser() throws IOException {
        Credential credential = authorize();

        assertEquals(1, browserOpened);
        assertEquals("from-browser", credential.getAccessToken());
    }

    @Test
    void aSignInThatIsStillGoodIsReused() throws IOException {
        save("saved", System.currentTimeMillis() + HOUR);

        Credential credential = authorize();

        assertEquals("saved", credential.getAccessToken());
        assertEquals(0, browserOpened);
        assertEquals(0, refreshes);
    }

    @Test
    void anExpiredSignInIsRefreshedWithoutAsking() throws IOException {
        save("expired", System.currentTimeMillis() - HOUR);

        Credential credential = authorize();

        assertEquals("refreshed", credential.getAccessToken());
        assertEquals(0, browserOpened);
    }

    @ParameterizedTest
    @ValueSource(strings = {"invalid_grant", "unauthorized_client"})
    void aSignInGoogleNoLongerAcceptsAsksInTheBrowserAgain(String error) throws IOException {
        save("expired", System.currentTimeMillis() - HOUR);
        refreshStatus = 400;
        refreshReply = error(error);

        Credential credential = authorize();

        assertEquals(1, browserOpened);
        assertEquals("from-browser", credential.getAccessToken());

        // The new sign-in replaces the old one, so the next time doesn't ask.
        assertEquals("from-browser", authorize().getAccessToken());
        assertEquals(1, browserOpened);
    }

    @Test
    void aBadClientFileIsReportedAndTheSavedSignInKept() throws IOException {
        save("expired", System.currentTimeMillis() - HOUR);
        refreshStatus = 401;
        refreshReply = error("invalid_client");

        assertThrows(TokenResponseException.class, this::authorize);

        assertEquals(0, browserOpened);
        assertEquals("saved-refresh", saved().get("user").getRefreshToken());
    }

    // ---- stand-ins ---------------------------------------------------------

    private Credential authorize() throws IOException {
        return new GoogleAuth(google, receiver, url -> browserOpened++).authorize(client, tokens);
    }

    private DataStore<StoredCredential> saved() throws IOException {
        return StoredCredential.getDefaultDataStore(new FileDataStoreFactory(tokens));
    }

    private void save(String accessToken, long expiresAt) throws IOException {
        Files.createDirectories(tokens.toPath());
        saved().set("user", new StoredCredential()
                .setAccessToken(accessToken)
                .setRefreshToken("saved-refresh")
                .setExpirationTimeMilliseconds(expiresAt));
    }

    private static String token(String accessToken) {
        return "{\"access_token\": \"" + accessToken + "\", \"refresh_token\": \"new-refresh\","
                + " \"token_type\": \"Bearer\", \"expires_in\": 3600}";
    }

    private static String error(String code) {
        return "{\"error\": \"" + code + "\", \"error_description\": \"Bad Request\"}";
    }

    private final MockHttpTransport google = new MockHttpTransport() {
        @Override
        public LowLevelHttpRequest buildRequest(String method, String url) {
            return new MockLowLevelHttpRequest(url) {
                @Override
                public LowLevelHttpResponse execute() throws IOException {
                    boolean refresh = getContentAsString().contains("grant_type=refresh_token");
                    if (refresh) {
                        refreshes++;
                    }
                    return new MockLowLevelHttpResponse()
                            .setContentType("application/json")
                            .setStatusCode(refresh ? refreshStatus : 200)
                            .setContent(refresh ? refreshReply : token("from-browser"));
                }
            };
        }
    };

    private final VerificationCodeReceiver receiver = new VerificationCodeReceiver() {
        @Override
        public String getRedirectUri() {
            return "http://localhost/callback";
        }

        @Override
        public String waitForCode() {
            return "code";
        }

        @Override
        public void stop() {
        }
    };
}
