package edu.redwoods.cis18.RBACJava.security;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMapping;

import java.lang.reflect.Method;

@Aspect
@Component
public class PermissionAspect {

    @Autowired
    private PermissionService permissionService;

    @Around("@annotation(RequiresPermission)")
    public Object checkPermission(ProceedingJoinPoint joinPoint) throws Throwable {
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        RequiresPermission annotation = method.getAnnotation(RequiresPermission.class);
        String requiredPermission = annotation.value();
        boolean allowAll = annotation.allowAll();

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        String operationRoute = getOperationRoute(joinPoint);

        if (permissionService.hasPermission(username, operationRoute, requiredPermission)) {
            return joinPoint.proceed();
        } else {
            throw new SecurityException("Access denied. Required permission: " + requiredPermission);
        }
    }

    private String getOperationRoute(ProceedingJoinPoint joinPoint) {
        // Extract the request mapping path from the controller method
        Method method = ((MethodSignature) joinPoint.getSignature()).getMethod();
        Class<?> controllerClass = joinPoint.getTarget().getClass();

        // You might want to use Spring's RequestMappingHandlerMapping for more sophisticated route resolution
        // For simplicity, we'll use the class-level and method-level mappings
        RequestMapping classMapping = controllerClass.getAnnotation(RequestMapping.class);
        RequestMapping methodMapping = method.getAnnotation(RequestMapping.class);

        String basePath = classMapping != null && classMapping.path().length > 0 ?
                classMapping.path()[0] : "";
        String methodPath = methodMapping != null && methodMapping.path().length > 0 ?
                methodMapping.path()[0] : "";

        return basePath + methodPath;
    }
}