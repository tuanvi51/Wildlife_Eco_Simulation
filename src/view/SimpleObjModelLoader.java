package view;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.paint.PhongMaterial;
import javafx.scene.shape.CullFace;
import javafx.scene.shape.MeshView;
import javafx.scene.shape.TriangleMesh;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class SimpleObjModelLoader {
    private static final Map<Path, ModelDefinition> CACHE = new HashMap<>();

    private SimpleObjModelLoader() {}

    public static Node load(Path objPath, double scale, Color fallbackColor) {
        return load(objPath, scale, fallbackColor, false);
    }

    public static Node load(Path objPath, double scale, Color fallbackColor, boolean forceFallbackMaterial) {
        if (objPath == null || !Files.exists(objPath)) {
            return new Group();
        }

        try {
            ModelDefinition definition = CACHE.computeIfAbsent(objPath.toAbsolutePath().normalize(), SimpleObjModelLoader::readModel);
            Group group = new Group();
            for (MeshPart part : definition.parts) {
                MeshView view = new MeshView(part.mesh);
                view.setCullFace(CullFace.NONE);
                view.setMaterial(forceFallbackMaterial || part.material == null ? material(fallbackColor) : part.material);
                group.getChildren().add(view);
            }
            group.setScaleX(scale);
            group.setScaleY(scale);
            group.setScaleZ(scale);
            return group;
        } catch (RuntimeException ex) {
            return new Group();
        }
    }

    private static ModelDefinition readModel(Path objPath) {
        try {
            List<String> lines = Files.readAllLines(objPath);
            Map<String, PhongMaterial> materials = readMaterials(objPath, lines);
            List<double[]> vertices = new ArrayList<>();
            List<double[]> texCoords = new ArrayList<>();
            Map<String, List<int[]>> facesByMaterial = new LinkedHashMap<>();
            String currentMaterial = "";

            for (String rawLine : lines) {
                String line = rawLine.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split("\\s+");
                if ("v".equals(parts[0]) && parts.length >= 4) {
                    double x = Double.parseDouble(parts[1]);
                    double y = Double.parseDouble(parts[2]);
                    double z = Double.parseDouble(parts[3]);
                    vertices.add(new double[] { x, -y, z });
                } else if ("vt".equals(parts[0]) && parts.length >= 3) {
                    texCoords.add(new double[] {
                        Double.parseDouble(parts[1]),
                        Double.parseDouble(parts[2])
                    });
                } else if ("usemtl".equals(parts[0]) && parts.length >= 2) {
                    currentMaterial = parts[1];
                } else if ("f".equals(parts[0]) && parts.length >= 4) {
                    int[][] polygon = new int[parts.length - 1][2];
                    for (int i = 1; i < parts.length; i++) {
                        polygon[i - 1] = parseFaceToken(parts[i], vertices.size(), texCoords.size());
                    }

                    List<int[]> faces = facesByMaterial.computeIfAbsent(currentMaterial, key -> new ArrayList<>());
                    for (int i = 1; i < polygon.length - 1; i++) {
                        faces.add(new int[] {
                            polygon[0][0], polygon[0][1],
                            polygon[i][0], polygon[i][1],
                            polygon[i + 1][0], polygon[i + 1][1]
                        });
                    }
                }
            }

            List<MeshPart> parts = new ArrayList<>();
            for (Map.Entry<String, List<int[]>> entry : facesByMaterial.entrySet()) {
                TriangleMesh mesh = new TriangleMesh();
                for (double[] vertex : vertices) {
                    mesh.getPoints().addAll((float) vertex[0], (float) vertex[1], (float) vertex[2]);
                }
                if (texCoords.isEmpty()) {
                    mesh.getTexCoords().addAll(0, 0);
                } else {
                    for (double[] texCoord : texCoords) {
                        mesh.getTexCoords().addAll((float) texCoord[0], (float) texCoord[1]);
                    }
                }
                for (int[] face : entry.getValue()) {
                    mesh.getFaces().addAll(
                        face[0], safeTexCoord(face[1], texCoords.size()),
                        face[2], safeTexCoord(face[3], texCoords.size()),
                        face[4], safeTexCoord(face[5], texCoords.size())
                    );
                }
                parts.add(new MeshPart(mesh, materials.get(entry.getKey())));
            }

            return new ModelDefinition(parts);
        } catch (IOException ex) {
            throw new IllegalStateException("Cannot read OBJ model: " + objPath, ex);
        }
    }

    private static Map<String, PhongMaterial> readMaterials(Path objPath, List<String> objLines) throws IOException {
        Map<String, PhongMaterial> materials = new HashMap<>();
        for (String rawLine : objLines) {
            String line = rawLine.trim();
            if (!line.startsWith("mtllib ")) continue;

            Path mtlPath = objPath.getParent().resolve(line.substring("mtllib ".length()).trim());
            if (!Files.exists(mtlPath)) continue;

            String currentName = null;
            Map<String, MaterialSpec> specs = new LinkedHashMap<>();
            for (String rawMtlLine : Files.readAllLines(mtlPath)) {
                String mtlLine = rawMtlLine.trim();
                String[] parts = mtlLine.split("\\s+");
                if (parts.length == 0) continue;

                if ("newmtl".equals(parts[0]) && parts.length >= 2) {
                    currentName = parts[1];
                    specs.putIfAbsent(currentName, new MaterialSpec());
                } else if ("Kd".equals(parts[0]) && parts.length >= 4 && currentName != null) {
                    Color color = new Color(
                        clamp01(Double.parseDouble(parts[1])),
                        clamp01(Double.parseDouble(parts[2])),
                        clamp01(Double.parseDouble(parts[3])),
                        1.0
                    );
                    specs.get(currentName).diffuseColor = naturalizeMaterial(currentName, color);
                } else if ("map_Kd".equals(parts[0]) && parts.length >= 2 && currentName != null) {
                    String textureName = mtlLine.substring("map_Kd".length()).trim();
                    Path texturePath = mtlPath.getParent().resolve(textureName).normalize();
                    specs.get(currentName).diffuseMapPath = texturePath;
                }
            }
            for (Map.Entry<String, MaterialSpec> entry : specs.entrySet()) {
                materials.put(entry.getKey(), material(entry.getValue()));
            }
        }
        return materials;
    }

    private static int[] parseFaceToken(String faceToken, int vertexCount, int texCoordCount) {
        String[] parts = faceToken.split("/");
        int vertexIndex = parseIndex(parts[0], vertexCount);
        int texCoordIndex = -1;
        if (parts.length >= 2 && !parts[1].isEmpty()) {
            texCoordIndex = parseIndex(parts[1], texCoordCount);
        }
        return new int[] { vertexIndex, texCoordIndex };
    }

    private static int parseIndex(String indexPart, int itemCount) {
        int index = Integer.parseInt(indexPart);
        if (index < 0) {
            return itemCount + index;
        }
        return index - 1;
    }

    private static int safeTexCoord(int texCoordIndex, int texCoordCount) {
        if (texCoordCount <= 0 || texCoordIndex < 0 || texCoordIndex >= texCoordCount) {
            return 0;
        }
        return texCoordIndex;
    }

    private static PhongMaterial material(Color color) {
        Color safeColor = color == null ? Color.GRAY : color;
        PhongMaterial material = new PhongMaterial();
        material.setDiffuseColor(safeColor);
        material.setSpecularColor(safeColor.brighter());
        material.setSpecularPower(8.0);
        return material;
    }

    private static PhongMaterial material(MaterialSpec spec) {
        Color safeColor = spec.diffuseColor == null ? Color.GRAY : spec.diffuseColor;
        PhongMaterial material = material(safeColor);
        if (spec.diffuseMapPath != null && Files.exists(spec.diffuseMapPath)) {
            material.setDiffuseMap(new Image(spec.diffuseMapPath.toUri().toString()));
            material.setSpecularPower(4.0);
        }
        return material;
    }

    private static Color naturalizeMaterial(String materialName, Color source) {
        String name = materialName == null ? "" : materialName.toLowerCase();
        if (name.contains("leaf")) {
            return Color.rgb(58, 143, 48);
        }
        if (name.contains("grass")) {
            return Color.rgb(90, 166, 62);
        }
        if (name.contains("bark") || name.contains("wood")) {
            return Color.rgb(104, 67, 33);
        }
        if (name.contains("dirt")) {
            return Color.rgb(115, 82, 48);
        }
        if (name.contains("stone") || name.contains("rock")) {
            return Color.rgb(96, 99, 92);
        }
        return source;
    }

    private static double clamp01(double value) {
        return Math.max(0.0, Math.min(1.0, value));
    }

    private static class ModelDefinition {
        private final List<MeshPart> parts;

        private ModelDefinition(List<MeshPart> parts) {
            this.parts = parts;
        }
    }

    private static class MeshPart {
        private final TriangleMesh mesh;
        private final PhongMaterial material;

        private MeshPart(TriangleMesh mesh, PhongMaterial material) {
            this.mesh = mesh;
            this.material = material;
        }
    }

    private static class MaterialSpec {
        private Color diffuseColor;
        private Path diffuseMapPath;
    }
}
