package com.example.studenthub;

import android.content.Context;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

public class TaskUtils {

    public static String getInternalStatus(String text, Context context) {
        if (text == null) return "TODO";
        String t = text.trim();
        if (t.equalsIgnoreCase("TODO") || t.equals(context.getString(R.string.status_todo)) || t.equalsIgnoreCase("À faire") || t.equalsIgnoreCase("To Do") || t.equalsIgnoreCase("To do")) {
            return "TODO";
        } else if (t.equalsIgnoreCase("IN_PROGRESS") || t.equals(context.getString(R.string.status_in_progress)) || t.equalsIgnoreCase("En cours") || t.equalsIgnoreCase("In Progress")) {
            return "IN_PROGRESS";
        } else if (t.equalsIgnoreCase("COMPLETED") || t.equals(context.getString(R.string.status_completed)) || t.equalsIgnoreCase("Terminée") || t.equalsIgnoreCase("Completed")) {
            return "COMPLETED";
        }
        return "TODO";
    }

    public static String getDisplayStatus(String internalKey, Context context) {
        if (internalKey == null) return context.getString(R.string.status_todo);
        switch (internalKey.toUpperCase()) {
            case "IN_PROGRESS":
                return context.getString(R.string.status_in_progress);
            case "COMPLETED":
                return context.getString(R.string.status_completed);
            case "TODO":
            default:
                return context.getString(R.string.status_todo);
        }
    }

    public static String getInternalPriority(String text, Context context) {
        if (text == null) return "MEDIUM";
        String t = text.trim();
        if (t.equalsIgnoreCase("HIGH") || t.equals(context.getString(R.string.priority_high)) || t.equalsIgnoreCase("Haute") || t.equalsIgnoreCase("High") || t.equalsIgnoreCase("Urgente") || t.equalsIgnoreCase("Urgent")) {
            return "HIGH";
        } else if (t.equalsIgnoreCase("LOW") || t.equals(context.getString(R.string.priority_low)) || t.equalsIgnoreCase("Basse") || t.equalsIgnoreCase("Low") || t.equalsIgnoreCase("Faible")) {
            return "LOW";
        }
        return "MEDIUM";
    }

    public static String getDisplayPriority(String internalKey, Context context) {
        if (internalKey == null) return context.getString(R.string.priority_medium);
        switch (internalKey.toUpperCase()) {
            case "HIGH":
            case "URGENT":
            case "HAUTE":
                return context.getString(R.string.priority_high);
            case "LOW":
            case "BASSE":
            case "FAIBLE":
                return context.getString(R.string.priority_low);
            case "MEDIUM":
            default:
                return context.getString(R.string.priority_medium);
        }
    }

    public static void styleStatusBadge(TextView tv, String statusKeyOrDisplay, Context context) {
        String internal = getInternalStatus(statusKeyOrDisplay, context);
        String display = getDisplayStatus(internal, context);
        tv.setText(display);
        int colorRes;
        if ("IN_PROGRESS".equals(internal)) {
            colorRes = R.color.warning; // Yellow/Orange
        } else if ("COMPLETED".equals(internal)) {
            colorRes = R.color.error; // Red
        } else {
            colorRes = R.color.primary; // Blue (TODO)
        }
        tv.setBackgroundTintList(ContextCompat.getColorStateList(context, colorRes));
        tv.setTextColor(ContextCompat.getColor(context, R.color.white));
    }

    public static void stylePriorityBadge(TextView tv, String priorityKeyOrDisplay, Context context) {
        String internal = getInternalPriority(priorityKeyOrDisplay, context);
        String display = getDisplayPriority(internal, context);
        tv.setText(display);
        int colorRes;
        if ("HIGH".equals(internal)) {
            colorRes = R.color.error; // Red (Urgente/Urgent)
        } else if ("MEDIUM".equals(internal)) {
            colorRes = R.color.warning; // Yellow (Moyenne/Medium)
        } else {
            colorRes = R.color.primary; // Blue (Faible/Low)
        }
        tv.setBackgroundTintList(ContextCompat.getColorStateList(context, colorRes));
        tv.setTextColor(ContextCompat.getColor(context, R.color.white));
    }
}
