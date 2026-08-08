package com.example.mhike.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SearchCriteria {
    private final String selection;
    private final String[] selectionArgs;

    public SearchCriteria(String name, String location, String length, String date) {
        List<String> clauses = new ArrayList<>();
        List<String> args = new ArrayList<>();
        addLike(clauses, args, "name", name);
        addLike(clauses, args, "location", location);
        addExact(clauses, args, "length_km", length);
        addExact(clauses, args, "hike_date", date);
        selection = clauses.isEmpty() ? null : String.join(" AND ", clauses);
        selectionArgs = args.toArray(new String[0]);
    }

    private static void addLike(List<String> clauses, List<String> args,
                                String column, String value) {
        if (!ValidationUtils.isBlank(value)) {
            clauses.add("LOWER(" + column + ") LIKE ? ESCAPE '\\'");
            args.add("%" + escapeLike(value.trim().toLowerCase(Locale.ROOT)) + "%");
        }
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }

    private static void addExact(List<String> clauses, List<String> args,
                                 String column, String value) {
        if (!ValidationUtils.isBlank(value)) {
            clauses.add(column + " = ?");
            args.add(value.trim());
        }
    }

    public String getSelection() { return selection; }
    public String[] getSelectionArgs() { return selectionArgs.clone(); }
}
