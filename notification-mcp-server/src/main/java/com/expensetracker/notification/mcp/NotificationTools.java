package com.expensetracker.notification.mcp;

import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NotificationTools {

    @McpTool(
        name = "getNotificationSummary",
        description = "Get notification summary for a notification category"
    )
    public String getNotificationSummary(
            @McpToolParam(description = "Notification category")
            String category) {

        return "Notification summary for " + category
                + ": 5 notifications, 2 unread.";
    }

    @McpTool(
        name = "getUnreadNotifications",
        description = "Get unread notifications for a user"
    )
    public List<String> getUnreadNotifications(
            @McpToolParam(description = "User identifier")
            String userId) {

        return List.of(
                "Your monthly budget is almost exhausted.",
                "Your expense report is ready."
        );
    }

    @McpTool(
        name = "markNotificationAsRead",
        description = "Mark a notification as read using its notification ID"
    )
    public String markNotificationAsRead(
            @McpToolParam(description = "Notification identifier")
            String notificationId) {

        return "Notification " + notificationId + " marked as read.";
    }
}