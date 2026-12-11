package com.project.taskclient;

import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.McpSyncClient;

import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class ChatService {

    private final ChatClient chatClient;

    private final McpSyncClient mcpSyncClient;




    public ChatService(ChatClient.Builder chatClient, ToolCallbackProvider toolCallbackProvider, List<McpSyncClient> mcpSyncClient) {
        this.mcpSyncClient = mcpSyncClient.get(0);


        this.chatClient = chatClient.defaultTools(toolCallbackProvider).build();
    }
    public String chat(String message) {
        String guidelines = readTaskGuidelines();

        String systemPrompt  =
                """
                        
                        You are a task management assistant.
                        
                        Use the following task management guidelines 
                        whenever they are relevant to the user's questions.
                        
                        TASK GUIDELINES:
                        %s
                        """.formatted(guidelines);
        return chatClient.prompt()
                .system(systemPrompt)
                .user(message)
                .call()
                .content();
    }
    public String readTaskGuidelines() {
        McpSchema.ReadResourceResult result =
                mcpSyncClient.readResource(
                        McpSchema.ReadResourceRequest
                                .builder("task://guidelines")
                                .build()
                );
        McpSchema.TextResourceContents content =
                (McpSchema.TextResourceContents) result.contents().get(0);

        return content.text();
    }

    public String planDay(String hours) {
        McpSchema.GetPromptResult result = mcpSyncClient.getPrompt(
                McpSchema.GetPromptRequest
                        .builder("plan_day")
                        .arguments(Map.of("availableHours",hours))
                        .build()
        );

        McpSchema.TextContent content =
                (McpSchema.TextContent) result.messages().get(0).content();
        String generatedPrompt = content.text();
        return chatClient.prompt().user(generatedPrompt)
                .call()
                .content();
    }
}
