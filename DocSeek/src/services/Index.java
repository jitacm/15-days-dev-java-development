package services;

import java.io.IOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import models.Hit;
import utils.Text;

/** Directory snapshot with relative references and an inverted frequency table. */
public class Index {
  private final Path root;
  private final List<String> docs = new ArrayList<>();
  private final Map<String, Map<String, Integer>> postings = new HashMap<>();
  private int skipped;
  private long millis;

  private Index(Path root) {
    this.root = root.toAbsolutePath().normalize();
  }

  private static void safe(Path file) throws IOException {
    for (Path p = file; p != null; p = p.getParent())
      if (Files.isSymbolicLink(p)) throw new IOException("Symbolic link skipped: " + p);
  }

  private static boolean supported(Path p) {
    String s = p.toString().toLowerCase(Locale.ROOT);
    return s.endsWith(".txt") || s.endsWith(".md");
  }

  public static Index scan(Path directory) throws IOException {
    var index = new Index(directory);
    safe(index.root);
    if (!Files.isDirectory(index.root) || !Files.isReadable(index.root))
      throw new IOException("Choose a readable directory.");

    Files.walkFileTree(
        index.root,
        new SimpleFileVisitor<Path>() {
          @Override
          public FileVisitResult visitFile(
              Path p, java.nio.file.attribute.BasicFileAttributes attr) {
            String id = index.root.relativize(p).toString();
            if (attr.isRegularFile() && supported(p) && !id.matches("(?s).*\\p{Cntrl}.*"))
              index.docs.add(id);
            else index.skipped++;
            return FileVisitResult.CONTINUE;
          }

          @Override
          public FileVisitResult visitFileFailed(Path p, IOException reason) {
            index.skipped++;
            return FileVisitResult.CONTINUE;
          }
        });
    return index;
  }

  public Path directory() {
    return root;
  }

  public int count() {
    return docs.size();
  }

  public int frequency(String term, String path) {
    return postings.getOrDefault(term, Map.of()).getOrDefault(path, 0);
  }

  public String read(String id) throws IOException {
    Path p = root.resolve(id).normalize();
    if (!p.startsWith(root) || !supported(p)) throw new IOException("Invalid document.");
    safe(p);
    if (!Files.isRegularFile(p)) throw new IOException("File unavailable. Rebuild the index.");
    return Files.readString(p);
  }

  public static Index build(Path root) throws IOException {
    long start = System.nanoTime();
    var index = scan(root);
    var files = index.docs.iterator();

    while (files.hasNext()) {
      String id = files.next();
      try {
        String content = index.read(id);
        for (String word : Text.tokens(content))
          index.postings.computeIfAbsent(word, k -> new HashMap<>()).merge(id, 1, Integer::sum);
      } catch (IOException bad) {
        files.remove();
        index.skipped++;
        System.out.println("Skipped unreadable file: " + id);
      }
    }

    index.millis = (System.nanoTime() - start) / 1000000;
    return index;
  }

  public List<Hit> search(String query) {
    var terms = new HashSet<>(Text.tokens(query));
    Map<String, Integer> scores = new HashMap<>(), counts = new HashMap<>();

    for (String word : terms)
      postings
          .getOrDefault(word, Map.of())
          .forEach(
              (id, n) -> {
                scores.merge(id, n, Integer::sum);
                counts.merge(id, 1, Integer::sum);
              });

    return scores.entrySet().stream()
        .map(e -> new Hit(e.getKey(), counts.get(e.getKey()), e.getValue()))
        .sorted(Comparator.comparingInt(Hit::score).reversed().thenComparing(Hit::path))
        .toList();
  }

  /** Search with file type, minimum score, sorting and result limit filters. */
  public List<Hit> advancedSearch(
      String query, String fileType, int minimumScore, String sortBy, int limit) {

    if (!Set.of("ALL", ".TXT", ".MD").contains(fileType.toUpperCase(Locale.ROOT)))
      throw new IllegalArgumentException("Unsupported file type.");

    if (minimumScore < 0 || limit < 1)
      throw new IllegalArgumentException("Invalid score or result limit.");

    if (!Set.of("SCORE", "NAME").contains(sortBy.toUpperCase(Locale.ROOT)))
      throw new IllegalArgumentException("Unsupported sorting option.");

    var comparator =
        sortBy.equalsIgnoreCase("NAME")
            ? Comparator.comparing(Hit::path, String.CASE_INSENSITIVE_ORDER)
            : Comparator.comparingInt(Hit::score).reversed().thenComparing(Hit::path);

    return search(query).stream()
        .filter(h -> fileType.equalsIgnoreCase("ALL")
            || h.path().toLowerCase(Locale.ROOT).endsWith(fileType.toLowerCase(Locale.ROOT)))
        .filter(h -> h.score() >= minimumScore)
        .sorted(comparator)
        .limit(limit)
        .toList();
  }

  public String snippet(String id, String query) {
    try {
      String s = read(id);
      var terms = new HashSet<>(Text.tokens(query));
      var m = Text.WORD.matcher(s);

      while (m.find())
        if (terms.contains(m.group().toLowerCase(Locale.ROOT)))
          return s.substring(Math.max(0, m.start() - 35), Math.min(s.length(), m.end() + 68))
              .replaceAll("\\s+", " ");

      return "Content changed. Rebuild index.";
    } catch (IOException missing) {
      return "Source unavailable. Rebuild index.";
    }
  }

  public void stats() {
    Map<String, Long> totals = new HashMap<>();
    postings.forEach(
        (word, map) -> totals.put(word, map.values().stream().mapToLong(Integer::longValue).sum()));

    System.out.printf(
        "Root %s%nDocuments %d | Words %d | Unique %d | Skipped %d | %d ms%n",
        root,
        count(),
        totals.values().stream().mapToLong(Long::longValue).sum(),
        totals.size(),
        skipped,
        millis);

    totals.entrySet().stream()
        .sorted(
            Map.Entry.<String, Long>comparingByValue()
                .reversed()
                .thenComparing(Map.Entry.comparingByKey()))
        .limit(10)
        .forEach(e -> System.out.printf("%-20s %d%n", e.getKey(), e.getValue()));
  }

  public void save(Path file) throws IOException {
    if (root.toString().matches("(?s).*\\p{Cntrl}.*"))
      throw new IOException("Unsupported folder name");

    Files.createDirectories(file.getParent());
    var tmp = Files.createTempFile(file.getParent(), "index", ".tmp");

    try {
      try (var writer = Files.newBufferedWriter(tmp)) {
        writer.write(root + "\n" + skipped + "\t" + millis + "\n");
        for (String id : docs) writer.write("D\t" + id + "\n");
        for (var term : postings.entrySet())
          for (var hit : term.getValue().entrySet())
            writer.write(
                "W\t" + term.getKey() + "\t" + hit.getKey() + "\t" + hit.getValue() + "\n");
      }

      Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
    } finally {
      Files.deleteIfExists(tmp);
    }
  }

  public static Index load(Path file) throws IOException {
    var lines = Files.readAllLines(file);
    if (lines.size() < 2 || !Path.of(lines.getFirst()).isAbsolute())
      throw new IOException("Invalid index header.");

    var index = new Index(Path.of(lines.getFirst()));
    var info = lines.get(1).split("\t");
    if (info.length != 2) throw new IOException("Invalid index statistics");

    index.skipped = Integer.parseInt(info[0]);
    index.millis = Long.parseLong(info[1]);

    Set<String> known = new HashSet<>();

    for (String line : lines.subList(2, lines.size())) {
      var f = line.split("\t", -1);

      if (f.length == 2
          && f[0].equals("D")
          && known.add(f[1])
          && supported(Path.of(f[1]))
          && !Path.of(f[1]).isAbsolute()
          && index.root.resolve(f[1]).normalize().startsWith(index.root)) {
        index.docs.add(f[1]);
      } else if (f.length == 4
          && f[0].equals("W")
          && known.contains(f[2])
          && Integer.parseInt(f[3]) > 0) {
        index.postings.computeIfAbsent(f[1], k -> new HashMap<>())
            .put(f[2], Integer.parseInt(f[3]));
      } else {
        throw new IOException("Invalid index row.");
      }
    }

    return index;
  }
}