package com.project.taskserver;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
@Component
public class TaskTools {
    private final List<String> tasks  = new ArrayList<>();

    @McpTool(
            name = "create_task",
            description = "Create a new task"
    )
    public String createTask(@ToolParam(
            description = "Exact title of the task",
            required = true
    ) String title) {
        tasks.add(title);
        return "Task created: " + title;
    }

    @McpTool(
            name = "list_task",
            description = "Return the list of tasks"
    )
    public List<String> getTasks() {
        return List.copyOf(tasks);
    }

    @McpTool(
            name = "complete_task",
            description = "Remove the task from the list if it exists"
    )
    public String completeTask(@ToolParam(
            description = "Exact title of the task",
            required = true
    ) String task) {
        boolean removed  =tasks.remove(task);
        if(removed) {
            return "Task is completed : ";

        }
        return "Task not found";
    }


}
