package com.example.userservice.service;

import com.example.common.exception.BusinessException;
import com.example.userservice.dto.EmailMessageDto;
import com.example.userservice.dto.GraphUserDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Microsoft Graph API Service
 *
 * SETUP REQUIRED:
 * 1. Register application in Azure AD
 * 2. Configure API permissions (User.Read, Mail.Send, Calendars.Read, Files.Read)
 * 3. Add client ID, tenant ID, and client secret to application.yml
 * 4. Uncomment Graph SDK code below when credentials are configured
 */
@Service
@Slf4j
public class GraphApiService {

    @Value("${microsoft.graph.client-id:}")
    private String clientId;

    @Value("${microsoft.graph.tenant-id:}")
    private String tenantId;

    @Value("${microsoft.graph.client-secret:}")
    private String clientSecret;

    /*
     * Uncomment when Microsoft Graph credentials are configured:
     *
     * private GraphServiceClient<Request> graphClient;
     *
     * @PostConstruct
     * public void init() {
     *     ClientSecretCredential credential = new ClientSecretCredentialBuilder()
     *             .clientId(clientId)
     *             .tenantId(tenantId)
     *             .clientSecret(clientSecret)
     *             .build();
     *
     *     graphClient = GraphServiceClient.builder()
     *             .authenticationProvider(new TokenCredentialAuthProvider(credential))
     *             .buildClient();
     * }
     */

    public GraphUserDto getCurrentUser() {
        log.info("Getting current user from Microsoft Graph");

        // TODO: Replace with actual Graph API call
        // User user = graphClient.me().buildRequest().get();

        return GraphUserDto.builder()
                .id("demo-user-id")
                .displayName("Demo User")
                .givenName("Demo")
                .surname("User")
                .userPrincipalName("demo@example.com")
                .mail("demo@example.com")
                .jobTitle("Software Engineer")
                .department("Engineering")
                .build();
    }

    public GraphUserDto getUserById(String userId) {
        log.info("Getting user by ID: {}", userId);

        // TODO: Replace with actual Graph API call
        // User user = graphClient.users(userId).buildRequest().get();

        return GraphUserDto.builder()
                .id(userId)
                .displayName("User " + userId)
                .mail("user" + userId + "@example.com")
                .build();
    }

    public List<GraphUserDto> listUsers(int top) {
        log.info("Listing users (top: {})", top);

        // TODO: Replace with actual Graph API call
        // UserCollectionPage users = graphClient.users()
        //         .buildRequest()
        //         .top(top)
        //         .get();

        List<GraphUserDto> users = new ArrayList<>();
        for (int i = 1; i <= Math.min(top, 5); i++) {
            users.add(GraphUserDto.builder()
                    .id("user-" + i)
                    .displayName("User " + i)
                    .mail("user" + i + "@example.com")
                    .build());
        }
        return users;
    }

    public void sendEmail(EmailMessageDto emailMessage) {
        log.info("Sending email via Microsoft Graph to: {}", emailMessage.getRecipients());

        // TODO: Replace with actual Graph API call
        /*
        Message message = new Message();
        message.subject = emailMessage.getSubject();

        ItemBody body = new ItemBody();
        body.contentType = emailMessage.getIsHtml() ? BodyType.HTML : BodyType.TEXT;
        body.content = emailMessage.getBody();
        message.body = body;

        List<Recipient> toRecipients = new ArrayList<>();
        for (String email : emailMessage.getRecipients()) {
            Recipient recipient = new Recipient();
            recipient.emailAddress = new EmailAddress();
            recipient.emailAddress.address = email;
            toRecipients.add(recipient);
        }
        message.toRecipients = toRecipients;

        graphClient.me().sendMail(message, true).buildRequest().post();
        */

        log.info("Email sent successfully (demo mode)");
    }

    public List<Object> getCalendarEvents(int top) {
        log.info("Getting calendar events (top: {})", top);

        // TODO: Replace with actual Graph API call
        // EventCollectionPage events = graphClient.me().calendar().events()
        //         .buildRequest()
        //         .top(top)
        //         .get();

        return new ArrayList<>();
    }

    public List<Object> getDriveFiles() {
        log.info("Getting OneDrive files");

        // TODO: Replace with actual Graph API call
        // DriveItemCollectionPage items = graphClient.me().drive().root().children()
        //         .buildRequest()
        //         .get();

        return new ArrayList<>();
    }

    public List<GraphUserDto> searchUsers(String query) {
        log.info("Searching users with query: {}", query);

        // TODO: Replace with actual Graph API call with $filter
        // UserCollectionPage users = graphClient.users()
        //         .buildRequest()
        //         .filter("startswith(displayName,'" + query + "')")
        //         .get();

        return listUsers(10);
    }
}