// SPDX-License-Identifier: AGPL-3.0-or-later
package com.hellblazer.lamina.cortical;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Both ledger validators read fields up to the first blank line. Grade choices belong only there. */
final class LedgerHeader {
    private LedgerHeader() {}

    static Map<String, String> read(List<String> lines, Path file, List<String> problems) {
        var fields = new HashMap<String, String>();
        boolean header = true;
        for (String line : lines) {
            if (line.isBlank()) header = false;
            var match = Registrations.FIELD.matcher(line);
            if (!match.matches()) continue;
            String key = match.group(1);
            if (!header) {
                if (key.equals("grade") || key.equals("grade-2") || key.equals("grade-held")) {
                    problems.add(file + " has " + key + " outside header");
                }
                continue;
            }
            if (fields.putIfAbsent(key, match.group(2).trim()) != null
                    && (key.equals("session-id") || key.startsWith("grading-session") || key.startsWith("identity") || key.startsWith("brief-received")
                        || key.startsWith("grading-finished") || key.equals("grading-record-2") || key.startsWith("grade"))) {
                problems.add(file + " repeats " + key);
            }
        }
        return fields;
    }
}
