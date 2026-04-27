package com.example.hexagonal;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class ModulithStructureTest {

    private final ApplicationModules modules = ApplicationModules.of(HexagonalDemoApplication.class);
    private final Path docs = Path.of("target", "spring-modulith-docs");

    @Test
    void verifiesApplicationModuleBoundaries() {
        modules.verify();
    }

    @Test
    void writesApplicationModuleDocumentation() throws IOException {
        new Documenter(Objects.requireNonNull(modules, "modules must not be null"))
                .writeDocumentation();

        renderPreviewSvg("components");
        renderPreviewSvg("module-order");
        renderPreviewSvg("module-product");
        renderPreviewSvg("module-shared");
        renderPreviewSvg("module-web");
        writeHtmlPreview();
    }

    private void renderPreviewSvg(String name) throws IOException {
        String source = Files.readString(docs.resolve(name + ".puml"));
        String title = findTitle(source);
        List<Relation> relations = findRelations(source);

        Map<String, Point> positions = Map.of(
                "Order", new Point(80, 130),
                "Product", new Point(330, 130),
                "Shared", new Point(580, 130),
                "Web", new Point(330, 330)
        );

        StringBuilder svg = new StringBuilder("""
                <svg xmlns="http://www.w3.org/2000/svg" width="860" height="520" viewBox="0 0 860 520">
                  <defs>
                    <marker id="arrow" markerWidth="10" markerHeight="10" refX="8" refY="3" orient="auto" markerUnits="strokeWidth">
                      <path d="M0,0 L0,6 L9,3 z" fill="#3f4a54"/>
                    </marker>
                  </defs>
                  <rect width="100%" height="100%" fill="#ffffff"/>
                """);

        svg.append("  <text x=\"40\" y=\"48\" font-family=\"Arial, sans-serif\" font-size=\"24\" font-weight=\"700\" fill=\"#1f2933\">")
                .append(escape(title))
                .append("</text>\n");

        for (Relation relation : relations) {
            Point from = positions.get(relation.from());
            Point to = positions.get(relation.to());
            if (from == null || to == null) {
                continue;
            }
            svg.append("  <line x1=\"").append(from.centerX()).append("\" y1=\"").append(from.centerY())
                    .append("\" x2=\"").append(to.centerX()).append("\" y2=\"").append(to.centerY())
                    .append("\" stroke=\"#3f4a54\" stroke-width=\"2\" marker-end=\"url(#arrow)\"/>\n")
                    .append("  <text x=\"").append((from.centerX() + to.centerX()) / 2)
                    .append("\" y=\"").append((from.centerY() + to.centerY()) / 2 - 8)
                    .append("\" font-family=\"Arial, sans-serif\" font-size=\"13\" fill=\"#3f4a54\" text-anchor=\"middle\">")
                    .append(escape(relation.label())).append("</text>\n");
        }

        for (String module : List.of("Order", "Product", "Shared", "Web")) {
            Point point = positions.get(module);
            boolean highlighted = name.equals("components") || name.endsWith(module.toLowerCase());
            String fill = highlighted ? "#d9ecff" : "#f6f8fa";
            svg.append("  <rect x=\"").append(point.x()).append("\" y=\"").append(point.y())
                    .append("\" width=\"170\" height=\"82\" rx=\"8\" fill=\"").append(fill)
                    .append("\" stroke=\"#406a8f\" stroke-width=\"2\"/>\n")
                    .append("  <text x=\"").append(point.centerX()).append("\" y=\"").append(point.y() + 38)
                    .append("\" font-family=\"Arial, sans-serif\" font-size=\"20\" font-weight=\"700\" fill=\"#1f2933\" text-anchor=\"middle\">")
                    .append(module).append("</text>\n")
                    .append("  <text x=\"").append(point.centerX()).append("\" y=\"").append(point.y() + 62)
                    .append("\" font-family=\"Arial, sans-serif\" font-size=\"13\" fill=\"#52616f\" text-anchor=\"middle\">Module</text>\n");
        }

        svg.append("</svg>\n");
        Files.writeString(docs.resolve(name + ".svg"), svg.toString(), StandardCharsets.UTF_8);
    }

    private static String findTitle(String source) {
        Matcher matcher = Pattern.compile("(?m)^title\\s+(.+)$").matcher(source);
        return matcher.find() ? matcher.group(1) : "Spring Modulith";
    }

    private static List<Relation> findRelations(String source) {
        Pattern pattern = Pattern.compile("Rel\\([^,]+\\.([A-Za-z]+),\\s*[^,]+\\.([A-Za-z]+),\\s*\"([^\"]+)\"");
        return pattern.matcher(source).results()
                .map(match -> new Relation(match.group(1), match.group(2), match.group(3)))
                .toList();
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void writeHtmlPreview() throws IOException {
        List<String> diagrams = List.of("components", "module-order", "module-product", "module-shared", "module-web");
        StringBuilder html = new StringBuilder("""
                <!doctype html>
                <html lang="en">
                <head>
                  <meta charset="utf-8">
                  <title>Spring Modulith Documentation</title>
                  <style>
                    body { font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", sans-serif; margin: 32px; color: #202124; }
                    h1 { margin-bottom: 24px; }
                    h2 { margin-top: 40px; border-bottom: 1px solid #ddd; padding-bottom: 8px; }
                    img { max-width: 100%; height: auto; border: 1px solid #ddd; }
                  </style>
                </head>
                <body>
                  <h1>Spring Modulith Documentation</h1>
                """);

        for (String diagram : diagrams) {
            html.append("  <h2>").append(diagram).append("</h2>\n")
                    .append("  <img src=\"").append(diagram).append(".svg\" alt=\"").append(diagram).append("\">\n");
        }

        html.append("""
                </body>
                </html>
                """);

        Files.writeString(docs.resolve("index.html"), html.toString(), StandardCharsets.UTF_8);
    }

    private record Relation(String from, String to, String label) {
    }

    private record Point(int x, int y) {

        int centerX() {
            return x + 85;
        }

        int centerY() {
            return y + 41;
        }
    }
}
