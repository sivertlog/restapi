package edu.redwoods.cis18.RBACJava.security;

import edu.redwoods.cis18.RBACJava.models.*;
import edu.redwoods.cis18.RBACJava.repositories.OperationRepository;
import edu.redwoods.cis18.RBACJava.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PermissionService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OperationRepository operationRepository;

    public boolean hasPermission(String username, String operationRoute, String requiredPermission) {
        User user = userRepository.findByUserUsername(username).orElse(null);
        if (user == null) return false;

        // Check if user has 'ALL' permission
        if (hasAllPermission(user)) {
            return true;
        }

        // Find the operation by route
        Operation operation = operationRepository.findByOpRoute(operationRoute).orElse(null);
        if (operation == null) return false;

        // Get all permissions required for this operation
        Set<String> operationPermissions = operation.getPermissions().stream()
                .map(Permission::getPermName)
                .collect(Collectors.toSet());

        // Check if user has any of the required permissions through their roles
        Set<String> userPermissions = getUserPermissions(user);

        return userPermissions.stream()
                .anyMatch(operationPermissions::contains) ||
                userPermissions.contains(requiredPermission);
    }

    private boolean hasAllPermission(User user) {
        return getUserPermissions(user).contains("ALL");
    }

    private Set<String> getUserPermissions(User user) {
        return user.getRoles().stream()
                .flatMap(role -> role.getPermissions().stream())
                .map(Permission::getPermName)
                .collect(Collectors.toSet());
    }
}