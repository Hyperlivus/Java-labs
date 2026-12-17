package reflection;

import java.lang.reflect.Field;

public class StringModifier {
    public static void replace(String target, String replacement) throws ReflectiveOperationException {
        if (target.isEmpty()) {
            throw new IllegalArgumentException("empty string is shared by the JVM and must not be changed");
        }
        Field value = open("value");
        Field coder = open("coder");
        Field hash = open("hash");
        Field hashIsZero = open("hashIsZero");

        value.set(target, ((byte[]) value.get(replacement)).clone());
        coder.setByte(target, coder.getByte(replacement));
        hash.setInt(target, 0);
        hashIsZero.setBoolean(target, false);
    }

    private static Field open(String name) throws NoSuchFieldException {
        Field field = String.class.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }
}
