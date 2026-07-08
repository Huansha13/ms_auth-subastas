package com.subasta.ms_auth.infrastructure.adapter.graph;

import com.subasta.ms_auth.application.port.out.graph.IGraphUserClient;
import com.subasta.ms_auth.domain.AppRoleAssignment;
import com.subasta.ms_auth.infrastructure.config.GraphProperties;
import com.subasta.ms_auth.application.exception.ValidateException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class GraphService implements IGraphUserClient {
    public static final String BEARER = "Bearer ";

    private final GraphProperties graphProperties;
    private final WebClient webClient;

    public GraphService(WebClient.Builder builder, GraphProperties graphProperties) {
        this.graphProperties = graphProperties;
        this.webClient = builder.baseUrl(graphProperties.getBaseUrl()).build();
    }

    private Mono<String> getAppToken() {
        return WebClient.create(graphProperties.getTokenUrl())
                .post()
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(BodyInserters.fromFormData("grant_type", "client_credentials")
                        .with("client_id", graphProperties.getClientId())
                        .with("client_secret", graphProperties.getClientSecret())
                        .with("scope", graphProperties.getScope()))
                .retrieve()
                .bodyToMono(Map.class)
                .map(res -> (String) res.get("access_token"));
    }

    @Override
    public Mono<Map<String, Object>> createUser(String displayName, String email, String password) {
        return getAppToken()
                .flatMap(token -> {
                    log.info("[GRAPH] Creando usuario con email: {}", email);
                    log.info("[GRAPH] Display Name: {}", displayName);
                    log.info("[GRAPH] Password Name: {}", password);
                    log.info("[GRAPH] Token: {}", token);

                    String nickname = email.split("@")[0];
                    log.info("[GRAPH] Nickname: {}", nickname);

                    Map<String, Object> body = Map.of(
                            "accountEnabled", true,
                            "creationType", "LocalAccount",
                            "displayName", displayName,
                            "mailNickname", nickname,
                            "identities", List.of(
                                    Map.of(
                                            "signInType", "emailAddress",
                                            "issuer", this.graphProperties.getIssuer(),
                                            "issuerAssignedId", email
                                    )
                            ),
                            "passwordProfile", Map.of(
                                    "forceChangePasswordNextSignIn", true,
                                    "password", password
                            ),
                            "passwordPolicies", "DisablePasswordExpiration"
                    );

                    return webClient.post()
                            .uri("/users")
                            .header(HttpHeaders.AUTHORIZATION, BEARER + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(body)
                            .retrieve()
                            .bodyToMono(new ParameterizedTypeReference<>() {
                            });
                });
    }

    @Override
    public Mono<Map<String, Object>> getServicePrincipal() {
        return getAppToken()
                .flatMap(token ->
                        webClient.get()
                                .uri("/servicePrincipals(appId='{clientId}')", graphProperties.getClientId())
                                .header(HttpHeaders.AUTHORIZATION, BEARER + token)
                                .retrieve()
                                .bodyToMono(new ParameterizedTypeReference<>() {
                                })
                );
    }

    @Override
    public Mono<String> getRoleIdByName(String roleName) {
        return getServicePrincipal()
                .map(sp -> {
                    List<Map<String, Object>> appRoles = (List<Map<String, Object>>) sp.get("appRoles");
                    return appRoles.stream()
                            .filter(r -> roleName.equalsIgnoreCase(((String) r.get("value")).toUpperCase()))
                            .findFirst()
                            .map(r -> (String) r.get("id"))
                            .orElseThrow(() -> new RuntimeException("Rol no encontrado: " + roleName));
                });
    }

    @Override
    public Mono<Void> assignRoleToUser(String userId, String roleId, String spId) {
        return getAppToken()
                .flatMap(token -> {
                    log.info("[GRAPH] Asignando rol {} al usuario {} con spId {}", roleId, userId, spId);
                    return webClient.post()
                            .uri("/users/{userId}/appRoleAssignments", userId)
                            .header(HttpHeaders.AUTHORIZATION, BEARER + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .bodyValue(Map.of(
                                    "principalId", userId,
                                    "resourceId", spId,
                                    "appRoleId", roleId
                            ))
                            .retrieve()
                            .bodyToMono(Void.class);
                });
    }

    @Override
    public Mono<String> getGroupIdByName() {
        return getAppToken()
                .flatMap(token ->
                        webClient.get()
                                .uri(uriBuilder -> uriBuilder
                                        .path("/groups")
                                        .queryParam("$filter", "displayName eq '" + this.graphProperties.getGroupName() + "'")
                                        .build())
                                .header(HttpHeaders.AUTHORIZATION, BEARER + token)
                                .retrieve()
                                .bodyToMono(Map.class)
                                .map(resp -> {
                                    List<Map<String, Object>> groups = (List<Map<String, Object>>) resp.get("value");
                                    if (groups.isEmpty()) {
                                        throw new ValidateException("Grupo no encontrado: " + this.graphProperties.getGroupName());
                                    }
                                    return (String) groups.getFirst().get("id");
                                })
                );
    }

    @Override
    public Mono<Void> addUserToGroup(String userId, String groupId) {
        return getAppToken()
                .flatMap(token ->
                        webClient.post()
                                .uri("/groups/{groupId}/members/$ref", groupId)
                                .header(HttpHeaders.AUTHORIZATION, BEARER + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .bodyValue(Map.of(
                                        "@odata.id", graphProperties.getBaseUrl() + "/directoryObjects/" + userId
                                ))
                                .retrieve()
                                .bodyToMono(Void.class)
                );
    }

    @Override
    public Mono<Void> changeUserPassword(String userId, String newPassword) {
        return getAppToken()
                .flatMap(token -> webClient.patch()
                        .uri("/users/{id}", userId)
                        .header(HttpHeaders.AUTHORIZATION, BEARER + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(Map.of(
                                "passwordProfile", Map.of(
                                        "forceChangePasswordNextSignIn", false,
                                        "password", newPassword
                                )
                        ))
                        .retrieve()
                        .bodyToMono(Void.class)
                );
    }

    @Override
    public Mono<Void> changeUserStatus(String userId, Boolean enabled) {
        Map<String, Object> body = Map.of(
                "accountEnabled", enabled
        );

        return getAppToken()
                .flatMap(token -> webClient.patch()
                        .uri("/users/{id}", userId)
                        .header(HttpHeaders.AUTHORIZATION, BEARER + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(body)
                        .retrieve()
                        .bodyToMono(Void.class)
                );
    }

    @Override
    public Mono<List<Map<String, Object>>> getExternalUsers() {
        return getAppToken()
                .flatMap(token -> fetchUsersPage(token, graphProperties.getBaseUrl() + "/users"))
                .map(list -> list);
    }

    private Mono<List<Map<String, Object>>> fetchUsersPage(String token, String url) {
        return webClient.get()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, BEARER + token)
                .retrieve()
                .bodyToMono(Map.class)
                .flatMap(resp -> {
                    List<Map<String, Object>> users = (List<Map<String, Object>>) resp.get("value");
                    String nextLink = (String) resp.get("@odata.nextLink");

                    if (nextLink != null) {
                        return fetchUsersPage(token, nextLink)
                                .map(nextPage -> {
                                    users.addAll(nextPage);
                                    return users;
                                });
                    }

                    return Mono.just(users);
                });
    }

    @Override
    public Mono<List<AppRoleAssignment>> getUserAppRoleAssignments(String userId) {
        return getAppToken()
                .flatMap(token ->
                        webClient.get()
                                .uri("/users/{userId}/appRoleAssignments", userId)
                                .header(HttpHeaders.AUTHORIZATION, BEARER + token)
                                .retrieve()
                                .bodyToMono(new ParameterizedTypeReference<Map<String, Object>>() {})
                                .map(resp -> {
                                    List<Map<String, Object>> assignments = (List<Map<String, Object>>) resp.get("value");
                                    log.info("[GRAPH] AppRoleAssignments for user {}: {}", userId, assignments);

                                    return assignments.stream()
                                            .map(a -> new AppRoleAssignment(
                                                    (String) a.get("id"),
                                                    (String) a.get("appRoleId")
                                            ))
                                            .toList();
                                })
                );
    }

    @Override
    public Mono<Void> removeAppRoleAssignment(String userId, String assignmentId) {
        return getAppToken()
                .flatMap(token ->
                        webClient.delete()
                                .uri("/users/{userId}/appRoleAssignments/{assignmentId}", userId, assignmentId)
                                .header(HttpHeaders.AUTHORIZATION, BEARER + token)
                                .retrieve()
                                .bodyToMono(Void.class)
                );
    }
}
