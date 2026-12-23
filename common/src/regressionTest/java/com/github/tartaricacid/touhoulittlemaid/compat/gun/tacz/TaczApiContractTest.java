package com.github.tartaricacid.touhoulittlemaid.compat.gun.tacz;

import com.github.tartaricacid.touhoulittlemaid.mixin.TaczAmmoInventoryMixin;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.classfile.Annotation;
import java.lang.classfile.AnnotationValue;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.constant.ClassDesc;
import java.lang.reflect.AccessFlag;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeFalse;

/** 使用生产反射声明和已编译的 Mixin 校验发行包，无需加载 TaCZ 类。 */
public class TaczApiContractTest {
    @Test
    public void releaseJarsMatchProductionDeclarations() throws IOException, ReflectiveOperationException {
        String paths = System.getProperty("tlm.tacz.contractJars", "");
        assumeFalse("用 -Ptacz_contract_jars 指定要检查的发行包", paths.isBlank());
        List<TaczApi.Member> mixinTargets = readMixinTargets();
        for (String path : paths.split(File.pathSeparator)) {
            try (ZipFile jar = new ZipFile(path)) {
                for (TaczApi.Member target : mixinTargets) {
                    requireMethod(jar, target, false);
                }
                JsonObject metadata = readFabricMetadata(jar);
                if (isPatchRelease(metadata)) {
                    // 26.4 和 26.4.1 共用目标，补丁版只查取弹 Mixin 的目标方法。
                    continue;
                }
                boolean legacyPort = metadata != null && metadata.get("version").getAsString().startsWith("0.8.6+");
                checkReflection(jar, legacyPort);
            }
        }
    }

    @Test
    public void staticLookupMatchesReflection() throws IOException, ReflectiveOperationException {
        var fixture = Files.createTempFile("tacz-static-methods", ".jar");
        try {
            // 用空 JAR 让契约检查从测试类路径读取下方的继承样例。
            try (var output = new ZipOutputStream(Files.newOutputStream(fixture))) {
                output.finish();
            }
            try (var jar = new ZipFile(fixture.toFile())) {
                for (Class<?> owner : List.of(InheritsStaticMethod.class, StaticInterface.class)) {
                    var member = new TaczApi.Member(owner.getName(), "example", "()Ljava/lang/Object;",
                            TaczApi.Kind.STATIC_METHOD);
                    member.findMethod();
                    requireMethod(jar, member, true);
                }
                for (Class<?> owner : List.of(ImplementsStaticInterface.class, HidesStaticMethod.class)) {
                    var member = new TaczApi.Member(owner.getName(), "example", "()Ljava/lang/Object;",
                            TaczApi.Kind.STATIC_METHOD);
                    assertThrows(NoSuchMethodException.class, member::findMethod);
                    assertThrows(AssertionError.class, () -> requireMethod(jar, member, true));
                }
            }
        } finally {
            Files.deleteIfExists(fixture);
        }
    }

    /**
     * 按生产声明检查公开成员。事件总线的注册方法通过 PRE 字段的类型定位，
     * 因为两个加载器的 TaCZ 移植可使用不同的事件总线实现。
     * 最后检查反射回调和射击行为所依赖的枚举值。
     */
    private static void checkReflection(ZipFile jar, boolean legacyPort) throws IOException, ReflectiveOperationException {
        // 自动枚举生产签名，新增反射成员时无需在这里再登记一次。
        for (var field : TaczApi.class.getFields()) {
            if (field.getType() != TaczApi.Member.class) {
                continue;
            }
            var member = (TaczApi.Member) field.get(null);
            if (legacyPort && member == TaczApi.MAIN_HAND_SUBMIT) {
                continue;
            }
            switch (member.kind()) {
                case METHOD, STATIC_METHOD, CONSTRUCTOR -> requireMethod(jar, member, member.kind() != TaczApi.Kind.CONSTRUCTOR);
                case VARIABLE, STATIC_VARIABLE, STATIC_FIELD -> {
                    String fieldType = requireField(jar, member);
                    if (member == TaczApi.PRE_HIT_EVENT) {
                        String busClass = fieldType.substring(1, fieldType.length() - 1).replace('/', '.');
                        requireMethod(jar, TaczApi.listenerRegistrationMethod(busClass), true);
                    }
                }
            }
        }
        assertNotNull(jar.getName() + " / " + TaczApi.BULLET, readClass(jar, TaczApi.BULLET));
        requireCallback(jar, TaczApi.PRE_HIT_CALLBACK, "(L" + TaczApi.ATTACKER.owner().replace('.', '/') + ";)V");
        requireCallback(jar, TaczApi.INVENTORY_SUPPLIER, "()Ljava/lang/Object;");
        requireShootResults(jar);
    }

    private static void requireShootResults(ZipFile jar) throws IOException {
        String location = jar.getName() + " / " + TaczApi.SHOOT_RESULT;
        ClassModel model = readClass(jar, TaczApi.SHOOT_RESULT);
        assertNotNull(location, model);
        assertTrue(location, model.flags().has(AccessFlag.ENUM));
        for (TaczShootResult result : TaczShootResult.values()) {
            if (result != TaczShootResult.UNKNOWN) {
                assertTrue(location + " 缺少 " + result, model.fields().stream()
                        .anyMatch(field -> field.flags().has(AccessFlag.ENUM) && field.fieldName().equalsString(result.name())));
            }
        }
    }

    private static void requireCallback(ZipFile jar, String name, String descriptor) throws IOException {
        ClassModel model = readClass(jar, name);
        assertNotNull(jar.getName() + " / " + name, model);
        assertTrue(name, model.flags().has(AccessFlag.PUBLIC) && model.flags().has(AccessFlag.INTERFACE));
        var methods = model.methods().stream().filter(method -> method.flags().has(AccessFlag.ABSTRACT)).toList();
        assertFalse(name, methods.isEmpty());
        assertTrue(name + descriptor, methods.stream().anyMatch(method -> method.methodType().equalsString(descriptor))
                && methods.stream().map(method -> method.methodName().stringValue()).distinct().count() == 1);
    }

    private static void requireMethod(ZipFile jar, TaczApi.Member member, boolean inherited) throws IOException {
        boolean isStatic = member.kind() == TaczApi.Kind.STATIC_METHOD;
        String descriptor = member.descriptor();
        String parameters = descriptor.substring(0, descriptor.indexOf(')') + 1);
        // Class.getMethod 不继承接口的静态方法。超类的静态方法可以被同参数的声明隐藏。
        for (ClassModel model : hierarchy(jar, member.owner(), inherited, !isStatic)) {
            var candidates = model.methods().stream()
                    .filter(method -> method.flags().has(AccessFlag.PUBLIC)
                            && method.flags().has(AccessFlag.STATIC) == isStatic
                            && method.methodName().equalsString(member.name())
                            && method.methodType().stringValue().startsWith(parameters)).toList();
            if (candidates.stream().anyMatch(method -> method.methodType().equalsString(descriptor))) {
                return;
            }
            if (isStatic && !candidates.isEmpty()) {
                break;
            }
        }
        throw new AssertionError(jar.getName() + " / " + member);
    }

    private static String requireField(ZipFile jar, TaczApi.Member member) throws IOException {
        boolean isStatic = member.kind() != TaczApi.Kind.VARIABLE;
        for (ClassModel model : hierarchy(jar, member.owner(), true, true)) {
            for (var field : model.fields()) {
                if (field.flags().has(AccessFlag.PUBLIC) && field.flags().has(AccessFlag.STATIC) == isStatic
                        && field.fieldName().equalsString(member.name())
                        && (member.descriptor().isEmpty() || field.fieldType().equalsString(member.descriptor()))
                        && (member.kind() != TaczApi.Kind.STATIC_VARIABLE || !field.flags().has(AccessFlag.FINAL))) {
                    return field.fieldType().stringValue();
                }
            }
        }
        throw new AssertionError(jar.getName() + " / " + member);
    }

    private static List<ClassModel> hierarchy(ZipFile jar, String name, boolean inherited, boolean includeInterfaces)
            throws IOException {
        List<ClassModel> types = new ArrayList<>();
        collectTypes(jar, name, inherited, includeInterfaces, new HashSet<>(), types);
        return types;
    }

    private static void collectTypes(ZipFile jar, String name, boolean inherited, boolean includeInterfaces, Set<String> visited,
                                     List<ClassModel> types) throws IOException {
        if (!visited.add(name)) {
            return;
        }
        ClassModel model = readClass(jar, name);
        if (model == null) {
            return;
        }
        types.add(model);
        if (inherited) {
            if (model.superclass().isPresent()) {
                collectTypes(jar, model.superclass().get().asInternalName().replace('/', '.'), true, includeInterfaces, visited, types);
            }
            if (includeInterfaces) {
                for (var parent : model.interfaces()) {
                    collectTypes(jar, parent.asInternalName().replace('/', '.'), true, true, visited, types);
                }
            }
        }
    }

    private static ClassModel readClass(ZipFile jar, String name) throws IOException {
        String path = name.replace('.', '/') + ".class";
        var entry = jar.getEntry(path);
        // Fabric 的 PRE 事件总线来自测试环境的 Fabric API。从类路径只读取非 TaCZ 的类。
        if (entry == null && (name.startsWith("com.tacz.") || name.startsWith("cn.sh1rocu."))) {
            return null;
        }
        try (var stream = entry != null ? jar.getInputStream(entry)
                : TaczApiContractTest.class.getResourceAsStream("/" + path)) {
            return stream == null ? null : ClassFile.of().parse(stream.readAllBytes());
        }
    }

    private static JsonObject readFabricMetadata(ZipFile jar) throws IOException {
        var metadata = jar.getEntry("fabric.mod.json");
        if (metadata == null) {
            return null;
        }
        try (var reader = new InputStreamReader(jar.getInputStream(metadata), StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    private static boolean isPatchRelease(JsonObject metadata) {
        if (metadata == null || !metadata.has("depends")) {
            return false;
        }
        var gameVersion = metadata.getAsJsonObject("depends").get("minecraft");
        return gameVersion != null && gameVersion.isJsonPrimitive() && "26.4.1".equals(gameVersion.getAsString());
    }

    /**
     * 从编译产物中提取 Mixin 的字符串目标和每个 Inject 的方法选择器。
     * 用注入回调的静态性核对目标方法，并要求选择器带完整 JVM 描述符，
     * 使同名重载或返回类型改动也能被识别。
     */
    private static List<TaczApi.Member> readMixinTargets() throws IOException {
        String path = "/" + TaczAmmoInventoryMixin.class.getName().replace('.', '/') + ".class";
        try (var stream = TaczAmmoInventoryMixin.class.getResourceAsStream(path)) {
            assertNotNull(path, stream);
            var mixin = ClassFile.of().parse(stream.readAllBytes());
            List<String> owners = mixin.findAttribute(Attributes.runtimeInvisibleAnnotations()).stream()
                    .flatMap(attribute -> attribute.annotations().stream())
                    .filter(annotation -> annotation.classSymbol().equals(ClassDesc.of("org.spongepowered.asm.mixin.Mixin")))
                    .flatMap(annotation -> strings(annotation, "targets").stream()).toList();
            assertFalse("缺少 @Mixin.targets", owners.isEmpty());
            List<TaczApi.Member> targets = new ArrayList<>();
            for (var method : mixin.methods()) {
                method.findAttribute(Attributes.runtimeVisibleAnnotations()).stream()
                        .flatMap(attribute -> attribute.annotations().stream())
                        .filter(annotation -> annotation.classSymbol().equals(
                                ClassDesc.of("org.spongepowered.asm.mixin.injection.Inject")))
                        .flatMap(annotation -> strings(annotation, "method").stream())
                        .forEach(selector -> {
                            boolean isStatic = method.flags().has(AccessFlag.STATIC);
                            for (String owner : owners) {
                                targets.add(mixinMethod(owner, selector, isStatic));
                            }
                        });
            }
            assertFalse("缺少 @Inject.method", targets.isEmpty());
            return targets;
        }
    }

    private static List<String> strings(Annotation annotation, String element) {
        return annotation.elements().stream().filter(value -> value.name().equalsString(element))
                .flatMap(value -> value.value() instanceof AnnotationValue.OfArray array ? array.values().stream()
                        : Stream.of(value.value()))
                .map(value -> ((AnnotationValue.OfString) value).stringValue()).toList();
    }

    private static TaczApi.Member mixinMethod(String owner, String selector, boolean isStatic) {
        int descriptorStart = selector.indexOf('(');
        assertTrue("Mixin 注入必须指定完整方法描述符: " + selector, descriptorStart > 0);
        return new TaczApi.Member(owner, selector.substring(0, descriptorStart), selector.substring(descriptorStart),
                isStatic ? TaczApi.Kind.STATIC_METHOD : TaczApi.Kind.METHOD);
    }

    public static class DeclaresStaticMethod {
        public static Object example() {
            return null;
        }
    }

    public static class InheritsStaticMethod extends DeclaresStaticMethod {
    }

    public static class HidesStaticMethod extends DeclaresStaticMethod {
        public static String example() {
            return null;
        }
    }

    public interface StaticInterface {
        static Object example() {
            return null;
        }
    }

    public static class ImplementsStaticInterface implements StaticInterface {
    }
}
