// Document.java
package dsaa.lab11;

import java.util.Scanner;
import java.util.*;

public class Document implements IWithName {
    public String name;
    // We keep links in a sorted map so that iteration over link keys is lexicographical.
    public SortedMap<String, Link> link;

    public Document(String name) {
        this.name = name.toLowerCase();
        link = new TreeMap<String, Link>();
    }

    public Document(String name, Scanner scan) {
        this.name = name.toLowerCase();
        link = new TreeMap<String, Link>();
        load(scan);
    }

    public void load(Scanner scan) {
        // Read tokens until "eod"
        while (scan.hasNext()) {
            String token = scan.next();
            if (token.equals("eod"))
                break;
            if (token.startsWith("link=")) {
                String spec = token.substring(5); // everything after "link="
                Link l = createLink(spec);
                if (l != null) {
                    // store with lowercase key
                    link.put(l.ref, l);
                }
            }
        }
    }

    public static boolean isCorrectId(String id) {
        // Must start with a letter (upper or lower), then letters/digits/underscore
        // Regex: ^[a-zA-Z][a-zA-Z0-9_]*$
        return id.matches("[a-zA-Z][a-zA-Z0-9_]*");
    }

    // Parse a link spec such as "b(2)" or "g" or "h(12)".
    // Return null if not a valid ID or weight is not an integer.
    static Link createLink(String linkSpec) {
        String id = linkSpec;
        int weight = 1;
        if (linkSpec.contains("(") && linkSpec.endsWith(")")) {
            int idx = linkSpec.indexOf('(');
            id = linkSpec.substring(0, idx);
            String w = linkSpec.substring(idx + 1, linkSpec.length() - 1);
            try {
                weight = Integer.parseInt(w);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        if (!isCorrectId(id))
            return null;
        return new Link(id.toLowerCase(), weight);
    }

    @Override
    public String toString() {
        String retStr = "Document: " + name + "\n";
        retStr += link; // TreeMap's toString will list all entries
        return retStr;
    }

    @Override
    public int hashCode() {
        return name.hashCode();
    }

    @Override
    public String getName() {
        return name;
    }
}
