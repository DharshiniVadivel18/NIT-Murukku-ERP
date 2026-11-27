package com.nitc.murukku.common.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredEncoder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditLogService {
    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @Async
    public void logAsync(Long userId, String entityName, Long entityId, String action, Object oldVal, Object newVal) {
        logSync(userId, entityName, entityId, action, oldVal, newVal);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void logSync(Long userId, String entityName, Long entityId, String action, Object oldVal, Object newVal) {
        try {
            String oldJson = oldVal != null ? objectMapper.writeValueAsString(oldVal) : null;
            String newJson = newVal != null ? objectMapper.writeValueAsString(newVal) : null;
            String traceId = MDC.get("traceId");
            String ip = "127.0.0.1";

            ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                HttpServletRequest req = attrs.getRequest();
                String xff = req.getHeader("X-Forwarded-For");
                ip = (xff != null && !xff.isBlank()) ? xff.split(",")[0] : req.getRemoteAddr();
            }

            AuditLog logEntry = AuditLog.builder()
                .userId(userId)
                .entityName(entityName)
                .entityId(entityId)
                .action(action)
                .oldValues(oldJson)
                .newValues(newJson)
                .traceId(traceId)
                .ipAddress(ip)
                .build();

            auditLogRepository.save(logEntry);
        } catch (Exception ex) {
            log.warn("Failed to write audit log for entity {}: {}", entityName, ex.getMessage());
        }
    }
}
