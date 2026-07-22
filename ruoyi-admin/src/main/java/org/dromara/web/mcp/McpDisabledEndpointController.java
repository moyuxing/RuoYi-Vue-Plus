package org.dromara.web.mcp;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Quietly handles MCP probes when the embedded Spring MCP server is disabled.
 */
@RestController
@ConditionalOnProperty(prefix = "spring.ai.mcp.server", name = "enabled", havingValue = "false", matchIfMissing = true)
public class McpDisabledEndpointController {

    @RequestMapping({"/mcp", "/mcp/**"})
    public ResponseEntity<Void> unavailable() {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }
}
