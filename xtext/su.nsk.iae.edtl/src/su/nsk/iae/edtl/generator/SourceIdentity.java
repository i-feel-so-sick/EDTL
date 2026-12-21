package su.nsk.iae.edtl.generator;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.xtext.resource.XtextResource;

public record SourceIdentity(String uri, String key, String sha256) {
    public static String digest(String text) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    public static SourceIdentity of(Resource r) {
        String uri = r.getURI().toString();
        String name = r.getURI().trimFileExtension().lastSegment();
        if (name == null) {
            name = "model";
        }
        name = name.replaceAll("[^A-Za-z0-9._-]", "_");
        if (name.length() > 60) {
            name = name.substring(0, 60);
        }
        String text = r instanceof XtextResource x && x.getParseResult() != null ? x.getParseResult().getRootNode().getText() : null;
        return new SourceIdentity(uri, name + "-" + digest(uri), text == null ? "" : digest(text));
    }

    public String csv() {
        return key + ".ltl.csv";
    }

    public String manifest() {
        return key + ".plugins.txt";
    }

    public String pluginPrefix() {
        return "plugins/" + key + "/";
    }
}
