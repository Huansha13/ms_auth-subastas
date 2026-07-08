package com.subasta.ms_auth.application.port.out.graph;

import com.subasta.ms_auth.domain.AppRoleAssignment;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

public interface IGraphUserClient {
    Mono<Map<String, Object>> createUser(String displayName, String email, String password);
    Mono<Void> changeUserPassword(String userId, String newPassword);
    Mono<Void> changeUserStatus(String userId, Boolean enabled);
    Mono<List<AppRoleAssignment>> getUserAppRoleAssignments(String userId);
    Mono<Void> removeAppRoleAssignment(String userId, String assignmentId);
    Mono<Void> assignRoleToUser(String userId, String roleId, String spId);
    Mono<String> getRoleIdByName(String roleName);
    Mono<Map<String, Object>> getServicePrincipal();
    Mono<String> getGroupIdByName();
    Mono<Void> addUserToGroup(String userId, String groupId);
    Mono<List<Map<String, Object>>> getExternalUsers();
}
