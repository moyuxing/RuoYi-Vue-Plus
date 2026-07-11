package org.dromara.web.mcp;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * AI 演示工具。
 */
@Component
public class DemoTools {

    @Tool(name = "mcp_getCurrentTime", description = "获取当前服务器时间")
    public String mcpGetCurrentTime() {
        return LocalDateTime.now()
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    @Tool(name = "mcp_add", description = "计算两个数字的和")
    public Integer mcpAdd(@ToolParam(description = "加数A") int a,
                          @ToolParam(description = "加数B") int b) {
        return a + b;
    }

    @Tool(name = "mcp_greet", description = "根据用户名生成欢迎消息")
    public String mcpGreet(@ToolParam(description = "用户名") String name) {
        return "你好，" + name + "！欢迎使用 RuoYi MCP Server！";
    }

    @Tool(name = "mcp_systemInfo", description = "获取当前系统的运行状态信息")
    public String mcpSystemInfo() {
        return String.format(
            "系统: %s %s%nJava: %s%n可用处理器: %d%n内存: %d MB / %d MB",
            System.getProperty("os.name"), System.getProperty("os.version"),
            System.getProperty("java.version"),
            Runtime.getRuntime().availableProcessors(),
            (Runtime.getRuntime().freeMemory() / 1024 / 1024),
            (Runtime.getRuntime().totalMemory() / 1024 / 1024)
        );
    }
}
