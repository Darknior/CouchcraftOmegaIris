package dev.couchcraft.render;

import java.nio.file.*;

public class DerivativeTest {
    public static void main(String[] args) throws Exception {
        for (String archive : args) {
            try (var fs = FileSystems.newFileSystem(Path.of(archive))) {
                Path root = fs.getPath("shaders");
                Object pack = new Object();
                for (boolean changed : new boolean[]{false,true}) {
                    for (String name : new String[]{"world0/deferred5.fsh","world0/composite.fsh","program/Deferred2.glsl"}) {
                        Path file = root.resolve(name);
                        String original = Files.readString(file);
                        boolean modified = changed && name.contains("deferred5");
                        String input = modified ? original + "// changed" : original;
                        String result = DerivativeViews.transform(file, input);
                        assert modified == input.equals(result);
                        assert modified || result.contains("uniform int ccEnclosedView;");
                        assert modified || result.contains("ccEnclosedView == 0") || result.contains("ccEnclosedView != 0");
                        assert Files.readString(file).equals(original);
                    }
                    DerivativeViews.finish(root, pack);
                    assert DerivativeViews.supports(pack) != changed;
                    assert !DerivativeViews.supports(new Object());
                }
                System.out.println("OK " + archive);
            }
        }
    }
}
