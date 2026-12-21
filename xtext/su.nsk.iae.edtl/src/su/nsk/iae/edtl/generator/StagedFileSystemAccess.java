package su.nsk.iae.edtl.generator;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

import org.eclipse.emf.common.util.URI;
import org.eclipse.xtext.generator.IFileSystemAccess2;

final class StagedFileSystemAccess implements IFileSystemAccess2 {
    private static final int LIMIT = 16 * 1024 * 1024, MAX_FILES = 1024;

    private record Content(String text, byte[] bytes) {
        int size() {
            return bytes == null ? text.getBytes(StandardCharsets.UTF_8).length : bytes.length;
        }
    }
    private final Map<String, Content> files = new LinkedHashMap<>();
    private int size;
    private boolean closed;

    static String safePath(String path) {
        return safePath(path, 240);
    }

    static String safePath(String path, int maxLength) {
        if (path == null || path.length() > maxLength || path.isEmpty() || !path.matches("[A-Za-z0-9_.$/-]+") || path.indexOf('\\') >= 0
            || path.indexOf(':') >= 0 || path.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Invalid generator output path: " + path);
        }
        for (String part : path.split("/", -1)) {
            if (part.isEmpty() || part.equals(".") || part.equals("..")) {
                throw new IllegalArgumentException("Invalid generator output path: " + path);
            }
        }
        return path;
    }

    private static void config(String config) {
        if (!DEFAULT_OUTPUT.equals(config)) {
            throw new IllegalArgumentException("Only DEFAULT_OUTPUT is allowed for plugins");
        }
    }

    private void check() {
        if (closed) {
            throw new IllegalStateException("Generator output is closed");
        }
    }

    private synchronized void put(String path, Content content) {
        check();
        path = safePath(path);
        Content old = files.get(path);
        int total = size - (old == null ? 0 : old.size()) + content.size();
        if (total > LIMIT || (old == null && files.size() >= MAX_FILES)) {
            throw new IllegalArgumentException("Generator output limit exceeded");
        }
        files.put(path, content);
        size = total;
    }

    @Override
    public void generateFile(String name, CharSequence contents) {
        generateFile(name, DEFAULT_OUTPUT, contents);
    }

    @Override
    public void generateFile(String name, String output, CharSequence contents) {
        config(output);
        if (contents.length() > LIMIT) {
            throw new IllegalArgumentException("Generator output limit exceeded");
        }
        put(name, new Content(contents.toString(), null));
    }

    @Override
    public void generateFile(String name, InputStream contents) {
        generateFile(name, DEFAULT_OUTPUT, contents);
    }

    @Override
    public void generateFile(String name, String output, InputStream contents) {
        config(output);
        try (contents) {
            byte[] bytes = contents.readNBytes(LIMIT + 1);
            if (bytes.length > LIMIT) {
                throw new IllegalArgumentException("Generator output limit exceeded");
            }
            put(name, new Content(null, bytes));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void deleteFile(String name) {
        deleteFile(name, DEFAULT_OUTPUT);
    }

    @Override
    public synchronized void deleteFile(String name, String output) {
        config(output);
        check();
        Content old = files.remove(safePath(name));
        if (old != null) {
            size -= old.size();
        }
    }

    @Override
    public URI getURI(String name) {
        return getURI(name, DEFAULT_OUTPUT);
    }

    @Override
    public URI getURI(String name, String output) {
        config(output);
        return URI.createURI("memory:/edtl-plugin/" + safePath(name));
    }

    @Override
    public boolean isFile(String name) {
        return isFile(name, DEFAULT_OUTPUT);
    }

    @Override
    public synchronized boolean isFile(String name, String output) {
        config(output);
        return files.containsKey(safePath(name));
    }

    private synchronized Content get(String name, String output) {
        config(output);
        Content c = files.get(safePath(name));
        if (c == null) {
            throw new IllegalArgumentException("No staged file: " + name);
        }
        return c;
    }

    @Override
    public InputStream readBinaryFile(String name) {
        return readBinaryFile(name, DEFAULT_OUTPUT);
    }

    @Override
    public InputStream readBinaryFile(String name, String output) {
        Content c = get(name, output);
        return new ByteArrayInputStream(c.bytes == null ? c.text.getBytes(StandardCharsets.UTF_8) : c.bytes);
    }

    @Override
    public CharSequence readTextFile(String name) {
        return readTextFile(name, DEFAULT_OUTPUT);
    }

    @Override
    public CharSequence readTextFile(String name, String output) {
        Content c = get(name, output);
        return c.text == null ? new String(c.bytes, StandardCharsets.UTF_8) : c.text;
    }

    synchronized void discard() {
        closed = true;
        files.clear();
        size = 0;
    }

    synchronized List<String> commit(IFileSystemAccess2 destination, String prefix) {
        check();
        closed = true;
        List<String> written = new ArrayList<>();
        try {
            for (var entry : files.entrySet()) {
                String target = prefix + entry.getKey();
                Content c = entry.getValue();
                written.add(target);
                if (c.bytes == null) {
                    destination.generateFile(target, c.text);
                } else {
                    destination.generateFile(target, new ByteArrayInputStream(c.bytes));
                }
            }
            return List.copyOf(written);
        } catch (RuntimeException failure) {
            for (String name : written) {
                try {
                    destination.deleteFile(name);
                } catch (RuntimeException ex) {
                    failure.addSuppressed(ex);
                }
            }
            throw failure;
        } finally {
            files.clear();
            size = 0;
        }
    }
}
